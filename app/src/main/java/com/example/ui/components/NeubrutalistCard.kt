package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.VaultTheme

@Composable
fun NeubrutalistBox(
    modifier: Modifier = Modifier,
    backgroundColor: Color = VaultTheme.colors.surface,
    borderColor: Color = VaultTheme.colors.border,
    borderWidth: Dp = 1.5.dp,
    shadowOffset: Dp = 4.dp,
    shadowColor: Color = VaultTheme.colors.shadow,
    shape: Shape = RoundedCornerShape(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val rippleColor = VaultTheme.colors.textPrimary.copy(alpha = 0.15f)

    Box(modifier = modifier) {
        // Shadow Box behind
        if (shadowOffset > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffset, y = shadowOffset)
                    .background(shadowColor, shape)
            )
        }

        // Main Foreground Box
        val clickModifier = if (onClick != null) {
            Modifier.clickable(
                interactionSource = interactionSource,
                indication = ripple(color = rippleColor),
                onClick = onClick
            )
        } else Modifier

        Box(
            modifier = Modifier
                .clip(shape)
                .background(backgroundColor, shape)
                .border(borderWidth, borderColor, shape)
                .then(clickModifier)
        ) {
            content()
        }
    }
}
