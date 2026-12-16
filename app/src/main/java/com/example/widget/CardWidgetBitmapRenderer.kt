package com.example.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.ui.graphics.toArgb
import com.example.model.CardColorTheme
import com.example.model.CardNetwork
import com.example.model.CardPattern
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Renders the CardVault Home Screen widget as a crisp, high-DPI neo-brutalist bitmap
 * carrying over the pinned card's full CardColorTheme, CardPattern artwork, EMV chip,
 * bank header, card type badge, tag pill, nickname pill, masked last-4 digits, and network emblem.
 *
 * Adapts cleanly across 3 layout tiers (Compact Strip, Square/Narrow Card, Wide Full Card)
 * with strict collision guards so elements never overlap at any widget size.
 *
 * Security guarantee: NEVER renders full card numbers, expiry dates, holder names, or CVV.
 */
object CardWidgetBitmapRenderer {
    private const val BORDER_INK = 0xFF111111.toInt()
    private const val PAPER_BG = 0xFFF5F5F3.toInt()
    private const val ACCENT_ORANGE = 0xFFFF5A2B.toInt()

    fun render(
        state: WidgetDisplayState,
        widthDp: Int,
        heightDp: Int,
        density: Float,
        showCopyAllButton: Boolean = false
    ): Bitmap {
        val safeWidthDp = widthDp.coerceIn(110, 440)
        val safeHeightDp = heightDp.coerceIn(56, 320)

        // Uniform pixel-per-dp scale on both X and Y axes so circles, chips, and text never stretch
        val targetScale = density.coerceIn(1.5f, 2.75f)
        val rawWidthPx = (safeWidthDp * targetScale).roundToInt()
        val rawHeightPx = (safeHeightDp * targetScale).roundToInt()
        val downscale = min(1f, min(920f / rawWidthPx, 640f / rawHeightPx))
        val widthPx = max(180, (rawWidthPx * downscale).roundToInt())
        val heightPx = max(96, (rawHeightPx * downscale).roundToInt())
        val dp = min(widthPx.toFloat() / safeWidthDp.toFloat(), heightPx.toFloat() / safeHeightDp.toFloat())

        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val isCompactStrip = safeHeightDp < 118
        val isNarrowSquare = !isCompactStrip && safeWidthDp < 235

        val pad = 3.5f * dp
        val shadowOffset = (if (isCompactStrip || isNarrowSquare) 4f else 5f) * dp
        val cornerRadius = (if (isCompactStrip) 15f else 20f) * dp
        val borderWidth = 2f * dp

        val cardRect = RectF(
            pad,
            pad,
            widthPx - pad - shadowOffset,
            heightPx - pad - shadowOffset
        )
        val shadowRect = RectF(
            cardRect.left + shadowOffset,
            cardRect.top + shadowOffset,
            cardRect.right + shadowOffset,
            cardRect.bottom + shadowOffset
        )

        // 1. Hard Neo-Brutalist Offset Drop Shadow
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = BORDER_INK
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(shadowRect, cornerRadius, cornerRadius, shadowPaint)

        // 2. Clipped Card Surface + Full CardColorTheme Pattern
        val clipPath = Path().apply {
            addRoundRect(cardRect, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = state.backgroundColorArgb
            style = Paint.Style.FILL
        }
        canvas.drawRect(cardRect, fillPaint)

        val theme = state.colorTheme
        if (theme != null && theme.isPatterned) {
            drawCardPattern(canvas, cardRect, theme, dp, compact = isCompactStrip || isNarrowSquare)
        } else if (theme == null) {
            drawSubtlePaperDotGrid(canvas, cardRect, dp)
        }

        // 3. Adaptive Content by Layout Tier (zero overlap guaranteed)
        val effectiveCopyAll = showCopyAllButton && state.cardId != null
        when {
            state.cardId == null -> drawEmptyStateContent(canvas, cardRect, state, dp, isCompactStrip)
            isCompactStrip -> drawCompactStripContent(canvas, cardRect, state, dp, safeWidthDp, effectiveCopyAll)
            isNarrowSquare -> drawNarrowSquareCardContent(canvas, cardRect, state, dp, effectiveCopyAll)
            else -> drawWideFullCardContent(canvas, cardRect, state, dp, effectiveCopyAll)
        }

        canvas.restore()

        // 4. Crisp #111111 Neo-Brutalist Outer Border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = BORDER_INK
            style = Paint.Style.STROKE
            strokeWidth = borderWidth
        }
        canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, borderPaint)

        return bitmap
    }

    /**
     * Tier 2: Square / Narrow vertical widgets (e.g., 2x2).
     * Stacks header cleanly vertically so Bank Name, Nickname, Tag, Chip, Last-4, and Network
     * each get clean breathing room with ZERO truncation collisions or overlaps.
     */
    private fun drawNarrowSquareCardContent(
        canvas: Canvas,
        rect: RectF,
        state: WidgetDisplayState,
        dp: Float,
        showCopyAllButton: Boolean
    ) {
        val padH = 12f * dp
        val padV = 12f * dp
        val innerLeft = rect.left + padH
        val innerRight = rect.right - padH
        val innerTop = rect.top + padV
        val innerBottom = rect.bottom - padV
        val innerWidth = innerRight - innerLeft
        val fg = state.foregroundColorArgb
        val isDarkCard = state.colorTheme?.isDarkCard ?: false

        // --- ROW 1: Pin Badge + Full Nickname Pill (uses entire row width cleanly) ---
        val row1Y = innerTop + 10f * dp
        var row1Cursor = innerLeft
        if (state.isPinned) {
            val pinSize = 19f * dp
            drawPinBadge(
                canvas = canvas,
                rect = RectF(row1Cursor, row1Y - pinSize / 2f, row1Cursor + pinSize, row1Y + pinSize / 2f),
                bgColor = ACCENT_ORANGE,
                iconColor = Color.WHITE,
                dp = dp
            )
            row1Cursor += pinSize + 6f * dp
        }
        val row1PillText = if (state.isFallbackUnpinned) "PIN A CARD" else state.pillLabel
        val row1PillBg = if (state.isFallbackUnpinned) ACCENT_ORANGE else PAPER_BG
        val row1PillFg = if (state.isFallbackUnpinned) Color.WHITE else BORDER_INK
        drawPillBadge(
            canvas = canvas,
            anchorX = row1Cursor,
            centerY = row1Y,
            text = row1PillText,
            bgColor = row1PillBg,
            textColor = row1PillFg,
            borderColor = BORDER_INK,
            dp = dp,
            maxPillWidth = (innerRight - row1Cursor).coerceAtLeast(48f * dp),
            alignRight = false
        )

        // --- ROW 2: Bank Name + optional #Tag pill cleanly below Row 1 ---
        val row2Y = row1Y + 23f * dp
        val bankLabel = state.bankName.ifEmpty { state.cardTypeLabel }
        if (bankLabel.isNotEmpty()) {
            val bankPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = applyAlpha(fg, 0.90f)
                textSize = 10f * dp
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                letterSpacing = 0.06f
            }
            val ellipsizedBank = TextUtils.ellipsize(bankLabel, bankPaint, innerWidth, TextUtils.TruncateAt.END).toString()
            val fm = bankPaint.fontMetrics
            canvas.drawText(ellipsizedBank, innerLeft, row2Y - (fm.ascent + fm.descent) / 2f, bankPaint)
        }

        // --- ROW 3 (MIDDLE): Masked Last-4 on left + Metallic Gold EMV Chip on right ---
        val midY = rect.top + rect.height() * 0.58f
        val chipW = 30f * dp
        val chipH = 22f * dp
        val chipRect = RectF(
            innerRight - chipW,
            midY - chipH / 2f,
            innerRight,
            midY + chipH / 2f
        )
        drawEmvChip(canvas, chipRect, dp * 0.88f)

        val numMaxW = (chipRect.left - innerLeft - 8f * dp).coerceAtLeast(56f * dp)
        val numPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fg
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.04f
            textSize = 15f * dp
        }
        val numText = state.maskedLast4
        while (numPaint.measureText(numText) > numMaxW && numPaint.textSize > 10.5f * dp) {
            numPaint.textSize -= 0.75f * dp
        }
        val numFm = numPaint.fontMetrics
        canvas.drawText(numText, innerLeft, midY - (numFm.ascent + numFm.descent) / 2f, numPaint)

        // --- ROW 4 (BOTTOM): Compact Tag or Type badge on left + Network Emblem on right (strict non-overlap) ---
        val bottomY = innerBottom - 11f * dp
        val networkRect = RectF(
            innerRight - 52f * dp,
            bottomY - 11f * dp,
            innerRight,
            bottomY + 11f * dp
        )
        val drawnNetworkW = drawNetworkEmblem(
            canvas = canvas,
            rect = networkRect,
            network = state.network,
            fallbackLabel = state.networkLabel,
            isDarkCard = isDarkCard,
            fgColor = fg,
            dp = dp * 0.90f
        )
        val leftAvailBottomW = (innerRight - drawnNetworkW - 8f * dp - innerLeft)
        // Reserve bottom-left cleanly when the interactive Copy All button overlay is enabled
        if (!showCopyAllButton) {
            if (state.tagLabel.isNotEmpty() && leftAvailBottomW >= 46f * dp) {
                drawTagPill(
                    canvas = canvas,
                    leftEdge = innerLeft,
                    centerY = bottomY,
                    tag = state.tagLabel,
                    dp = dp,
                    maxWidth = leftAvailBottomW
                )
            } else if (state.cardTypeLabel.isNotEmpty() && leftAvailBottomW >= 40f * dp) {
                drawFrostedTypePill(
                    canvas = canvas,
                    leftEdge = innerLeft,
                    centerY = bottomY,
                    text = state.cardTypeLabel,
                    fgColor = fg,
                    dp = dp
                )
            }
        }
    }

    /**
     * Tier 3: Wide Full Credit Card (e.g., 3x2, 4x2, 4x3).
     * Authentic horizontal card layout with strict collision checks on every row.
     */
    private fun drawWideFullCardContent(
        canvas: Canvas,
        rect: RectF,
        state: WidgetDisplayState,
        dp: Float,
        showCopyAllButton: Boolean
    ) {
        val padH = 16f * dp
        val padV = 14f * dp
        val innerLeft = rect.left + padH
        val innerRight = rect.right - padH
        val innerTop = rect.top + padV
        val innerBottom = rect.bottom - padV
        val innerWidth = innerRight - innerLeft
        val fg = state.foregroundColorArgb
        val isDarkCard = state.colorTheme?.isDarkCard ?: false

        // --- TOP ROW ---
        val topRowCenterY = innerTop + 12f * dp
        var leftCursor = innerLeft

        // Right-side Nickname or Prompt pill first so left header never collides
        val rightPillWidth = if (state.isFallbackUnpinned) {
            drawPillBadge(
                canvas = canvas,
                anchorX = innerRight,
                centerY = topRowCenterY,
                text = "PIN A CARD",
                bgColor = ACCENT_ORANGE,
                textColor = Color.WHITE,
                borderColor = BORDER_INK,
                dp = dp,
                maxPillWidth = innerWidth * 0.42f,
                alignRight = true
            )
        } else {
            drawPillBadge(
                canvas = canvas,
                anchorX = innerRight,
                centerY = topRowCenterY,
                text = state.pillLabel,
                bgColor = PAPER_BG,
                textColor = BORDER_INK,
                borderColor = BORDER_INK,
                dp = dp,
                maxPillWidth = innerWidth * 0.44f,
                alignRight = true
            )
        }
        val leftMaxX = (innerRight - rightPillWidth - 8f * dp).coerceAtLeast(innerLeft + 44f * dp)

        if (state.isPinned) {
            val badgeSize = 20f * dp
            val badgeRect = RectF(
                leftCursor,
                topRowCenterY - badgeSize / 2f,
                leftCursor + badgeSize,
                topRowCenterY + badgeSize / 2f
            )
            drawPinBadge(canvas, badgeRect, ACCENT_ORANGE, Color.WHITE, dp)
            leftCursor += badgeSize + 6f * dp
        }

        val bankLabel = state.bankName.ifEmpty { state.networkLabel }
        val typeReserve = if (state.cardTypeLabel.isNotEmpty() && (leftMaxX - leftCursor) > 105f * dp) 46f * dp else 0f
        if (bankLabel.isNotEmpty() && (leftMaxX - leftCursor - typeReserve) >= 36f * dp) {
            val bankPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = applyAlpha(fg, 0.90f)
                textSize = 11.2f * dp
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                letterSpacing = 0.06f
            }
            val availBankW = (leftMaxX - leftCursor - typeReserve).coerceAtLeast(36f * dp)
            val ellipsized = TextUtils.ellipsize(bankLabel, bankPaint, availBankW, TextUtils.TruncateAt.END).toString()
            val fm = bankPaint.fontMetrics
            canvas.drawText(ellipsized, leftCursor, topRowCenterY - (fm.ascent + fm.descent) / 2f, bankPaint)
            leftCursor += bankPaint.measureText(ellipsized) + 6f * dp
        }

        if (state.cardTypeLabel.isNotEmpty() && (leftMaxX - leftCursor) >= 38f * dp) {
            drawFrostedTypePill(
                canvas = canvas,
                leftEdge = leftCursor,
                centerY = topRowCenterY,
                text = state.cardTypeLabel,
                fgColor = fg,
                dp = dp
            )
        }

        // Optional #Tag pill cleanly tucked under top-left when card is tall enough
        if (state.tagLabel.isNotEmpty() && rect.height() >= 148f * dp) {
            drawTagPill(
                canvas = canvas,
                leftEdge = innerLeft,
                centerY = topRowCenterY + 23f * dp,
                tag = state.tagLabel,
                dp = dp,
                maxWidth = innerWidth * 0.48f
            )
        }

        // --- MIDDLE ROW: Masked Card Number + Metallic Gold EMV Chip ---
        val midY = rect.top + rect.height() * 0.56f
        val chipW = 35f * dp
        val chipH = 25f * dp
        val chipRect = RectF(
            innerRight - chipW,
            midY - chipH / 2f,
            innerRight,
            midY + chipH / 2f
        )
        drawEmvChip(canvas, chipRect, dp)

        val numberMaxWidth = (chipRect.left - innerLeft - 10f * dp).coerceAtLeast(72f * dp)
        val numText = state.maskedFullGroups
        val numberPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fg
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.04f
            textSize = 15.2f * dp
        }
        while (numberPaint.measureText(numText) > numberMaxWidth && numberPaint.textSize > 11.2f * dp) {
            numberPaint.textSize -= 0.75f * dp
        }
        val numDisplay = if (numberPaint.measureText(numText) > numberMaxWidth) {
            numberPaint.textSize = 15.2f * dp
            state.maskedLast4
        } else {
            numText
        }
        val numFm = numberPaint.fontMetrics
        canvas.drawText(numDisplay, innerLeft, midY - (numFm.ascent + numFm.descent) / 2f, numberPaint)

        // --- BOTTOM ROW: Strictly bounded cue on left + Authentic Network Emblem on right ---
        val bottomCenterY = innerBottom - 11f * dp
        val networkRect = RectF(
            innerRight - 60f * dp,
            bottomCenterY - 12f * dp,
            innerRight,
            bottomCenterY + 12f * dp
        )
        val drawnNetworkW = drawNetworkEmblem(
            canvas = canvas,
            rect = networkRect,
            network = state.network,
            fallbackLabel = state.networkLabel,
            isDarkCard = isDarkCard,
            fgColor = fg,
            dp = dp
        )

        val cueMaxW = (innerRight - drawnNetworkW - 10f * dp) - innerLeft
        // When the interactive Copy All button overlay is enabled, leave bottom-left clear for it
        if (!showCopyAllButton && cueMaxW >= 48f * dp) {
            val cuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = applyAlpha(fg, 0.74f)
                textSize = 9f * dp
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                letterSpacing = 0.07f
            }
            val fullCue = if (state.isFallbackUnpinned) "TAP TO VIEW OR PIN CARD" else "CARDVAULT  •  TAP TO OPEN"
            val shortCue = if (state.isFallbackUnpinned) "TAP TO PIN" else "TAP TO OPEN"
            val chosenCue = when {
                cuePaint.measureText(fullCue) <= cueMaxW -> fullCue
                cuePaint.measureText(shortCue) <= cueMaxW -> shortCue
                else -> TextUtils.ellipsize(shortCue, cuePaint, cueMaxW, TextUtils.TruncateAt.END).toString()
            }
            val cueFm = cuePaint.fontMetrics
            canvas.drawText(chosenCue, innerLeft, bottomCenterY - (cueFm.ascent + cueFm.descent) / 2f, cuePaint)
        }
    }

    /**
     * Tier 1: Compact Strip widgets (e.g., 2x1, 3x1, 4x1).
     */
    private fun drawCompactStripContent(
        canvas: Canvas,
        rect: RectF,
        state: WidgetDisplayState,
        dp: Float,
        widthDp: Int,
        showCopyAllButton: Boolean
    ) {
        val padH = 11f * dp
        val padV = 8f * dp
        val innerLeft = rect.left + padH
        val innerRight = rect.right - padH
        val innerTop = rect.top + padV
        val innerBottom = rect.bottom - padV
        val innerWidth = innerRight - innerLeft
        val fg = state.foregroundColorArgb
        val isDarkCard = state.colorTheme?.isDarkCard ?: false

        // Top Row: Pin + Nickname Pill on left, optional Copy All overlay reserve or Bank/Prompt on right
        val topCenterY = innerTop + 10f * dp
        val rightReserved = if (showCopyAllButton) {
            // Reserve top-right space strictly for the interactive Copy All pill overlay
            (if (widthDp >= 205) 86f else 64f) * dp
        } else if (state.isFallbackUnpinned) {
            drawPillBadge(
                canvas = canvas,
                anchorX = innerRight,
                centerY = topCenterY,
                text = "PIN A CARD",
                bgColor = ACCENT_ORANGE,
                textColor = Color.WHITE,
                borderColor = BORDER_INK,
                dp = dp,
                maxPillWidth = innerWidth * 0.44f,
                alignRight = true
            ) + 6f * dp
        } else if (state.bankName.isNotEmpty() && widthDp >= 220) {
            val bankPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = applyAlpha(fg, 0.85f)
                textSize = 9.5f * dp
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                letterSpacing = 0.06f
            }
            val avail = innerWidth * 0.34f
            val label = TextUtils.ellipsize(state.bankName, bankPaint, avail, TextUtils.TruncateAt.END).toString()
            val w = bankPaint.measureText(label)
            val fm = bankPaint.fontMetrics
            canvas.drawText(label, innerRight - w, topCenterY - (fm.ascent + fm.descent) / 2f, bankPaint)
            w + 8f * dp
        } else {
            0f
        }

        var leftCursor = innerLeft
        if (state.isPinned) {
            val pinSize = 17f * dp
            drawPinBadge(
                canvas = canvas,
                rect = RectF(leftCursor, topCenterY - pinSize / 2f, leftCursor + pinSize, topCenterY + pinSize / 2f),
                bgColor = ACCENT_ORANGE,
                iconColor = Color.WHITE,
                dp = dp
            )
            leftCursor += pinSize + 5f * dp
        }
        val maxNickWidth = (innerRight - rightReserved - leftCursor).coerceAtLeast(48f * dp)
        drawPillBadge(
            canvas = canvas,
            anchorX = leftCursor,
            centerY = topCenterY,
            text = state.pillLabel,
            bgColor = PAPER_BG,
            textColor = BORDER_INK,
            borderColor = BORDER_INK,
            dp = dp,
            maxPillWidth = maxNickWidth,
            alignRight = false
        )

        // Bottom Row: Optional Mini Gold EMV Chip + Masked Last 4 on left, Network Emblem on right
        val bottomCenterY = innerBottom - 9.5f * dp
        val drawnNetworkW = drawNetworkEmblem(
            canvas = canvas,
            rect = RectF(innerRight - 50f * dp, bottomCenterY - 10f * dp, innerRight, bottomCenterY + 10f * dp),
            network = state.network,
            fallbackLabel = state.networkLabel,
            isDarkCard = isDarkCard,
            fgColor = fg,
            dp = dp * 0.85f
        )

        var bottomLeft = innerLeft
        val showMiniChip = widthDp >= 205
        if (showMiniChip) {
            val miniChipW = 21f * dp
            val miniChipH = 15f * dp
            drawEmvChip(
                canvas = canvas,
                rect = RectF(bottomLeft, bottomCenterY - miniChipH / 2f, bottomLeft + miniChipW, bottomCenterY + miniChipH / 2f),
                dp = dp * 0.70f
            )
            bottomLeft += miniChipW + 7f * dp
        }

        val numMaxW = (innerRight - drawnNetworkW - 8f * dp - bottomLeft).coerceAtLeast(52f * dp)
        val numPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fg
            textSize = 14f * dp
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.05f
        }
        val numText = if (widthDp >= 280 && numPaint.measureText(state.maskedFullGroups) <= numMaxW) {
            state.maskedFullGroups
        } else {
            state.maskedLast4
        }
        while (numPaint.measureText(numText) > numMaxW && numPaint.textSize > 10f * dp) {
            numPaint.textSize -= 0.75f * dp
        }
        val numFm = numPaint.fontMetrics
        canvas.drawText(numText, bottomLeft, bottomCenterY - (numFm.ascent + numFm.descent) / 2f, numPaint)
    }

    private fun drawEmptyStateContent(
        canvas: Canvas,
        rect: RectF,
        state: WidgetDisplayState,
        dp: Float,
        isCompact: Boolean
    ) {
        val padH = 13f * dp
        val padV = 11f * dp
        val innerLeft = rect.left + padH
        val innerRight = rect.right - padH
        val innerTop = rect.top + padV
        val innerBottom = rect.bottom - padV

        val topY = innerTop + 10f * dp
        val emblemSize = (if (isCompact) 18f else 22f) * dp
        drawCardVaultEmblem(
            canvas = canvas,
            left = innerRight - emblemSize,
            top = topY - emblemSize / 2f,
            size = emblemSize,
            dp = dp
        )

        val pinSize = 17f * dp
        drawPinBadge(
            canvas = canvas,
            rect = RectF(innerLeft, topY - pinSize / 2f, innerLeft + pinSize, topY + pinSize / 2f),
            bgColor = PAPER_BG,
            iconColor = CardVaultWidgetResolver.NEOBRUTALIST_MUTED_PIN_ARGB,
            dp = dp
        )
        drawPillBadge(
            canvas = canvas,
            anchorX = innerLeft + pinSize + 6f * dp,
            centerY = topY,
            text = state.pillLabel,
            bgColor = PAPER_BG,
            textColor = BORDER_INK,
            borderColor = BORDER_INK,
            dp = dp,
            maxPillWidth = (innerRight - emblemSize - 8f * dp - (innerLeft + pinSize + 6f * dp)).coerceAtLeast(48f * dp),
            alignRight = false
        )

        val bottomY = innerBottom - 10f * dp
        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ACCENT_ORANGE
            textSize = 9.5f * dp
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val bw = brandPaint.measureText(state.networkLabel)
        val bfm = brandPaint.fontMetrics
        canvas.drawText(state.networkLabel, innerRight - bw, bottomY - (bfm.ascent + bfm.descent) / 2f, brandPaint)

        val promptMaxW = (innerRight - bw - 8f * dp - innerLeft).coerceAtLeast(48f * dp)
        val promptPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = BORDER_INK
            textSize = (if (isCompact) 12.5f else 14f) * dp
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val promptText = TextUtils.ellipsize(state.maskedLast4, promptPaint, promptMaxW, TextUtils.TruncateAt.END).toString()
        val fm = promptPaint.fontMetrics
        canvas.drawText(promptText, innerLeft, bottomY - (fm.ascent + fm.descent) / 2f, promptPaint)
    }

    private fun drawPinBadge(
        canvas: Canvas,
        rect: RectF,
        bgColor: Int,
        iconColor: Int,
        dp: Float
    ) {
        val r = 6f * dp
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColor
            style = Paint.Style.FILL
        }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = BORDER_INK
            style = Paint.Style.STROKE
            strokeWidth = 1.2f * dp
        }
        canvas.drawRoundRect(rect, r, r, fill)
        canvas.drawRoundRect(rect, r, r, stroke)

        canvas.save()
        canvas.translate(rect.centerX(), rect.centerY())
        canvas.rotate(35f)
        val s = rect.width() * 0.28f
        val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = iconColor
            style = Paint.Style.FILL
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawRoundRect(RectF(-s * 0.85f, -s * 1.15f, s * 0.85f, -s * 0.65f), s * 0.25f, s * 0.25f, pinPaint)
        val body = Path().apply {
            moveTo(-s * 0.55f, -s * 0.65f)
            lineTo(s * 0.55f, -s * 0.65f)
            lineTo(s * 0.95f, s * 0.20f)
            lineTo(-s * 0.95f, s * 0.20f)
            close()
        }
        canvas.drawPath(body, pinPaint)
        pinPaint.style = Paint.Style.STROKE
        pinPaint.strokeWidth = max(1.4f * dp, s * 0.34f)
        canvas.drawLine(0f, s * 0.15f, 0f, s * 1.2f, pinPaint)
        canvas.restore()
    }

    private fun drawPillBadge(
        canvas: Canvas,
        anchorX: Float,
        centerY: Float,
        text: String,
        bgColor: Int,
        textColor: Int,
        borderColor: Int,
        dp: Float,
        maxPillWidth: Float,
        alignRight: Boolean
    ): Float {
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = 10f * dp
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val padH = 7.5f * dp
        val padV = 3.2f * dp
        val ellipsized = TextUtils.ellipsize(
            text,
            textPaint,
            (maxPillWidth - padH * 2f).coerceAtLeast(24f * dp),
            TextUtils.TruncateAt.END
        ).toString()
        val textW = textPaint.measureText(ellipsized)
        val fm = textPaint.fontMetrics
        val pillW = min(maxPillWidth, textW + padH * 2f)
        val pillH = (fm.descent - fm.ascent) + padV * 2f
        val left = if (alignRight) anchorX - pillW else anchorX
        val pillRect = RectF(left, centerY - pillH / 2f, left + pillW, centerY + pillH / 2f)
        val radius = 8f * dp

        canvas.drawRoundRect(
            pillRect,
            radius,
            radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor; style = Paint.Style.FILL }
        )
        canvas.drawRoundRect(
            pillRect,
            radius,
            radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = borderColor
                style = Paint.Style.STROKE
                strokeWidth = 1.25f * dp
            }
        )
        canvas.drawText(ellipsized, pillRect.left + padH, centerY - (fm.ascent + fm.descent) / 2f, textPaint)
        return pillW
    }

    private fun drawFrostedTypePill(
        canvas: Canvas,
        leftEdge: Float,
        centerY: Float,
        text: String,
        fgColor: Int,
        dp: Float
    ): Float {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fgColor
            textSize = 8.4f * dp
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val padH = 5.5f * dp
        val padV = 2.5f * dp
        val w = paint.measureText(text) + padH * 2f
        val fm = paint.fontMetrics
        val h = (fm.descent - fm.ascent) + padV * 2f
        val rect = RectF(leftEdge, centerY - h / 2f, leftEdge + w, centerY + h / 2f)
        val r = 5f * dp

        canvas.drawRoundRect(
            rect,
            r,
            r,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = applyAlpha(fgColor, 0.14f)
                style = Paint.Style.FILL
            }
        )
        canvas.drawRoundRect(
            rect,
            r,
            r,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = applyAlpha(fgColor, 0.36f)
                style = Paint.Style.STROKE
                strokeWidth = 0.9f * dp
            }
        )
        canvas.drawText(text, leftEdge + padH, centerY - (fm.ascent + fm.descent) / 2f, paint)
        return w
    }

    private fun drawTagPill(
        canvas: Canvas,
        leftEdge: Float,
        centerY: Float,
        tag: String,
        dp: Float,
        maxWidth: Float
    ) {
        val hashPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ACCENT_ORANGE
            textSize = 9.2f * dp
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = BORDER_INK
            textSize = 9.2f * dp
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val padH = 6f * dp
        val padV = 2.5f * dp
        val hashW = hashPaint.measureText("#")
        val ellipsized = TextUtils.ellipsize(
            tag,
            labelPaint,
            (maxWidth - padH * 2f - hashW - 2f * dp).coerceAtLeast(20f * dp),
            TextUtils.TruncateAt.END
        ).toString()
        val labelW = labelPaint.measureText(ellipsized)
        val fm = labelPaint.fontMetrics
        val pillW = min(maxWidth, padH * 2f + hashW + 1.5f * dp + labelW)
        val pillH = (fm.descent - fm.ascent) + padV * 2f
        val rect = RectF(leftEdge, centerY - pillH / 2f, leftEdge + pillW, centerY + pillH / 2f)
        val r = 6.5f * dp

        canvas.drawRoundRect(
            rect,
            r,
            r,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PAPER_BG; style = Paint.Style.FILL }
        )
        canvas.drawRoundRect(
            rect,
            r,
            r,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = BORDER_INK
                style = Paint.Style.STROKE
                strokeWidth = 1.1f * dp
            }
        )
        val baseline = centerY - (fm.ascent + fm.descent) / 2f
        canvas.drawText("#", rect.left + padH, baseline, hashPaint)
        canvas.drawText(ellipsized, rect.left + padH + hashW + 1.5f * dp, baseline, labelPaint)
    }

    private fun drawEmvChip(canvas: Canvas, rect: RectF, dp: Float) {
        val radius = 5.5f * dp
        val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left,
                rect.top,
                rect.right,
                rect.bottom,
                intArrayOf(0xFFF3D98B.toInt(), 0xFFD9AE4C.toInt(), 0xFFC5932E.toInt()),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(rect, radius, radius, chipPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF7A5A16.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 1.0f * dp
        }
        val v1 = rect.left + rect.width() * 0.34f
        val v2 = rect.left + rect.width() * 0.66f
        val h1 = rect.top + rect.height() * 0.34f
        val h2 = rect.top + rect.height() * 0.66f
        canvas.drawLine(rect.left, h1, v1, h1, linePaint)
        canvas.drawLine(rect.left, h2, v1, h2, linePaint)
        canvas.drawLine(v2, h1, rect.right, h1, linePaint)
        canvas.drawLine(v2, h2, rect.right, h2, linePaint)
        canvas.drawRoundRect(RectF(v1, rect.top + 3f * dp, v2, rect.bottom - 3f * dp), 2f * dp, 2f * dp, linePaint)
        canvas.drawRoundRect(rect, radius, radius, linePaint)
    }

    /**
     * Draws the payment network emblem aligned to rect.right and returns the exact width occupied
     * so left-hand content can guarantee zero overlap.
     */
    private fun drawNetworkEmblem(
        canvas: Canvas,
        rect: RectF,
        network: CardNetwork?,
        fallbackLabel: String,
        isDarkCard: Boolean,
        fgColor: Int,
        dp: Float
    ): Float {
        return when (network) {
            CardNetwork.MASTERCARD -> {
                val r = min(rect.height() * 0.45f, rect.width() * 0.27f)
                val cy = rect.centerY()
                val cx2 = rect.right - r
                val cx1 = cx2 - r * 1.18f
                val redPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFEB001B.toInt() }
                val amberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF79E1B.toInt() }
                val blendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF5F00.toInt() }
                canvas.drawCircle(cx1, cy, r, redPaint)
                canvas.drawCircle(cx2, cy, r, amberPaint)
                canvas.save()
                val clip1 = Path().apply { addCircle(cx1, cy, r, Path.Direction.CW) }
                canvas.clipPath(clip1)
                canvas.drawCircle(cx2, cy, r, blendPaint)
                canvas.restore()
                (rect.right - (cx1 - r))
            }
            CardNetwork.VISA -> {
                val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isDarkCard) Color.WHITE else 0xFF1A1F71.toInt()
                    textSize = rect.height() * 0.72f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                    letterSpacing = 0.04f
                }
                val text = "VISA"
                val w = paint.measureText(text)
                val fm = paint.fontMetrics
                canvas.drawText(text, rect.right - w, rect.centerY() - (fm.ascent + fm.descent) / 2f, paint)
                w
            }
            CardNetwork.RUPAY -> {
                val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isDarkCard) Color.WHITE else 0xFF1D2C7A.toInt()
                    textSize = rect.height() * 0.56f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                }
                val chevronW = 11f * dp
                val text = "RuPay"
                val textW = textPaint.measureText(text)
                val totalW = textW + chevronW
                val startX = rect.right - totalW
                val fm = textPaint.fontMetrics
                canvas.drawText(text, startX, rect.centerY() - (fm.ascent + fm.descent) / 2f, textPaint)

                val cx = rect.right - chevronW + 1.5f * dp
                val cy = rect.centerY()
                val h = rect.height() * 0.34f
                val orangeChevron = Path().apply {
                    moveTo(cx, cy - h)
                    lineTo(cx + 4.5f * dp, cy)
                    lineTo(cx, cy + h)
                    lineTo(cx + 2.3f * dp, cy + h)
                    lineTo(cx + 6.8f * dp, cy)
                    lineTo(cx + 2.3f * dp, cy - h)
                    close()
                }
                canvas.drawPath(orangeChevron, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF6B00.toInt() })
                val greenChevron = Path().apply {
                    moveTo(cx + 3.5f * dp, cy - h)
                    lineTo(cx + 8.0f * dp, cy)
                    lineTo(cx + 3.5f * dp, cy + h)
                    lineTo(cx + 5.8f * dp, cy + h)
                    lineTo(cx + 10.3f * dp, cy)
                    lineTo(cx + 5.8f * dp, cy - h)
                    close()
                }
                canvas.drawPath(greenChevron, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF138808.toInt() })
                totalW
            }
            CardNetwork.AMERICAN_EXPRESS -> {
                val boxW = min(rect.width(), 42f * dp)
                val boxH = min(rect.height(), 19f * dp)
                val boxRect = RectF(rect.right - boxW, rect.centerY() - boxH / 2f, rect.right, rect.centerY() + boxH / 2f)
                canvas.drawRoundRect(
                    boxRect,
                    4f * dp,
                    4f * dp,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF006FCF.toInt() }
                )
                val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 9.2f * dp
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    letterSpacing = 0.05f
                }
                val w = paint.measureText("AMEX")
                val fm = paint.fontMetrics
                canvas.drawText("AMEX", boxRect.centerX() - w / 2f, boxRect.centerY() - (fm.ascent + fm.descent) / 2f, paint)
                boxW
            }
            else -> {
                val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = fgColor
                    textSize = 10f * dp
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    letterSpacing = 0.07f
                }
                val w = paint.measureText(fallbackLabel)
                val fm = paint.fontMetrics
                canvas.drawText(fallbackLabel, rect.right - w, rect.centerY() - (fm.ascent + fm.descent) / 2f, paint)
                w
            }
        }
    }

    private fun drawCardVaultEmblem(
        canvas: Canvas,
        left: Float,
        top: Float,
        size: Float,
        dp: Float
    ) {
        val gap = size * 0.12f
        val cell = (size - gap) / 2f
        val r = cell * 0.22f
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = BORDER_INK
            style = Paint.Style.STROKE
            strokeWidth = 1.1f * dp
        }
        val cells = listOf(
            Triple(left, top, 0xFFDADAD5.toInt()),
            Triple(left + cell + gap, top, ACCENT_ORANGE),
            Triple(left, top + cell + gap, BORDER_INK),
            Triple(left + cell + gap, top + cell + gap, 0xFFDADAD5.toInt())
        )
        for ((x, y, col) in cells) {
            val cr = RectF(x, y, x + cell, y + cell)
            canvas.drawRoundRect(cr, r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col })
            canvas.drawRoundRect(cr, r, r, border)
        }
    }

    private fun drawSubtlePaperDotGrid(canvas: Canvas, rect: RectF, dp: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x18111111
            style = Paint.Style.FILL
        }
        val step = 12f * dp
        val radius = 1f * dp
        var y = rect.top + step * 0.5f
        while (y < rect.bottom) {
            var x = rect.left + step * 0.5f
            while (x < rect.right) {
                canvas.drawCircle(x, y, radius, paint)
                x += step
            }
            y += step
        }
    }

    /**
     * Replicates all 29 CardPattern styles from CreditCardItem.kt on android.graphics.Canvas.
     */
    private fun drawCardPattern(
        canvas: Canvas,
        rect: RectF,
        theme: CardColorTheme,
        dp: Float,
        compact: Boolean
    ) {
        val primary = theme.patternColor.toArgb()
        val secondary = theme.secondaryPatternColor.toArgb()
        val w = rect.width()
        val h = rect.height()
        val l = rect.left
        val t = rect.top

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.STROKE
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.FILL
        }

        when (theme.pattern) {
            CardPattern.NONE -> Unit
            CardPattern.DIAGONAL -> {
                val (step, sw) = when (theme) {
                    CardColorTheme.PATTERNED -> (if (compact) 7f else 8f) * dp to 1.15f * dp
                    CardColorTheme.GOLD_METAL -> (if (compact) 9f else 14f) * dp to (if (compact) 3.5f else 6f) * dp
                    else -> (if (compact) 8f else 11f) * dp to (if (compact) 2.5f else 4f) * dp
                }
                strokePaint.strokeWidth = sw
                var d = -h
                while (d < w + h) {
                    canvas.drawLine(l + d, t + h, l + d + h, t, strokePaint)
                    d += step
                }
            }
            CardPattern.DOTS, CardPattern.HALFTONE -> {
                val step = (if (compact) 9f else 14f) * dp
                val radius = (if (compact) 1.5f else 2f) * dp
                var y = t + step * 0.5f
                while (y < rect.bottom + radius) {
                    var x = l + step * 0.5f
                    while (x < rect.right + radius) {
                        canvas.drawCircle(x, y, radius, fillPaint)
                        x += step
                    }
                    y += step
                }
            }
            CardPattern.GRID, CardPattern.GRAPH_GRID -> {
                val isFine = theme.pattern == CardPattern.GRAPH_GRID
                val step = (if (isFine) 12f else 18f) * dp
                strokePaint.strokeWidth = 1f * dp
                var x = l + step
                while (x < rect.right) {
                    canvas.drawLine(x, t, x, rect.bottom, strokePaint)
                    x += step
                }
                var y = t + step
                while (y < rect.bottom) {
                    canvas.drawLine(l, y, rect.right, y, strokePaint)
                    y += step
                }
            }
            CardPattern.CROSSHATCH, CardPattern.DIAMOND, CardPattern.FINE_LATTICE -> {
                val step = when (theme.pattern) {
                    CardPattern.DIAMOND -> 20f * dp
                    CardPattern.FINE_LATTICE -> 15f * dp
                    else -> 11f * dp
                }
                strokePaint.strokeWidth = (if (theme.pattern == CardPattern.FINE_LATTICE) 1f else 1.25f) * dp
                var d = -h
                while (d < w + h) {
                    canvas.drawLine(l + d, t, l + d + h, t + h, strokePaint)
                    canvas.drawLine(l + d, t + h, l + d + h, t, strokePaint)
                    d += step
                }
            }
            CardPattern.WAVES -> {
                val count = if (compact) 4 else 6
                strokePaint.strokeWidth = 1.8f * dp
                val amp = (if (compact) 4f else 7f) * dp
                val vStep = h / (count + 1)
                for (i in 1..count) {
                    val baseY = t + vStep * i
                    val path = Path().apply {
                        moveTo(l, baseY)
                        quadTo(l + w * 0.5f, baseY + amp, rect.right, baseY)
                    }
                    canvas.drawPath(path, strokePaint)
                }
            }
            CardPattern.BLUEPRINT -> {
                val step = 16f * dp
                strokePaint.strokeWidth = 1f * dp
                var x = l + step
                while (x < rect.right) {
                    canvas.drawLine(x, t, x, rect.bottom, strokePaint)
                    x += step
                }
                var y = t + step
                while (y < rect.bottom) {
                    canvas.drawLine(l, y, rect.right, y, strokePaint)
                    y += step
                }
                strokePaint.color = secondary
                strokePaint.strokeWidth = 1.6f * dp
                canvas.drawCircle(l + w * 0.90f, t + h * 0.14f, h * 0.50f, strokePaint)
            }
            CardPattern.VERTICAL_BANDS -> {
                val bandW = (if (compact) 12f else 22f) * dp
                var x = l + bandW * 0.5f
                while (x < rect.right) {
                    canvas.drawRect(x, t, x + bandW, rect.bottom, fillPaint)
                    x += bandW * 2f
                }
            }
            CardPattern.BRUSHED, CardPattern.PINSTRIPE -> {
                val step = (if (theme.pattern == CardPattern.BRUSHED) 3f else 10f) * dp
                strokePaint.strokeWidth = (if (theme.pattern == CardPattern.BRUSHED) 0.95f else 1.4f) * dp
                var y = t + step * 0.5f
                while (y < rect.bottom) {
                    canvas.drawLine(l, y, rect.right, y, strokePaint)
                    y += step
                }
            }
            CardPattern.ARCS -> {
                strokePaint.strokeWidth = 2f * dp
                for (factor in listOf(0.42f, 0.68f, 0.94f)) {
                    canvas.drawCircle(l + w * 0.98f, t + h * 0.98f, h * factor, strokePaint)
                }
            }
            CardPattern.DUAL_EDGE -> {
                val barW = 5.5f * dp
                canvas.drawRect(l, t, l + barW, rect.bottom, fillPaint)
                fillPaint.color = secondary
                canvas.drawRect(l + barW, t, l + barW * 2f, rect.bottom, fillPaint)
            }
            CardPattern.DUOTONE_SPLIT -> {
                val path = Path().apply {
                    moveTo(l + w * 0.48f, t)
                    lineTo(rect.right, t)
                    lineTo(rect.right, rect.bottom)
                    lineTo(l + w * 0.25f, rect.bottom)
                    close()
                }
                canvas.drawPath(path, fillPaint)
            }
            CardPattern.CHEVRON -> {
                val count = if (compact) 4 else 5
                strokePaint.strokeWidth = 2f * dp
                val dip = h * 0.11f
                val vStep = h / (count + 0.5f)
                for (i in 0..count) {
                    val baseY = t + vStep * i + vStep * 0.15f
                    val path = Path().apply {
                        moveTo(l, baseY)
                        lineTo(l + w * 0.5f, baseY + dip)
                        lineTo(rect.right, baseY)
                    }
                    canvas.drawPath(path, strokePaint)
                }
            }
            CardPattern.CORNER_TRIANGLES -> {
                val tr = Path().apply {
                    moveTo(l + w * 0.66f, t)
                    lineTo(rect.right, t)
                    lineTo(rect.right, t + h * 0.50f)
                    close()
                }
                val bl = Path().apply {
                    moveTo(l, t + h * 0.60f)
                    lineTo(l + w * 0.26f, rect.bottom)
                    lineTo(l, rect.bottom)
                    close()
                }
                canvas.drawPath(tr, fillPaint)
                canvas.drawPath(bl, fillPaint)
            }
            CardPattern.PRISM_FACETS -> {
                val colW = (if (compact) 16f else 26f) * dp
                strokePaint.strokeWidth = 1.4f * dp
                var x = l + colW * 0.5f
                while (x < rect.right + colW) {
                    canvas.drawLine(x, t, x, rect.bottom, strokePaint)
                    canvas.drawLine(x, rect.bottom, x + colW * 0.72f, t, strokePaint)
                    x += colW
                }
            }
            CardPattern.UPPER_BAND -> {
                canvas.drawRect(l, t + h * 0.24f, rect.right, t + h * 0.38f, fillPaint)
            }
            CardPattern.CORNER_CHECKER -> {
                val cols = 4
                val rows = 3
                val cell = h * (if (compact) 0.18f else 0.11f)
                val startX = rect.right - cols * cell
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        if ((r + c) % 2 == 0) {
                            canvas.drawRect(startX + c * cell, t + r * cell, startX + (c + 1) * cell, t + (r + 1) * cell, fillPaint)
                        }
                    }
                }
            }
            CardPattern.RADAR_ARCS -> {
                strokePaint.strokeWidth = 1.5f * dp
                for (factor in listOf(0.28f, 0.52f, 0.76f, 1.00f)) {
                    canvas.drawCircle(rect.right, t + h * 0.50f, h * factor, strokePaint)
                }
            }
            CardPattern.SUNBURST_RAYS -> {
                strokePaint.strokeWidth = 5f * dp
                canvas.drawLine(rect.right, rect.bottom, l + w * 0.64f, t, strokePaint)
                canvas.drawLine(rect.right, rect.bottom, l + w * 0.28f, t + h * 0.34f, strokePaint)
                canvas.drawLine(rect.right, rect.bottom, l + w * 0.86f, t, strokePaint)
            }
            CardPattern.LUXURY_FRAME -> {
                val outerInset = 7f * dp
                val innerInset = 10.5f * dp
                strokePaint.strokeWidth = 1.1f * dp
                canvas.drawRoundRect(
                    RectF(l + outerInset, t + outerInset, rect.right - outerInset, rect.bottom - outerInset),
                    14f * dp,
                    14f * dp,
                    strokePaint
                )
                strokePaint.color = applyAlpha(primary, 0.72f)
                canvas.drawRoundRect(
                    RectF(l + innerInset, t + innerInset, rect.right - innerInset, rect.bottom - innerInset),
                    11f * dp,
                    11f * dp,
                    strokePaint
                )
                val bInset = 6f * dp
                val arm = 12f * dp
                strokePaint.color = secondary
                strokePaint.strokeWidth = 1.7f * dp
                val bl = l + bInset
                val bt = t + bInset
                val br = rect.right - bInset
                val bb = rect.bottom - bInset
                canvas.drawLine(bl, bt + arm, bl, bt, strokePaint)
                canvas.drawLine(bl, bt, bl + arm, bt, strokePaint)
                canvas.drawLine(br - arm, bt, br, bt, strokePaint)
                canvas.drawLine(br, bt, br, bt + arm, strokePaint)
                canvas.drawLine(bl, bb - arm, bl, bb, strokePaint)
                canvas.drawLine(bl, bb, bl + arm, bb, strokePaint)
                canvas.drawLine(br - arm, bb, br, bb, strokePaint)
                canvas.drawLine(br, bb, br, bb - arm, strokePaint)
            }
            CardPattern.SILK_CONTOURS -> {
                val count = if (compact) 4 else 6
                strokePaint.strokeWidth = 1.25f * dp
                val amp = (if (compact) 3.5f else 6.5f) * dp
                val vStep = h / (count + 1)
                val xStep = 5f * dp
                for (i in 1..count) {
                    val baseY = t + vStep * i
                    val phase = i * 0.85
                    val path = Path()
                    var x = 0f
                    var first = true
                    while (x <= w + xStep) {
                        val y = baseY + (sin((x / max(1f, w)).toDouble() * 2.0 * PI + phase) * amp).toFloat()
                        if (first) {
                            path.moveTo(l + x, y)
                            first = false
                        } else {
                            path.lineTo(l + x, y)
                        }
                        x += xStep
                    }
                    canvas.drawPath(path, strokePaint)
                }
            }
            CardPattern.LINEN_WEAVE -> {
                val step = 8f * dp
                strokePaint.strokeWidth = 0.85f * dp
                var x = l + step * 0.5f
                while (x < rect.right) {
                    canvas.drawLine(x, t, x, rect.bottom, strokePaint)
                    x += step
                }
                strokePaint.color = applyAlpha(primary, 0.85f)
                var y = t + step * 0.5f
                while (y < rect.bottom) {
                    canvas.drawLine(l, y, rect.right, y, strokePaint)
                    y += step
                }
            }
            CardPattern.CREST_SASH -> {
                strokePaint.strokeWidth = 1.5f * dp
                val step = 8f * dp
                val baseX = l + w * 0.72f
                for (i in 0 until 5) {
                    val sx = baseX + i * step
                    val span = rect.right - sx
                    canvas.drawLine(sx, t, rect.right, t + span, strokePaint)
                }
                if (!compact) {
                    val inset = 8f * dp
                    strokePaint.strokeWidth = 1.2f * dp
                    canvas.drawRoundRect(
                        RectF(l + inset, t + inset, rect.right - inset, rect.bottom - inset),
                        14f * dp,
                        14f * dp,
                        strokePaint
                    )
                }
            }
            CardPattern.VERTICAL_GROOVES -> {
                val step = 7f * dp
                strokePaint.strokeWidth = 1.15f * dp
                var x = l + step * 0.5f
                while (x < rect.right) {
                    canvas.drawLine(x, t, x, rect.bottom, strokePaint)
                    x += step
                }
            }
        }
    }

    private fun applyAlpha(argb: Int, alpha: Float): Int {
        val clamped = (alpha.coerceIn(0f, 1f) * 255f).toInt()
        return (clamped shl 24) or (argb and 0x00FFFFFF)
    }
}
