package com.nuvio.app.features.livetv.data

import com.nuvio.app.core.sync.ProviderCredentialSnapshot
import com.nuvio.app.core.sync.ProviderCredentialValue
import com.nuvio.app.features.livetv.sync.LiveTvDriveSync
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProviderKeyBackupTest {
    private fun keys(tmdb: String, mdblist: String = "", profile: Int = 1) = ProviderCredentialSnapshot(
        profile,
        listOf(
            ProviderCredentialValue("tmdb", "api_key", tmdb),
            ProviderCredentialValue("mdblist", "api_key", mdblist),
        ),
    )

    private fun data(tmdb: String, mdblist: String = "") = JsonObject(ProviderKeyBackup.entries(keys(tmdb, mdblist)))

    @Test
    fun emptyKeysAreNeverWritten() = assertEquals(1, data("abc").size)

    @Test
    fun anotherDeviceGetsTheKeys() =
        assertEquals(listOf("abc"), ProviderKeyBackup.read(data("abc"), keys("")).map { it.value })

    @Test
    fun aMissingKeyNeverClearsOne() = assertTrue(ProviderKeyBackup.read(data(""), keys("mine")).isEmpty())

    @Test
    fun anotherProfilesKeysAreLeftAlone() =
        assertTrue(ProviderKeyBackup.read(data("abc"), keys("", profile = 2)).isEmpty())

    @Test
    fun firstCombineKeepsKeysFromBothDevices() {
        val merged = LiveTvDriveSync.merge(null, data("abc"), data("", "xyz"), localWinsWithoutBase = true, removedHere = emptySet())
        assertEquals(data("abc", "xyz").keys, merged.keys)
    }

    @Test
    fun aDeviceWithoutTheKeyDoesNotDeleteIt() {
        val merged = LiveTvDriveSync.merge(data("abc"), JsonObject(emptyMap()), data("abc"), localWinsWithoutBase = true, removedHere = emptySet())
        assertEquals(data("abc").keys, merged.keys)
    }
}
