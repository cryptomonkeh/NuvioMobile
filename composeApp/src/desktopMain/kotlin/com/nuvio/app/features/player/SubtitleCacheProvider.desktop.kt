package com.nuvio.app.features.player

/** Desktop has no external player to hand cached subtitle files to, so the list passes through unchanged. */
actual object SubtitleCacheProvider {
    actual suspend fun cacheForExternalPlayer(subtitles: List<SubtitleInput>): List<SubtitleInput>? = subtitles
}
