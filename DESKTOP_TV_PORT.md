# TV and desktop builds of the Nuvio + IPTV phone app

Branch `monkeh/plusiptv-tv-desktop` = homelessbrian/NuvioPlusIPTV-Mobile @ 4754692 (GPL-3.0), the app on Monkeh's phone,
layout included. Goal: the same app on Android TV / Google TV / Fire TV and on Windows desktop.

Rules: never commit keystores, local.properties, .env or passwords. Never log or commit IPTV links. Self-built apps can't
sign in to Nuvio sync. No installs on his devices and no merges without his yes. Upstream workflows were left out on
purpose so nothing auto-releases from this fork.

## TV (small)
- Done here: `androidApp/src/main/AndroidManifest.xml` now declares touchscreen and leanback as not required and puts
  the default launcher activity in the TV launcher (LEANBACK_LAUNCHER).
- Build the release APK the usual way (`:androidApp:assembleFullRelease` or the flavor his phone uses), signed with a
  NEW key kept outside the repo. Different package from NuvioPlusIPTV's TV app (com.nuvio.tv), so both can sit on a TV.
- Known gap: the layout is touch-first. D-pad works through Compose focus but some screens will need focus fixes
  (bottom tabs, sheets, the guide grid). Note what is hard to reach with a remote.

## Desktop (large)
`composeApp` has Android and iOS targets only. `src/desktopMain` holds 9 leftover actuals from upstream but no
`jvm("desktop")` target is declared. Missing for a desktop target: **177** `expect` declarations with no desktop actual.

Route: add `jvm("desktop")` + `compose.desktop { nativeDistributions { Msi } }`, a `Main.kt` that opens the phone app's
own `App()` (keeps the phone layout), then fill the actuals. Reuse Windows plumbing from cryptomonkeh/Nuvio-HTPC
(same NuvioMobile lineage, GPL-3.0) only where needed: storage dirs, HTTP, and above all the libmpv player bridge
(`src/desktopMain/native/windows/player_bridge.cpp` + its Gradle tasks). Do not bring HTPC's screens or Main.kt.
Live TV desktop actuals already written for HTPC are on Nuvio-HTPC branch `monkeh/nuvioplus-livetv`
(`composeApp/src/desktopMain/kotlin/com/nuvio/app/features/livetv/**`), same package and signatures.
Stub first (TODO-free no-ops that report "not on desktop"), then make the player, storage and Live TV real.

Missing actuals (name - where the expect lives - HTPC file with the same actual name, if any):

- `AddonStorage` - com/nuvio/app/features/addons/AddonPlatform.kt - HTPC: com/nuvio/app/features/addons/AddonPlatform.desktop.kt
- `AppForegroundMonitor` - com/nuvio/app/core/sync/AppForegroundMonitor.kt - HTPC: com/nuvio/app/core/sync/AppForegroundMonitor.desktop.kt
- `AppIconPlatform` - com/nuvio/app/features/settings/AppIconPlatform.kt
- `AshSwarmRenderer` - com/nuvio/app/core/ui/AshSwarmRenderer.kt - HTPC: com/nuvio/app/core/ui/AshSwarmRenderer.desktop.kt
- `AuthStorage` - com/nuvio/app/core/auth/AuthStorage.kt - HTPC: com/nuvio/app/core/auth/AuthStorage.desktop.kt
- `AvatarStorage` - com/nuvio/app/features/profiles/AvatarStorage.kt - HTPC: com/nuvio/app/features/profiles/AvatarStorage.desktop.kt
- `BingeGroupCacheStorage` - com/nuvio/app/features/streams/BingeGroupCacheStorage.kt - HTPC: com/nuvio/app/features/streams/BingeGroupCacheStorage.desktop.kt
- `CalendarStorage` - com/nuvio/app/features/calendar/CalendarStorage.kt
- `CardDepthStyleStorage` - com/nuvio/app/core/ui/CardDepthStyleStorage.kt
- `CollectionCardRemoteImage` - com/nuvio/app/features/home/components/CollectionCardRemoteImage.kt - HTPC: com/nuvio/app/features/home/components/CollectionCardRemoteImage.desktop.kt
- `CollectionMobileSettingsStorage` - com/nuvio/app/features/collection/CollectionMobileSettingsStorage.kt - HTPC: com/nuvio/app/features/collection/CollectionMobileSettingsStorage.desktop.kt
- `CollectionStorage` - com/nuvio/app/features/collection/CollectionStorage.kt - HTPC: com/nuvio/app/features/collection/CollectionStorage.desktop.kt
- `ContinueWatchingEnrichmentStorage` - com/nuvio/app/features/watchprogress/ContinueWatchingEnrichmentStorage.kt - HTPC: com/nuvio/app/features/watchprogress/ContinueWatchingEnrichmentStorage.desktop.kt
- `ContinueWatchingPreferencesStorage` - com/nuvio/app/features/watchprogress/ContinueWatchingPreferencesStorage.kt - HTPC: com/nuvio/app/features/watchprogress/ContinueWatchingPreferencesStorage.desktop.kt
- `CurrentDateProvider` - com/nuvio/app/features/watchprogress/CurrentDateProvider.kt - HTPC: com/nuvio/app/features/watchprogress/CurrentDateProvider.desktop.kt
- `CustomPosterUrlStorage` - com/nuvio/app/core/poster/CustomPosterUrlStorage.kt
- `DebridSettingsStorage` - com/nuvio/app/features/debrid/DebridSettingsStorage.kt - HTPC: com/nuvio/app/features/debrid/DebridSettingsStorage.desktop.kt
- `DeviceLanguagePreferences` - com/nuvio/app/features/player/PlayerLanguagePreferences.kt - HTPC: com/nuvio/app/features/player/PlayerLanguagePreferences.desktop.kt
- `DiscoverSelectionStorage` - com/nuvio/app/features/search/DiscoverSelectionStorage.kt
- `DownloadSubtitleStorage` - com/nuvio/app/features/downloads/DownloadSubtitles.kt
- `DownloadsClock` - com/nuvio/app/features/downloads/DownloadsClock.kt - HTPC: com/nuvio/app/features/downloads/DownloadsClock.desktop.kt
- `DownloadsLiveStatusPlatform` - com/nuvio/app/features/downloads/DownloadsLiveStatusPlatform.kt - HTPC: com/nuvio/app/features/downloads/DownloadsLiveStatusPlatform.desktop.kt
- `DownloadsPlatformDownloader` - com/nuvio/app/features/downloads/DownloadsPlatformDownloader.kt - HTPC: com/nuvio/app/features/downloads/DownloadsPlatformDownloader.desktop.kt
- `DownloadsStorage` - com/nuvio/app/features/downloads/DownloadsStorage.kt - HTPC: com/nuvio/app/features/downloads/DownloadsStorage.desktop.kt
- `EnterImmersivePlayerMode` - com/nuvio/app/features/player/PlayerPlatformEffects.kt - HTPC: com/nuvio/app/features/player/PlayerPlatformEffects.desktop.kt
- `EpgStore` - com/nuvio/app/features/livetv/data/EpgStore.kt - HTPC: com/nuvio/app/features/livetv/data/EpgStore.desktop.kt
- `EpisodeReleaseDatePlatform` - com/nuvio/app/core/time/EpisodeReleaseDatePlatform.kt
- `EpisodeReleaseNotificationPlatform` - com/nuvio/app/features/notifications/EpisodeReleaseNotificationPlatform.kt - HTPC: com/nuvio/app/features/notifications/EpisodeReleaseNotificationPlatform.desktop.kt
- `EpisodeReleaseNotificationsStorage` - com/nuvio/app/features/notifications/EpisodeReleaseNotificationsStorage.kt - HTPC: com/nuvio/app/features/notifications/EpisodeReleaseNotificationsStorage.desktop.kt
- `EpisodeShuffleStorage` - com/nuvio/app/features/shuffle/EpisodeShuffleRepository.kt
- `ExternalPlayerPlatform` - com/nuvio/app/features/player/ExternalPlayerPlatform.kt - HTPC: com/nuvio/app/features/player/ExternalPlayerPlatform.desktop.kt
- `FloatingNavigationBar` - com/nuvio/app/core/ui/FloatingNavigationBar.kt
- `FullscreenPlayerDialog` - com/nuvio/app/features/player/PlayerPlatformEffects.kt
- `HeroTrailerPlayerSurface` - com/nuvio/app/features/details/components/HeroTrailerPlayerSurface.kt - HTPC: com/nuvio/app/features/details/components/HeroTrailerPlayerSurface.desktop.kt
- `HidePlayerSystemBars` - com/nuvio/app/features/player/PlayerPlatformEffects.kt
- `HomeCatalogSettingsStorage` - com/nuvio/app/features/home/HomeCatalogSettingsStorage.kt - HTPC: com/nuvio/app/features/home/HomeCatalogSettingsStorage.desktop.kt
- `LibraryClock` - com/nuvio/app/features/library/LibraryClock.kt - HTPC: com/nuvio/app/features/library/LibraryClock.desktop.kt
- `LibraryDisplaySettingsStorage` - com/nuvio/app/features/library/LibraryDisplaySettingsStorage.kt - HTPC: com/nuvio/app/features/library/LibraryDisplaySettingsStorage.desktop.kt
- `LibraryStorage` - com/nuvio/app/features/library/LibraryStorage.kt - HTPC: com/nuvio/app/features/library/LibraryStorage.desktop.kt
- `LiveTvDns` - com/nuvio/app/features/livetv/data/LiveTvDns.kt - HTPC: com/nuvio/app/features/livetv/data/LiveTvDns.desktop.kt
- `LiveTvDriveHttp` - com/nuvio/app/features/livetv/sync/LiveTvDriveHttp.kt - HTPC: com/nuvio/app/features/livetv/sync/LiveTvDriveHttp.desktop.kt
- `LiveTvFiles` - com/nuvio/app/features/livetv/data/LiveTvFiles.kt - HTPC: com/nuvio/app/features/livetv/data/LiveTvFiles.desktop.kt
- `LiveTvTimeZones` - com/nuvio/app/features/livetv/data/CatchupUrlBuilder.kt - HTPC: com/nuvio/app/features/livetv/data/LiveTvTimeZones.desktop.kt
- `LockPlayerToLandscape` - com/nuvio/app/features/player/PlayerPlatformEffects.kt - HTPC: com/nuvio/app/features/player/PlayerPlatformEffects.desktop.kt
- `ManagePlayerPictureInPicture` - com/nuvio/app/features/player/PlayerPlatformEffects.kt - HTPC: com/nuvio/app/features/player/PlayerPlatformEffects.desktop.kt
- `MdbListSettingsStorage` - com/nuvio/app/features/mdblist/MdbListSettingsStorage.kt - HTPC: com/nuvio/app/features/mdblist/MdbListSettingsStorage.desktop.kt
- `MemberAssetStorage` - com/nuvio/app/features/membership/MemberAssetStorage.kt
- `MetaScreenSettingsStorage` - com/nuvio/app/features/details/MetaScreenSettingsStorage.kt - HTPC: com/nuvio/app/features/details/MetaScreenSettingsStorage.desktop.kt
- `NetworkLibraryPlatform` - com/nuvio/app/features/livetv/record/NetworkLibrary.kt - HTPC: com/nuvio/app/features/livetv/record/NetworkLibraryPlatform.desktop.kt
- `NuvioNativeModalBottomSheet` - com/nuvio/app/core/ui/NativeBottomSheet.kt
- `OfflineRecordings` - com/nuvio/app/features/livetv/record/OfflineRecordings.kt - HTPC: com/nuvio/app/features/livetv/record/OfflineRecordings.desktop.kt
- `OnDemandGenreIndexPlatform` - com/nuvio/app/features/livetv/ondemand/OnDemandGenreIndex.kt - HTPC: com/nuvio/app/features/livetv/ondemand/OnDemandGenreIndexPlatform.desktop.kt
- `OnDemandStore` - com/nuvio/app/features/livetv/ondemand/OnDemandStore.kt - HTPC: com/nuvio/app/features/livetv/ondemand/OnDemandStore.desktop.kt
- `P2pSettingsStorage` - com/nuvio/app/features/p2p/P2pStreaming.kt - HTPC: com/nuvio/app/features/p2p/P2pSettingsStorage.desktop.kt
- `P2pStreamingEngine` - com/nuvio/app/features/p2p/P2pStreaming.kt - HTPC: com/nuvio/app/features/p2p/P2pStreamingEngine.desktop.kt
- `PlatformBackHandler` - com/nuvio/app/core/ui/PlatformBackHandler.kt - HTPC: com/nuvio/app/core/ui/PlatformBackHandler.desktop.kt
- `PlatformLocalAccountDataCleaner` - com/nuvio/app/core/storage/LocalAccountDataCleaner.kt - HTPC: com/nuvio/app/core/storage/PlatformLocalAccountDataCleaner.desktop.kt
- `PlatformMdbListAuthPersistence` - com/nuvio/app/features/mdblist/MdbListPlatform.kt
- `PlatformMdbListSyncStorage` - com/nuvio/app/features/mdblist/MdbListSyncStorage.kt
- `PlatformMultiviewSurface` - com/nuvio/app/features/livetv/multiview/MultiviewPlayer.kt - HTPC: com/nuvio/app/features/livetv/multiview/MultiviewPlayer.desktop.kt
- `PlatformPlayerSurface` - com/nuvio/app/features/player/PlayerEngine.kt - HTPC: com/nuvio/app/features/player/PlayerEngine.desktop.kt
- `PlayerSettingsStorage` - com/nuvio/app/features/player/PlayerSettingsStorage.kt - HTPC: com/nuvio/app/features/player/PlayerSettingsStorage.desktop.kt
- `PlayerTrackPreferenceStorage` - com/nuvio/app/features/player/PlayerTrackPreferenceStorage.kt - HTPC: com/nuvio/app/features/player/PlayerTrackPreferenceStorage.desktop.kt
- `PluginRepository` - com/nuvio/app/features/plugins/PluginRepository.kt
- `PosterCardStyleStorage` - com/nuvio/app/core/ui/PosterCardStyleStorage.kt - HTPC: com/nuvio/app/core/ui/PosterCardStyleStorage.desktop.kt
- `ProfileHoverHapticFeedback` - com/nuvio/app/features/profiles/ProfileHoverHapticFeedback.kt - HTPC: com/nuvio/app/features/profiles/ProfileHoverHapticFeedback.desktop.kt
- `ProfilePinCacheStorage` - com/nuvio/app/features/profiles/ProfilePinCacheStorage.kt - HTPC: com/nuvio/app/features/profiles/ProfilePinCacheStorage.desktop.kt
- `ProfilePinCrypto` - com/nuvio/app/features/profiles/ProfilePinCrypto.kt - HTPC: com/nuvio/app/features/profiles/ProfilePinCrypto.desktop.kt
- `ProfileStorage` - com/nuvio/app/features/profiles/ProfileStorage.kt - HTPC: com/nuvio/app/features/profiles/ProfileStorage.desktop.kt
- `RecordingCommercialPlatform` - com/nuvio/app/features/livetv/record/RecordingCommercialPlatform.kt - HTPC: com/nuvio/app/features/livetv/record/RecordingCommercialPlatform.desktop.kt
- `RecordingDocumentCapturePlatform` - com/nuvio/app/features/livetv/record/documents/RecordingDocumentCapturePlatform.kt - HTPC: com/nuvio/app/features/livetv/record/documents/RecordingDocumentCapturePlatform.desktop.kt
- `RecordingDocumentPlayback` - com/nuvio/app/features/livetv/record/documents/RecordingDocumentPlayback.kt - HTPC: com/nuvio/app/features/livetv/record/documents/RecordingDocumentPlayback.desktop.kt
- `RecordingDocumentStateAccess` - com/nuvio/app/features/livetv/record/documents/RecordingDocumentStateAccess.kt - HTPC: com/nuvio/app/features/livetv/record/documents/RecordingDocumentStateAccess.desktop.kt
- `RecordingOptimizationPlatform` - com/nuvio/app/features/livetv/record/RecordingOptimization.kt - HTPC: com/nuvio/app/features/livetv/record/RecordingOptimizationPlatform.desktop.kt
- `RecordingPlatform` - com/nuvio/app/features/livetv/record/RecordingPlatform.kt - HTPC: com/nuvio/app/features/livetv/record/RecordingPlatform.desktop.kt
- `ResizeForKeyboard` - com/nuvio/app/core/ui/PlatformInsets.kt
- `ResumePromptStorage` - com/nuvio/app/features/watchprogress/ResumePromptStorage.kt - HTPC: com/nuvio/app/features/watchprogress/ResumePromptStorage.desktop.kt
- `SearchHistoryStorage` - com/nuvio/app/features/search/SearchHistoryStorage.kt - HTPC: com/nuvio/app/features/search/SearchHistoryStorage.desktop.kt
- `SeasonViewModeStorage` - com/nuvio/app/features/details/SeasonViewMode.kt - HTPC: com/nuvio/app/features/details/SeasonViewModeStorage.desktop.kt
- `SeekThumbsPlatform` - com/nuvio/app/features/player/thumbs/SeekThumbs.kt
- `SentrySettingsPlatform` - com/nuvio/app/features/settings/SentrySettingsStorage.kt
- `SentrySettingsStorage` - com/nuvio/app/features/settings/SentrySettingsStorage.kt
- `ServerStorage` - com/nuvio/app/features/servers/ServerStorage.kt - HTPC: com/nuvio/app/features/servers/ServerStorage.desktop.kt
- `SharingPlatform` - com/nuvio/app/features/sharing/SharingPlatform.kt
- `SimklAuthStorage` - com/nuvio/app/features/simkl/SimklPlatform.kt - HTPC: com/nuvio/app/features/simkl/SimklStorage.desktop.kt
- `SimklPkceCrypto` - com/nuvio/app/features/simkl/SimklPlatform.kt
- `SimklPlatformClock` - com/nuvio/app/features/simkl/SimklPlatform.kt
- `SimklSyncStorage` - com/nuvio/app/features/simkl/SimklSyncStorage.kt
- `SportsLivePlatform` - com/nuvio/app/features/livetv/sports/SportsLivePlatform.kt - HTPC: com/nuvio/app/features/livetv/sports/SportsLivePlatform.desktop.kt
- `SportsPlatform` - com/nuvio/app/features/livetv/sports/SportsPlatform.kt - HTPC: com/nuvio/app/features/livetv/sports/SportsPlatform.desktop.kt
- `StreamBadgeSettingsStorage` - com/nuvio/app/features/streams/StreamBadgeSettingsStorage.kt - HTPC: com/nuvio/app/features/streams/StreamBadgeSettingsStorage.desktop.kt
- `StreamLinkCacheStorage` - com/nuvio/app/features/streams/StreamLinkCacheStorage.kt - HTPC: com/nuvio/app/features/streams/StreamLinkCacheStorage.desktop.kt
- `SubtitleCacheProvider` - com/nuvio/app/features/player/SubtitleCacheProvider.kt - HTPC: com/nuvio/app/features/player/SubtitleCacheProvider.desktop.kt
- `SubtitleFontStorage` - com/nuvio/app/features/player/SubtitleFonts.kt
- `SyncClientIdentityStorage` - com/nuvio/app/core/sync/SyncClientIdentity.kt - HTPC: com/nuvio/app/core/sync/SyncClientIdentityStorage.desktop.kt
- `ThemeSettingsStorage` - com/nuvio/app/features/settings/ThemeSettingsStorage.kt - HTPC: com/nuvio/app/features/settings/ThemeSettingsStorage.desktop.kt
- `TmdbSettingsStorage` - com/nuvio/app/features/tmdb/TmdbSettingsStorage.kt - HTPC: com/nuvio/app/features/tmdb/TmdbSettingsStorage.desktop.kt
- `TrailerPlaybackResolver` - com/nuvio/app/features/trailer/TrailerPlaybackResolver.kt
- `TraktAuthStorage` - com/nuvio/app/features/trakt/TraktAuthStorage.kt - HTPC: com/nuvio/app/features/trakt/TraktStorage.desktop.kt
- `TraktCommentsStorage` - com/nuvio/app/features/trakt/TraktCommentsStorage.kt - HTPC: com/nuvio/app/features/trakt/TraktCommentsStorage.desktop.kt
- `TraktLibraryStorage` - com/nuvio/app/features/trakt/TraktLibraryStorage.kt - HTPC: com/nuvio/app/features/trakt/TraktStorage.desktop.kt
- `TraktPlatformClock` - com/nuvio/app/features/trakt/TraktPlatformClock.kt - HTPC: com/nuvio/app/features/trakt/TraktPlatformClock.desktop.kt
- `TraktSettingsStorage` - com/nuvio/app/features/trakt/TraktSettingsStorage.kt - HTPC: com/nuvio/app/features/trakt/TraktStorage.desktop.kt
- `UsenetPlatform` - com/nuvio/app/features/usenet/UsenetPlatform.kt
- `WatchProgressClock` - com/nuvio/app/features/watchprogress/WatchProgressClock.kt - HTPC: com/nuvio/app/features/watchprogress/WatchProgressClock.desktop.kt
- `WatchProgressStorage` - com/nuvio/app/features/watchprogress/WatchProgressStorage.kt - HTPC: com/nuvio/app/features/watchprogress/WatchProgressStorage.desktop.kt
- `WatchStatsStorage` - com/nuvio/app/features/watchstats/WatchStatsRepository.kt
- `WatchedClock` - com/nuvio/app/features/watched/WatchedClock.kt - HTPC: com/nuvio/app/features/watched/WatchedClock.desktop.kt
- `WatchedStorage` - com/nuvio/app/features/watched/WatchedStorage.kt - HTPC: com/nuvio/app/features/watched/WatchedStorage.desktop.kt
- `appIconPainter` - com/nuvio/app/core/ui/AppIconPainter.kt - HTPC: com/nuvio/app/core/ui/AppIconPainter.desktop.kt
- `applyExoPlayerNativeMemory` - com/nuvio/app/features/player/PlatformExoPlayback.kt
- `ashSwarmMaxGrainBudget` - com/nuvio/app/core/ui/AshSwarmRenderer.kt - HTPC: com/nuvio/app/core/ui/AshSwarmRenderer.desktop.kt
- `audioSyncIso3Language` - com/nuvio/app/features/audiosync/AudioSyncCompat.kt
- `autoSyncDecodeBytes` - com/nuvio/app/features/autosync/AutoSyncPlatform.kt
- `autoSyncIsCharsetSupported` - com/nuvio/app/features/autosync/AutoSyncPlatform.kt
- `configurePlatformImageLoader` - com/nuvio/app/core/ui/PlatformImageLoader.kt - HTPC: com/nuvio/app/core/ui/PlatformImageLoader.desktop.kt
- `createApiHttpClient` - com/nuvio/app/core/network/ApiHttpClient.kt - HTPC: com/nuvio/app/core/network/ApiHttpClient.desktop.kt
- `currentDateComponents` - com/nuvio/app/features/player/skip/PlayerNextEpisodeRules.kt - HTPC: com/nuvio/app/features/player/skip/DateComponents.desktop.kt
- `currentDeviceClientMetadata` - com/nuvio/app/core/auth/DeviceSessionRegistration.kt - HTPC: com/nuvio/app/core/auth/DeviceSessionRegistration.desktop.kt
- `dismissNativeNuvioBottomSheet` - com/nuvio/app/core/ui/NativeBottomSheet.kt
- `ensureAudioSyncInitialized` - com/nuvio/app/features/audiosync/AudioSyncPlatform.kt
- `epochMs` - com/nuvio/app/features/streams/StreamLinkCacheRepository.kt - HTPC: com/nuvio/app/features/streams/EpochMs.desktop.kt
- `exoNativeMemoryInfo` - com/nuvio/app/features/player/PlatformExoPlayback.kt
- `firstDayOfWeek` - com/nuvio/app/core/format/DateSkeletonDisplay.kt
- `floatingNavigationGlowSupported` - com/nuvio/app/core/ui/FloatingNavigationBar.kt
- `formatCalendarDate` - com/nuvio/app/core/format/ReleaseDateDisplay.kt
- `formatDateSkeleton` - com/nuvio/app/core/format/DateSkeletonDisplay.kt
- `formatLocalDateTime` - com/nuvio/app/core/format/LocalDateTimeDisplay.kt - HTPC: com/nuvio/app/core/format/LocalDateTimeDisplay.desktop.kt
- `formatLocalTime` - com/nuvio/app/core/format/LocalDateTimeDisplay.kt - HTPC: com/nuvio/app/core/format/LocalDateTimeDisplay.desktop.kt
- `getPlatform` - com/nuvio/app/Platform.kt - HTPC: com/nuvio/app/Platform.desktop.kt
- `guideProbeTransportEpoch` - com/nuvio/app/features/livetv/ui/GuideProbeTransportEpoch.kt - HTPC: com/nuvio/app/features/livetv/ui/GuideProbeTransportEpoch.desktop.kt
- `integrationLogoPainter` - com/nuvio/app/features/settings/IntegrationLogoPainter.kt - HTPC: com/nuvio/app/features/settings/IntegrationLogoPainter.desktop.kt
- `isExoNativeMemorySupported` - com/nuvio/app/features/player/PlatformExoPlayback.kt
- `isIos` - com/nuvio/app/Platform.kt - HTPC: com/nuvio/app/Platform.desktop.kt
- `isLiquidGlassNativeTabBarSupported` - com/nuvio/app/core/ui/NativeTabBridge.kt - HTPC: com/nuvio/app/core/ui/NativeTabBridge.desktop.kt
- `isMultiviewSupported` - com/nuvio/app/features/livetv/multiview/MultiviewPlayer.kt - HTPC: com/nuvio/app/features/livetv/multiview/MultiviewPlayer.desktop.kt
- `isValidRankingPattern` - com/nuvio/app/features/usenet/StreamRanking.kt
- `nuvioBottomNavigationBarInsets` - com/nuvio/app/core/ui/PlatformInsets.kt - HTPC: com/nuvio/app/core/ui/NuvioPlatformInsets.desktop.kt
- `nuvioBottomNavigationExtraVerticalPadding` - com/nuvio/app/core/ui/PlatformInsets.kt - HTPC: com/nuvio/app/core/ui/NuvioPlatformInsets.desktop.kt
- `nuvioPlatformExtraBottomPadding` - com/nuvio/app/core/ui/PlatformInsets.kt - HTPC: com/nuvio/app/core/ui/NuvioPlatformInsets.desktop.kt
- `nuvioPlatformExtraTopPadding` - com/nuvio/app/core/ui/PlatformInsets.kt - HTPC: com/nuvio/app/core/ui/NuvioPlatformInsets.desktop.kt
- `platformExitApp` - com/nuvio/app/core/ui/PlatformExitApp.kt - HTPC: com/nuvio/app/core/ui/PlatformExitApp.desktop.kt
- `platformPhysicalTopInset` - com/nuvio/app/core/ui/PlatformInsets.kt
- `platformProvidesImageLoader` - com/nuvio/app/core/ui/PlatformImageLoader.kt
- `playbackCacheUsableSpaceBytes` - com/nuvio/app/features/player/PlatformExoPlayback.kt
- `playbackHeapBufferMaxMb` - com/nuvio/app/features/player/PlaybackBufferSettings.kt
- `playlistPortalDownloadsSupported` - com/nuvio/app/features/livetv/ondemand/PlaylistDownloadSource.kt - HTPC: com/nuvio/app/features/livetv/ondemand/PlaylistDownloadSource.desktop.kt
- `pluginsSettingsContent` - com/nuvio/app/features/settings/PluginsSettingsPage.kt - HTPC: com/nuvio/app/features/settings/PluginsSettingsPage.desktop.kt
- `prepareArtworkBackdrop` - com/nuvio/app/core/ui/ArtworkBackdrop.kt
- `publishLiquidGlassNativeTabBarEnabled` - com/nuvio/app/core/ui/NativeTabBridge.kt - HTPC: com/nuvio/app/core/ui/NativeTabBridge.desktop.kt
- `publishNativeProfileTabIcon` - com/nuvio/app/core/ui/NativeTabBridge.kt - HTPC: com/nuvio/app/core/ui/NativeTabBridge.desktop.kt
- `publishNativeSelectedTab` - com/nuvio/app/core/ui/NativeTabBridge.kt - HTPC: com/nuvio/app/core/ui/NativeTabBridge.desktop.kt
- `publishNativeTabAccentColor` - com/nuvio/app/core/ui/NativeTabBridge.kt - HTPC: com/nuvio/app/core/ui/NativeTabBridge.desktop.kt
- `publishNativeTabBarVisible` - com/nuvio/app/core/ui/NativeTabBridge.kt - HTPC: com/nuvio/app/core/ui/NativeTabBridge.desktop.kt
- `publishNativeTabTitles` - com/nuvio/app/core/ui/NativeTabBridge.kt
- `rememberAudioOutputKey` - com/nuvio/app/features/player/PlayerPlatformEffects.kt
- `rememberExternalPlayerLauncher` - com/nuvio/app/features/player/ExternalPlayerLauncherEffect.kt - HTPC: com/nuvio/app/features/player/ExternalPlayerLauncherEffect.desktop.kt
- `rememberGuideFilePicker` - com/nuvio/app/features/livetv/ui/GuideFilePicker.kt - HTPC: com/nuvio/app/features/livetv/ui/GuideFilePicker.desktop.kt
- `rememberIsInPictureInPicture` - com/nuvio/app/features/player/PlayerPlatformEffects.kt
- `rememberLiveTvBackupExporter` - com/nuvio/app/features/livetv/ui/LiveTvBackupFilePicker.kt - HTPC: com/nuvio/app/features/livetv/ui/LiveTvBackupFilePicker.desktop.kt
- `rememberLiveTvBackupImporter` - com/nuvio/app/features/livetv/ui/LiveTvBackupFilePicker.kt - HTPC: com/nuvio/app/features/livetv/ui/LiveTvBackupFilePicker.desktop.kt
- `rememberMultiviewPlayer` - com/nuvio/app/features/livetv/multiview/MultiviewPlayer.kt - HTPC: com/nuvio/app/features/livetv/multiview/MultiviewPlayer.desktop.kt
- `rememberPlatformPlayerGestureController` - com/nuvio/app/features/player/PlayerPlatformEffects.kt
- `rememberPlaylistDownloadFolderPicker` - com/nuvio/app/features/downloads/PlaylistDownloadFolderPicker.kt - HTPC: com/nuvio/app/features/downloads/PlaylistDownloadFolderPicker.desktop.kt
- `rememberRecordingDocumentPicker` - com/nuvio/app/features/livetv/record/documents/RecordingDocumentPicker.kt - HTPC: com/nuvio/app/features/livetv/record/documents/RecordingDocumentPicker.desktop.kt
- `rememberReportSharer` - com/nuvio/app/features/livetv/ui/ReportSharing.kt - HTPC: com/nuvio/app/features/livetv/ui/ReportSharing.desktop.kt
- `rememberSubtitleFontImporter` - com/nuvio/app/features/player/SubtitleFonts.kt
- `sampleBackdropPixels` - com/nuvio/app/core/ui/BackdropFocus.kt
- `simklBrandPainter` - com/nuvio/app/features/simkl/SimklBrandPainter.kt
- `sportsProbeSupported` - com/nuvio/app/features/livetv/sports/probe/SportsProbeModels.kt - HTPC: com/nuvio/app/features/livetv/sports/probe/SportsProbePlatform.desktop.kt
- `startAudioSyncThread` - com/nuvio/app/features/audiosync/AudioSyncCompat.kt
- `stationCompatibilityText` - com/nuvio/app/features/livetv/model/LiveStationIndex.kt - HTPC: com/nuvio/app/features/livetv/model/LiveStationText.desktop.kt
- `supportsPosterNavigationMotion` - com/nuvio/app/Platform.kt
- `traktBrandPainter` - com/nuvio/app/features/trakt/TraktBrandPainter.kt - HTPC: com/nuvio/app/features/trakt/TraktBrandPainter.desktop.kt
- `traktLoopbackReceiverSupported` - com/nuvio/app/features/trakt/TraktLoopbackReceiver.kt
- `usesNativeNuvioBottomSheet` - com/nuvio/app/core/ui/NativeBottomSheet.kt
- `watchStatsLocalDay` - com/nuvio/app/features/watchstats/WatchStatsModels.kt
