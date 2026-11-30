package com.simha.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Serializable
data class FamilyStatus(
    @SerialName("user_id") val userId: String,
    val name: String = "",
    @SerialName("last_checkin_ok") val lastCheckinOk: String? = null,
    @SerialName("last_active") val lastActive: String? = null,
    @SerialName("doses_taken") val dosesTaken: Int = 0,
    @SerialName("doses_due") val dosesDue: Int = 0,
    val mood: String = "",
    val alert: String = "",
    val refill: String = "",
    @SerialName("alert_at") val alertAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
private data class InviteRow(@SerialName("invite_code") val code: String)

@Serializable
private data class LinkRow(@SerialName("user_id") val userId: String, @SerialName("person_name") val personName: String = "", val status: String = "")

class FamilyLink(private val ctx: Context, private val remote: Remote, private val prefs: Prefs, private val guardian: GuardianRepo) {
    private val shared = booleanPreferencesKey("family_shared")
    private val helpAt = androidx.datastore.preferences.core.longPreferencesKey("family_help_at")

    suspend fun markHelp() {
        prefs.edit { this[helpAt] = System.currentTimeMillis() }
    }

    private fun iso(ms: Long): String? = if (ms > 0) Instant.ofEpochMilli(ms).toString() else null

    suspend fun signUp(email: String, password: String): Result<Boolean> = safe {
        remote.sb.auth.awaitInitialization()
        remote.sb.auth.signUpWith(Email) {
            this.email = email.trim()
            this.password = password
        }
        runCatching {
            remote.sb.auth.signInWith(Email) {
                this.email = email.trim()
                this.password = password
            }
        }.isSuccess
    }

    suspend fun signIn(email: String, password: String): Result<Unit> = safe {
        remote.sb.auth.awaitInitialization()
        remote.sb.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
    }

    suspend fun signOut() {
        runCatching { remote.sb.auth.signOut() }
    }

    suspend fun signedIn(): Boolean {
        remote.sb.auth.awaitInitialization()
        val u = remote.sb.auth.currentUserOrNull() ?: return false
        return !u.email.isNullOrBlank()
    }

    suspend fun accept(code: String, familyName: String): Result<String> = safe {
        remote.sb.postgrest.rpc("accept_invite", buildJsonObject {
            put("code", code.trim().uppercase())
            put("family_name", familyName.trim())
        }).decodeAs<String>()
    }

    suspend fun status(personId: String): Result<FamilyStatus?> = safe {
        remote.sb.from("family_status").select { filter { eq("user_id", personId) } }.decodeList<FamilyStatus>().firstOrNull()
    }

    suspend fun createInvite(): Result<String> = safe {
        val name = prefs.snap().name
        val uid = remote.uid()
        val row = remote.sb.from("caregivers").insert(buildJsonObject {
            put("user_id", uid)
            put("status", "pending")
            put("person_name", name)
        }) { select() }.decodeSingle<InviteRow>()
        prefs.edit { this[shared] = true }
        push()
        row.code
    }

    suspend fun linkedCount(): Int = runCatching {
        val uid = remote.uid()
        remote.sb.from("caregivers").select { filter { eq("user_id", uid); eq("status", "active") } }.decodeList<LinkRow>().size
    }.getOrDefault(0)

    suspend fun stopSharing(): Result<Unit> = safe {
        val uid = remote.uid()
        remote.sb.from("caregivers").delete { filter { eq("user_id", uid) } }
        remote.sb.from("family_status").delete { filter { eq("user_id", uid) } }
        prefs.edit { this[shared] = false }
    }

    suspend fun pushRefill(soon: List<String>, done: List<String>): Boolean {
        val on = ctx.simhaStore.data.first()[shared] ?: false
        if (!on) return false
        return runCatching {
            val uid = remote.uid()
            val line = listOfNotNull(
                soon.takeIf { it.isNotEmpty() }?.let { "soon:" + it.joinToString(", ") },
                done.takeIf { it.isNotEmpty() }?.let { "done:" + it.joinToString(", ") },
            ).joinToString(";")
            remote.sb.from("family_status").upsert(buildJsonObject {
                put("user_id", uid)
                put("refill", line)
                put("updated_at", Instant.now().toString())
            })
        }.isSuccess
    }

    suspend fun push() {
        val on = ctx.simhaStore.data.first()[shared] ?: false
        if (!on) return
        runCatching {
            val s = prefs.snap()
            val uid = remote.uid()
            val sig = guardian.diaryFor(LocalDate.now(ZoneId.systemDefault()))?.sig
            val h = maxOf(s.escalatedFor, ctx.simhaStore.data.first()[helpAt] ?: 0L)
            val alert = if (h > 0 && System.currentTimeMillis() - h < 12 * 3600_000L && h > s.lastCheckinOk) "needs_help" else ""
            remote.sb.from("family_status").upsert(buildJsonObject {
                put("user_id", uid)
                put("name", s.name)
                iso(s.lastCheckinOk)?.let { put("last_checkin_ok", it) }
                iso(s.lastActivity)?.let { put("last_active", it) }
                put("doses_taken", sig?.taken ?: 0)
                put("doses_due", sig?.due ?: 0)
                put("mood", sig?.mood?.toString() ?: "")
                put("alert", alert)
                if (alert.isNotEmpty()) iso(h)?.let { put("alert_at", it) }
                put("updated_at", Instant.now().toString())
            })
        }
    }
}
