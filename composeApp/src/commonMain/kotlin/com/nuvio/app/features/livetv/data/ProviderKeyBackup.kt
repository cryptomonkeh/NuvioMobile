package com.nuvio.app.features.livetv.data

import com.nuvio.app.core.sync.ProviderCredentialSnapshot
import com.nuvio.app.core.sync.ProviderCredentialValue
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put

/**
 * The service keys (TMDB, MDBList, debrid, intro skip) as entries in the Google Drive backup, so a
 * new device doesn't need them typed again. Only keys that are set are written and applied: a device
 * without a key can never clear it on the others.
 */
internal object ProviderKeyBackup {
    private const val PREFIX = "provider_key_v1_"

    fun isKey(key: String): Boolean = key.startsWith(PREFIX)

    fun entries(snapshot: ProviderCredentialSnapshot): Map<String, JsonObject> =
        snapshot.values.filter { it.value.isNotBlank() }.associate { credential ->
            name(snapshot.profileId, credential.provider) to buildJsonObject {
                put("t", "str")
                put("v", credential.value)
            }
        }

    /** The keys in [data] that differ from this device's [current] ones, for the same profile. */
    fun read(data: JsonObject, current: ProviderCredentialSnapshot): List<ProviderCredentialValue> =
        current.values.mapNotNull { local ->
            val entry = data[name(current.profileId, local.provider)] as? JsonObject
            val value = (entry?.get("v") as? JsonPrimitive)?.contentOrNull?.trim()
            if (value.isNullOrBlank() || value == local.value) null else local.copy(value = value)
        }

    fun without(data: JsonObject): JsonObject = JsonObject(data.filterKeys { !isKey(it) })

    private fun name(profileId: Int, provider: String) = "$PREFIX${provider}_p$profileId"
}
