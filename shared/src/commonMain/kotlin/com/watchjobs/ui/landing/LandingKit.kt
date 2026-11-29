package com.watchjobs.ui.landing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.watchjobs.ui.theme.WatchJobsColors

// Cores da landing (iguais às do protótipo aprovado). A faixa do radar (hero e chamada final) tem paleta própria.
@Immutable
data class LandingPalette(
    val dark: Boolean,
    val bg: Color,
    val alt: Color,
    val card: Color,
    val ink: Color,
    val text2: Color,
    val muted: Color,
    val border: Color,
    val divider: Color,
    val red: Color,
    val redDark: Color,
    val redSoft: Color,
    val success: Color,
    val band: BandPalette
)

@Immutable
data class BandPalette(
    val ink: Color,
    val text2: Color,
    val muted: Color,
    val dot: Color,
    val card: Color,
    val line2: Color,
    val ring: Color,
    val grid: Color,
    val sweep: Color,
    val check: Color,
    val edge: Color
)

val BrandRed = Color(0xFFE5392E)

// Vermelho dos botões/faixas com texto branco (contraste AA).
val ButtonRed = Color(0xFFC42C22)

private val LightLanding = LandingPalette(
    dark = false,
    bg = Color(0xFFFFFFFF),
    alt = Color(0xFFF0F0EE),
    card = Color(0xFFFFFFFF),
    ink = Color(0xFF1B1B1B),
    text2 = Color(0xFF474747),
    muted = Color(0xFF6E6E6E),
    border = Color(0xFFB8B8B8),
    divider = Color(0xFFE2E2E0),
    red = BrandRed,
    redDark = Color(0xFFC42C22),
    redSoft = Color(0xFFFCE9E7),
    success = Color(0xFF2E7D32),
    band = BandPalette(
        ink = Color(0xFF1B1B1B),
        text2 = Color(0xFF474747),
        muted = Color(0xFF5F636B),
        dot = Color(0xFF1B1B1B),
        card = Color(0xFFFFFFFF),
        line2 = Color(0x29101216),
        ring = BrandRed.copy(alpha = 0.55f),
        grid = Color(0x14101216),
        sweep = BrandRed.copy(alpha = 0.10f),
        check = BrandRed,
        edge = Color(0xFFE2E2E0)
    )
)

private val DarkLanding = LandingPalette(
    dark = true,
    bg = Color(0xFF121212),
    alt = Color(0xFF191919),
    card = Color(0xFF222222),
    ink = Color(0xFFECECEA),
    text2 = Color(0xFFC4C4C1),
    muted = Color(0xFFA6A6A3),
    border = Color(0xFF5C5C5A),
    divider = Color(0xFF363634),
    red = BrandRed,
    redDark = Color(0xFFFF9C94),
    redSoft = Color(0xFF3A1E1C),
    success = Color(0xFF81C784),
    band = BandPalette(
        ink = Color(0xFFF2F2F0),
        text2 = Color(0xFFB9BDC4),
        muted = Color(0xFF9A9EA6),
        dot = Color(0xFFF8F8F7),
        card = Color(0xFF171A20),
        line2 = Color(0x29FFFFFF),
        ring = BrandRed.copy(alpha = 0.75f),
        grid = Color(0x0FFFFFFF),
        sweep = BrandRed.copy(alpha = 0.16f),
        check = Color(0xFFFF6A5C),
        edge = Color(0xFF26292F)
    )
)

@Composable
fun landingPalette(): LandingPalette = if (WatchJobsColors.palette.dark) DarkLanding else LightLanding

enum class ButtonKind { PRIMARY, SECONDARY, GHOST }

// Botão da landing: cantos de 8 dp, 44 dp (ou 56 dp no tamanho grande), texto 15/17 sp em negrito.
@Composable
fun LandingButton(
    onClick: () -> Unit,
    kind: ButtonKind,
    p: LandingPalette,
    modifier: Modifier = Modifier,
    large: Boolean = false,
    ink: Color = p.ink,
    background: Color? = null,
    content: @Composable RowScope.(Color) -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    val textColor = if (kind == ButtonKind.PRIMARY) Color.White else ink
    var m = modifier.defaultMinSize(minHeight = if (large) 56.dp else 44.dp)
    m = when (kind) {
        ButtonKind.PRIMARY -> m.background(ButtonRed, shape)
        ButtonKind.SECONDARY -> m.border(2.dp, ink, shape)
        ButtonKind.GHOST -> if (background != null) m.background(background, shape) else m
    }
    Row(
        m.clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = if (large) 28.dp else 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        content(textColor)
    }
}

@Composable
fun ButtonText(text: String, color: Color, large: Boolean = false) {
    Text(text, color = color, fontSize = if (large) 17.sp else 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
}

enum class LineIconKind { CHECK, DOWNLOAD, MOON, SUN, CHEVRON_DOWN, PHONE, MONITOR, GLOBE, ARROW_RIGHT, ARROW_LEFT }

// Ícones de traço desenhados à mão (viewport 24 x 24), como os SVG do protótipo.
@Composable
fun LineIcon(kind: LineIconKind, color: Color, size: Dp, modifier: Modifier = Modifier, strokeWidth: Float = 2f) {
    Canvas(modifier.size(size)) {
        val k = this.size.minDimension / 24f
        val stroke = Stroke(width = strokeWidth * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun line(vararg points: Float) {
            val path = Path()
            path.moveTo(points[0] * k, points[1] * k)
            var i = 2
            while (i < points.size) {
                path.lineTo(points[i] * k, points[i + 1] * k)
                i += 2
            }
            drawPath(path, color, style = stroke)
        }
        when (kind) {
            LineIconKind.CHECK -> line(5f, 12.5f, 10f, 17.5f, 19f, 7f)
            LineIconKind.DOWNLOAD -> {
                line(12f, 3f, 12f, 15f)
                line(7f, 10f, 12f, 15f, 17f, 10f)
                line(4f, 20f, 20f, 20f)
            }
            LineIconKind.MOON -> drawMoon(color, k, stroke)
            LineIconKind.SUN -> {
                drawCircle(color, radius = 4f * k, center = Offset(12f * k, 12f * k), style = stroke)
                line(12f, 2f, 12f, 4f); line(12f, 20f, 12f, 22f); line(2f, 12f, 4f, 12f); line(20f, 12f, 22f, 12f)
                line(4.9f, 4.9f, 6.3f, 6.3f); line(17.7f, 17.7f, 19.1f, 19.1f)
                line(4.9f, 19.1f, 6.3f, 17.7f); line(17.7f, 6.3f, 19.1f, 4.9f)
            }
            LineIconKind.CHEVRON_DOWN -> line(6f, 9f, 12f, 15f, 18f, 9f)
            LineIconKind.ARROW_RIGHT -> {
                line(5f, 12f, 19f, 12f)
                line(13f, 6f, 19f, 12f, 13f, 18f)
            }
            LineIconKind.ARROW_LEFT -> {
                line(19f, 12f, 5f, 12f)
                line(11f, 6f, 5f, 12f, 11f, 18f)
            }
            LineIconKind.PHONE -> {
                drawRoundRect(
                    color,
                    topLeft = Offset(6f * k, 2f * k),
                    size = Size(12f * k, 20f * k),
                    cornerRadius = CornerRadius(2.5f * k),
                    style = stroke
                )
                line(11f, 18f, 13f, 18f)
            }
            LineIconKind.MONITOR -> {
                drawRoundRect(
                    color,
                    topLeft = Offset(2f * k, 3f * k),
                    size = Size(20f * k, 14f * k),
                    cornerRadius = CornerRadius(2f * k),
                    style = stroke
                )
                line(8f, 21f, 16f, 21f)
                line(12f, 17f, 12f, 21f)
            }
            LineIconKind.GLOBE -> {
                drawCircle(color, radius = 10f * k, center = Offset(12f * k, 12f * k), style = stroke)
                line(2f, 12f, 22f, 12f)
                drawOval(
                    color,
                    topLeft = Offset(8f * k, 2f * k),
                    size = Size(8f * k, 20f * k),
                    style = stroke
                )
            }
        }
    }
}

// Lua do botão de tema (SVG "M21 13A9 9 0 1 1 11 3a7 7 0 0 0 10 10z"): arco grande e a "mordida" para dentro.
private fun DrawScope.drawMoon(color: Color, k: Float, stroke: Stroke) {
    val path = Path().apply {
        moveTo(21f * k, 13f * k)
        arcTo(Rect(Offset(12.06f * k, 11.94f * k), 9f * k), 6.8f, 256.4f, false)
        arcTo(Rect(Offset(16f * k, 8f * k), 7.07f * k), 225f, -180f, false)
        close()
    }
    drawPath(path, color, style = stroke)
}

// Item com o check vermelho (listas da hero e das funcionalidades).
@Composable
fun CheckItem(text: String, checkColor: Color, textColor: Color, fontSize: Int = 16, iconSize: Dp = 20.dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        LineIcon(LineIconKind.CHECK, checkColor, iconSize, Modifier.padding(top = 2.dp), strokeWidth = 3f)
        Text(text, color = textColor, fontSize = fontSize.sp, fontWeight = FontWeight.SemiBold, lineHeight = (fontSize * 1.45f).sp)
    }
}

@Composable
fun Kicker(text: String, color: Color) {
    Text(text.uppercase(), color = color, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp)
}

// Moldura do conteúdo: no máximo 1240 dp (margens incluídas), com as margens laterais do protótipo.
@Composable
fun Wrap(width: Dp, modifier: Modifier = Modifier, maxWidth: Dp = 1240.dp, content: @Composable () -> Unit) {
    val side = when {
        width <= 640.dp -> 20.dp
        width <= 1100.dp -> 28.dp
        else -> 40.dp
    }
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = maxWidth).fillMaxWidth().padding(horizontal = side)) { content() }
    }
}
