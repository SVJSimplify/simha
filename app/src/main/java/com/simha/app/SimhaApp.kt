package com.simha.app

import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import android.app.Application
import androidx.room.Room
import com.simha.app.data.GuardianRepo
import com.simha.app.data.MIGRATION_1_2
import com.simha.app.data.MIGRATION_2_3
import com.simha.app.data.MIGRATION_3_4
import com.simha.app.data.Prefs
import com.simha.app.data.Remote
import com.simha.app.data.Repo
import com.simha.app.data.SimhaDb
import com.simha.app.llm.LlmClient
import com.simha.app.llm.LlmStore
import com.simha.app.monitor.Notifier
import com.simha.app.monitor.Work
import com.simha.app.voice.Recorder
import com.simha.app.voice.Voice

class ServiceLocator(app: Application) {
    val db: SimhaDb = Room.databaseBuilder(app, SimhaDb::class.java, "simha.db").addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, com.simha.app.data.MIGRATION_4_5, com.simha.app.data.MIGRATION_5_6, com.simha.app.data.MIGRATION_6_7, com.simha.app.data.MIGRATION_7_8).build()
    val prefs = Prefs(app)
    val remote = Remote()
    val repo = Repo(app, db.dao(), prefs, remote)
    val guardian = GuardianRepo(db.guardianDao(), repo, remote)
    val family = com.simha.app.data.FamilyLink(app, remote, prefs, guardian)
    init {
        repo.signalHook = {
            guardian.onEvent(it)
            if (it == "help" || it.startsWith("escalat") || it.startsWith("emergency")) family.markHelp()
            family.push()
        }
    }
    val graph = com.simha.app.care.MemoryGraph(db.graphDao())
    val agenda = db.agendaDao()
    val notes = db.noteDao()
    init {
        guardian.onDoseTaken = { medId ->
            val name = guardian.medicines().first().firstOrNull { it.id == medId }?.name
            if (name != null && com.simha.app.care.Triggers.fire(com.simha.app.care.DaoTaskStore(agenda), "med", name, System.currentTimeMillis()).isNotEmpty()) {
                com.simha.app.wake.Wake.scheduleAll(app)
            }
        }
    }
    val voice = Voice(app)
    val recorder = Recorder(app, voice, repo)
    val llmStore = LlmStore(app)
    val llm = LlmClient()
}

class SimhaApp : Application() {
    lateinit var sl: ServiceLocator

    override fun onCreate() {
        super.onCreate()
        sl = ServiceLocator(this)
        com.simha.app.voice.VoicePrefs.load(this)
        com.simha.app.voice.SarvamClient.fallbackListener = { why -> com.simha.app.wake.Wake.audit(this, "tts_fallback", com.simha.app.data.jo("detail" to why)) }
        Notifier.ensureChannels(this)
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            val s = sl.prefs.snap()
            if (s.role == "caregiver" && s.personId != null) com.simha.app.monitor.FamilyWatch.schedule(this@SimhaApp)
        }
        Work.schedule(this)
        com.simha.app.update.UpdateWorker.schedule(this)
    }
}
