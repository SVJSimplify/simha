package com.simha.app.update

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdaterPickTest {
    private fun rel(tag: String) =
        """{"tag_name":"$tag","body":"b","assets":[{"name":"a.apk","browser_download_url":"https://x/$tag.apk"}]}"""

    private fun arr(vararg tags: String) = Json.parseToJsonElement("[" + tags.joinToString(",") { rel(it) } + "]") as JsonArray

    @Test
    fun betaIgnoredWhenOff() {
        assertEquals(10, Updater.pick(arr("build-10", "beta-20"), 5, false)?.versionCode)
    }

    @Test
    fun betaConsideredWhenOn() {
        assertEquals(20, Updater.pick(arr("build-10", "beta-20"), 5, true)?.versionCode)
    }

    @Test
    fun noneNewer() {
        assertNull(Updater.pick(arr("build-10", "beta-20"), 20, true))
    }

    @Test
    fun badTagsSkipped() {
        assertNull(Updater.pick(arr("v1", "beta-x"), 1, true))
    }
}
