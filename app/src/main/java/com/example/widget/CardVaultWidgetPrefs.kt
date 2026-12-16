package com.example.widget

import android.content.Context

/**
 * Stores per-widget configuration preferences for CardVault Home Screen widgets,
 * including whether the user opted in to show the optional "Copy All" button.
 */
object CardVaultWidgetPrefs {
    private const val PREFS_NAME = "cardvault_widget_prefs"
    private const val KEY_PREFIX_SHOW_COPY_ALL = "show_copy_all_"
    private const val KEY_PENDING_PIN_COPY_ALL = "pending_pin_show_copy_all"
    private const val KEY_PENDING_PIN_TIMESTAMP = "pending_pin_timestamp_ms"
    private const val PENDING_PIN_TTL_MS = 90_000L

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasExplicitConfig(context: Context, appWidgetId: Int): Boolean {
        if (appWidgetId <= 0) return false
        return prefs(context).contains(KEY_PREFIX_SHOW_COPY_ALL + appWidgetId)
    }

    fun isCopyAllEnabled(context: Context, appWidgetId: Int): Boolean {
        if (appWidgetId <= 0) return false
        return prefs(context).getBoolean(KEY_PREFIX_SHOW_COPY_ALL + appWidgetId, false)
    }

    fun setCopyAllEnabled(context: Context, appWidgetId: Int, enabled: Boolean) {
        if (appWidgetId <= 0) return
        prefs(context).edit()
            .putBoolean(KEY_PREFIX_SHOW_COPY_ALL + appWidgetId, enabled)
            .apply()
    }

    fun deleteConfig(context: Context, appWidgetId: Int) {
        if (appWidgetId <= 0) return
        prefs(context).edit()
            .remove(KEY_PREFIX_SHOW_COPY_ALL + appWidgetId)
            .apply()
    }

    /**
     * Records the user's selected "Copy All" choice right before calling
     * AppWidgetManager.requestPinAppWidget(...) from Settings, since Android does not
     * auto-launch the configure activity for pinned widgets.
     */
    fun setPendingPinCopyAll(context: Context, enabled: Boolean, nowMs: Long = System.currentTimeMillis()) {
        prefs(context).edit()
            .putBoolean(KEY_PENDING_PIN_COPY_ALL, enabled)
            .putLong(KEY_PENDING_PIN_TIMESTAMP, nowMs)
            .apply()
    }

    /**
     * Resolves the effective showCopyAll flag for [appWidgetId]. If the widget has not yet
     * been explicitly configured and there is a recent pending pin selection from Settings,
     * adopts and persists that selection for [appWidgetId].
     */
    fun resolveAndAdoptCopyAllEnabled(
        context: Context,
        appWidgetId: Int,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        if (appWidgetId <= 0) return false
        val sp = prefs(context)
        val key = KEY_PREFIX_SHOW_COPY_ALL + appWidgetId
        if (sp.contains(key)) {
            return sp.getBoolean(key, false)
        }
        val pendingTs = sp.getLong(KEY_PENDING_PIN_TIMESTAMP, 0L)
        if (pendingTs > 0L && (nowMs - pendingTs) in 0L..PENDING_PIN_TTL_MS) {
            val adopted = sp.getBoolean(KEY_PENDING_PIN_COPY_ALL, false)
            sp.edit()
                .putBoolean(key, adopted)
                .remove(KEY_PENDING_PIN_COPY_ALL)
                .remove(KEY_PENDING_PIN_TIMESTAMP)
                .apply()
            return adopted
        }
        return false
    }
}
