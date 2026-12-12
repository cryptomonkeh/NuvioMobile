// Desktop actual for Live TV ported from homelessbrian/NuvioPlusIPTV-Mobile (GPL-3.0).
package com.nuvio.app.features.livetv.ondemand

/** The desktop catalog is an in-memory stand-in (see OnDemandStore): keep provider and curated
 * genres, and don't download a bulk index it can't keep or join in SQL. */
internal actual object OnDemandGenreIndexPlatform {
    actual val available: Boolean = false
    actual suspend fun ensure(scope: OnDemandTidyScope, current: () -> Boolean): Boolean = false
}
