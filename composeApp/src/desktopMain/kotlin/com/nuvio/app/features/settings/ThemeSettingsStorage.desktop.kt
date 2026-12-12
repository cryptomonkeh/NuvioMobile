package com.nuvio.app.features.settings

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey
import kotlinx.serialization.json.JsonObject

internal actual object ThemeSettingsStorage {
    private val store = DesktopStorage.store("nuvio_theme_settings_storage")
    actual fun loadSelectedTheme(profileId: Int): String? = store.getString("selected_theme_" + profileId)
    actual fun saveSelectedTheme(themeName: String) = store.putString(ProfileScopedKey.of("selected_theme"), themeName)
    actual fun loadCustomThemeColors(profileId: Int): String? = store.getString("custom_theme_colors_" + profileId)
    actual fun saveCustomThemeColors(colors: String) = store.putString(ProfileScopedKey.of("custom_theme_colors"), colors)
    actual fun loadAmoledEnabled(): Boolean? = store.getBoolean(ProfileScopedKey.of("amoled_enabled"))
    actual fun saveAmoledEnabled(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("amoled_enabled"), enabled)
    actual fun loadLiquidGlassNativeTabBarEnabled(): Boolean? = store.getBoolean(ProfileScopedKey.of("liquid_glass_native_tab_bar_enabled"))
    actual fun saveLiquidGlassNativeTabBarEnabled(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("liquid_glass_native_tab_bar_enabled"), enabled)
    actual fun loadSelectedAppLanguage(): String? = store.getString(ProfileScopedKey.of("selected_app_language"))
    actual fun saveSelectedAppLanguage(languageCode: String) = store.putString(ProfileScopedKey.of("selected_app_language"), languageCode)
    actual fun applySelectedAppLanguage(languageCode: String) {}
    actual fun loadNavBarStyle(): String? = store.getString(ProfileScopedKey.of("nav_bar_style"))
    actual fun saveNavBarStyle(styleKey: String) = store.putString(ProfileScopedKey.of("nav_bar_style"), styleKey)
    actual fun loadNavBarGlowEnabled(): Boolean? = store.getBoolean(ProfileScopedKey.of("nav_bar_glow_enabled"))
    actual fun saveNavBarGlowEnabled(enabled: Boolean) = store.putBoolean(ProfileScopedKey.of("nav_bar_glow_enabled"), enabled)
    actual fun exportToSyncPayload(): JsonObject = JsonObject(emptyMap())
    actual fun replaceFromSyncPayload(payload: JsonObject) {}
}
