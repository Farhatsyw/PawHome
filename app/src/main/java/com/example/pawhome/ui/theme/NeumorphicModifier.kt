package com.example.pawhome.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class NeuStyle { FLAT, CONVEX, CONCAVE, PRESSED }

fun Modifier.neumorphic(
    shape: Shape = RoundedCornerShape(20.dp),
    style: NeuStyle = NeuStyle.CONVEX,
    lightShadowColor: Color = ShadowLight,
    darkShadowColor: Color = ShadowDark,
    elevation: Dp = 6.dp,
): Modifier = this.then(
    when (style) {
        NeuStyle.CONVEX -> Modifier
            .drawBehind {
                drawIntoCanvas { canvas ->
                    val paintLight = Paint().apply {
                        color = lightShadowColor.copy(alpha = 0.9f)
                        asFrameworkPaint().apply {
                            setShadowLayer(
                                elevation.toPx(),
                                -elevation.toPx() / 2,
                                -elevation.toPx() / 2,
                                lightShadowColor.copy(alpha = 0.9f).toArgb()
                            )
                        }
                    }
                    val paintDark = Paint().apply {
                        color = darkShadowColor.copy(alpha = 0.7f)
                        asFrameworkPaint().apply {
                            setShadowLayer(
                                elevation.toPx(),
                                elevation.toPx() / 2,
                                elevation.toPx() / 2,
                                darkShadowColor.copy(alpha = 0.7f).toArgb()
                            )
                        }
                    }
                    val outline = shape.createOutline(size, layoutDirection, this)
                    canvas.drawOutline(outline, paintLight)
                    canvas.drawOutline(outline, paintDark)
                }
            }
            .background(brush = Brush.linearGradient(listOf(lightShadowColor.copy(alpha = .6f), PeachSurface)), shape = shape)
        NeuStyle.PRESSED -> Modifier
            .background(PeachSurface, shape)
            .border(1.dp, darkShadowColor.copy(alpha = .4f), shape)
        NeuStyle.CONCAVE -> Modifier
            .background(brush = Brush.linearGradient(listOf(darkShadowColor.copy(alpha = .3f), CreamBase)), shape = shape)
        NeuStyle.FLAT -> Modifier.background(PeachSurface, shape)
    }
)

@Composable
fun NeuBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    style: NeuStyle = NeuStyle.CONVEX,
    lightShadowColor: Color = ShadowLight,
    darkShadowColor: Color = ShadowDark,
    elevation: Dp = 6.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.neumorphic(
            shape = shape,
            style = style,
            lightShadowColor = lightShadowColor,
            darkShadowColor = darkShadowColor,
            elevation = elevation
        )
    ) {
        content()
    }
}
