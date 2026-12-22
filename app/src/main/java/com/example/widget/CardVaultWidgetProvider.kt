package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.CardRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class CardVaultWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_WIDGET_PINNED) {
            val appWidgetId = intent.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )
            val showCopyAll = intent.getBooleanExtra(EXTRA_SHOW_COPY_ALL, false)
            val selectedCardId = intent.getLongExtra(EXTRA_SELECTED_CARD_ID, NO_CARD_ID)
                .takeIf { it > 0L }
            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                CardVaultWidgetPrefs.setCopyAllEnabled(context, appWidgetId, showCopyAll)
                CardVaultWidgetPrefs.setSelectedCardId(context, appWidgetId, selectedCardId)
                val manager = AppWidgetManager.getInstance(context)
                refreshWidgetsAsync(context, manager, intArrayOf(appWidgetId))
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (appWidgetIds.isEmpty()) return
        refreshWidgetsAsync(context, appWidgetManager, appWidgetIds)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        refreshWidgetsAsync(context, appWidgetManager, intArrayOf(appWidgetId), overrideOptions = newOptions)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        for (appWidgetId in appWidgetIds) {
            CardVaultWidgetPrefs.deleteConfig(context, appWidgetId)
        }
    }

    private fun refreshWidgetsAsync(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        overrideOptions: Bundle? = null
    ) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val cards = runCatching {
                    CardRepository(appContext).getCardsSnapshot()
                }.getOrDefault(emptyList())

                for (appWidgetId in appWidgetIds) {
                    val options = overrideOptions ?: runCatching {
                        appWidgetManager.getAppWidgetOptions(appWidgetId)
                    }.getOrNull()
                    val selectedCardId = CardVaultWidgetPrefs.resolveAndAdoptSelectedCardId(appContext, appWidgetId)
                    val state = CardVaultWidgetResolver.resolve(cards, selectedCardId = selectedCardId)
                    val showCopyAll = CardVaultWidgetPrefs.resolveAndAdoptCopyAllEnabled(appContext, appWidgetId)
                    val views = buildResponsiveRemoteViews(
                        context = appContext,
                        appWidgetId = appWidgetId,
                        state = state,
                        options = options,
                        showCopyAllButton = showCopyAll
                    )
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_OPEN_CARD = "com.aistudio.cardvault.ACTION_OPEN_CARD"
        const val ACTION_COPY_ALL_CARD = "com.aistudio.cardvault.ACTION_WIDGET_COPY_ALL"
        const val ACTION_WIDGET_PINNED = "com.aistudio.cardvault.ACTION_WIDGET_PINNED"
        const val EXTRA_CARD_ID = "extra_widget_card_id"
        const val EXTRA_SELECTED_CARD_ID = "extra_widget_selected_card_id"
        const val EXTRA_SHOW_COPY_ALL = "extra_widget_show_copy_all"
        const val NO_CARD_ID = -1L

        const val DEFAULT_WIDTH_DP = 310
        const val DEFAULT_HEIGHT_DP = 190

        fun buildResponsiveRemoteViews(
            context: Context,
            appWidgetId: Int,
            state: WidgetDisplayState,
            options: Bundle?,
            showCopyAllButton: Boolean = false
        ): RemoteViews {
            // On Android 12+ (API 31+), supply exact per-size RemoteViews from OPTION_APPWIDGET_SIZES
            // so portrait and landscape layouts never stretch or overlap.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && options != null) {
                @Suppress("DEPRECATION")
                val sizes = options.getParcelableArrayList<SizeF>(AppWidgetManager.OPTION_APPWIDGET_SIZES)
                if (!sizes.isNullOrEmpty()) {
                    val viewMapping = LinkedHashMap<SizeF, RemoteViews>()
                    for (size in sizes) {
                        val wDp = size.width.roundToInt().coerceAtLeast(110)
                        val hDp = size.height.roundToInt().coerceAtLeast(56)
                        viewMapping[size] = buildRemoteViews(
                            context = context,
                            appWidgetId = appWidgetId,
                            state = state,
                            widthDp = wDp,
                            heightDp = hDp,
                            showCopyAllButton = showCopyAllButton
                        )
                    }
                    if (viewMapping.isNotEmpty()) {
                        return RemoteViews(viewMapping)
                    }
                }
            }

            val (widthDp, heightDp) = resolveWidgetSizeDp(options)
            return buildRemoteViews(
                context = context,
                appWidgetId = appWidgetId,
                state = state,
                widthDp = widthDp,
                heightDp = heightDp,
                showCopyAllButton = showCopyAllButton
            )
        }

        fun resolveWidgetSizeDp(options: Bundle?): Pair<Int, Int> {
            if (options == null) return DEFAULT_WIDTH_DP to DEFAULT_HEIGHT_DP
            val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            val maxW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0)
            val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
            val maxH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)

            // In portrait launchers, MIN_WIDTH x MAX_HEIGHT represents the exact portrait widget bounds
            val widthDp = when {
                minW > 0 -> minW
                maxW > 0 -> maxW
                else -> DEFAULT_WIDTH_DP
            }
            val heightDp = when {
                maxH > 0 -> maxH
                minH > 0 -> minH
                else -> DEFAULT_HEIGHT_DP
            }
            return widthDp to heightDp
        }

        fun buildRemoteViews(
            context: Context,
            appWidgetId: Int,
            state: WidgetDisplayState,
            widthDp: Int = DEFAULT_WIDTH_DP,
            heightDp: Int = DEFAULT_HEIGHT_DP,
            showCopyAllButton: Boolean = false
        ): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_cardvault_pinned)
            val density = context.resources.displayMetrics.density
            val effectiveCopyAll = showCopyAllButton && state.cardId != null

            val renderedBitmap = CardWidgetBitmapRenderer.render(
                state = state,
                widthDp = widthDp,
                heightDp = heightDp,
                density = density,
                showCopyAllButton = effectiveCopyAll
            )
            views.setImageViewBitmap(R.id.widget_bitmap_image, renderedBitmap)
            views.setViewVisibility(R.id.widget_bitmap_image, View.VISIBLE)
            views.setViewVisibility(R.id.widget_fallback_preview, View.GONE)

            // One-tap shortcut launching MainActivity with EXTRA_CARD_ID
            // Attached to the background ImageView (not widget_root) so child Copy All buttons
            // never have their taps intercepted by the parent container.
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                action = ACTION_OPEN_CARD
                data = android.net.Uri.parse("cardvault://widget/open/$appWidgetId")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_CARD_ID, state.cardId ?: NO_CARD_ID)
            }
            val openPendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId * 2,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_bitmap_image, openPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_fallback_preview, openPendingIntent)

            // Optional authenticated Copy All button (only shown if user opted in when adding widget)
            if (effectiveCopyAll) {
                val copyIntent = Intent(context, WidgetCopyAllAuthActivity::class.java).apply {
                    action = ACTION_COPY_ALL_CARD
                    data = android.net.Uri.parse("cardvault://widget/copy/$appWidgetId")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK or
                        Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                    putExtra(EXTRA_CARD_ID, state.cardId ?: NO_CARD_ID)
                }
                val copyPendingIntent = PendingIntent.getActivity(
                    context,
                    appWidgetId * 2 + 1,
                    copyIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val isCompactStrip = heightDp < 118
                if (isCompactStrip) {
                    views.setViewVisibility(R.id.widget_copy_all_btn_bottom, View.GONE)
                    views.setViewVisibility(R.id.widget_copy_all_btn_top, View.VISIBLE)
                    val label = if (widthDp >= 205) {
                        context.getString(R.string.widget_copy_all_label)
                    } else {
                        context.getString(R.string.widget_copy_all_compact_label)
                    }
                    views.setTextViewText(R.id.widget_copy_all_top_text, label)
                    views.setOnClickPendingIntent(R.id.widget_copy_all_btn_top, copyPendingIntent)
                } else {
                    views.setViewVisibility(R.id.widget_copy_all_btn_top, View.GONE)
                    views.setViewVisibility(R.id.widget_copy_all_btn_bottom, View.VISIBLE)
                    views.setTextViewText(
                        R.id.widget_copy_all_bottom_text,
                        context.getString(R.string.widget_copy_all_label)
                    )
                    views.setOnClickPendingIntent(R.id.widget_copy_all_btn_bottom, copyPendingIntent)
                }
            } else {
                views.setViewVisibility(R.id.widget_copy_all_btn_bottom, View.GONE)
                views.setViewVisibility(R.id.widget_copy_all_btn_top, View.GONE)
            }

            return views
        }
    }
}

object CardVaultWidgetUpdater {
    fun requestUpdate(context: Context) {
        runCatching {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val componentName = ComponentName(appContext, CardVaultWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(componentName)
            if (ids.isEmpty()) return

            val updateIntent = Intent(appContext, CardVaultWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            appContext.sendBroadcast(updateIntent)
        }
    }
}
