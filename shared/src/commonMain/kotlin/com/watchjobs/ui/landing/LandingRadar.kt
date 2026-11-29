package com.watchjobs.ui.landing

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.watchjobs.i18n.LandingBlip
import com.watchjobs.ui.components.LogoMark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sqrt

// Posição do ponto da logo no vetor da marca (viewport 210 x 310): é dali que sai o sonar.
private const val DOT_X = 18f / 210f
private const val DOT_Y = 79f / 310f
private const val MARK_RATIO = 210f / 310f

private val SonarEasing = CubicBezierEasing(0.2f, 0.6f, 0.35f, 1f)

// Configuração da faixa: o hero tem grade maior, eixos e anéis até 650 dp; a chamada final é mais contida.
data class RadarSpec(
    val beaconHeight: Dp,
    val topPadding: Dp,
    val bottomPadding: Dp,
    val ringRadius: Dp,
    val gridRadii: List<Dp>,
    val axes: Boolean,
    val sweepMillis: Int,
    val sweepAlpha: Float,
    val edgeOnTop: Boolean
)

// Faixa com radar (hero e chamada final): fundo claro com radar suave no tema claro, #101216 no escuro.
// O sonar, a grade e a varredura saem do ponto da logo; sem animação quando o sistema pede movimento reduzido.
@Composable
fun RadarBand(
    p: LandingPalette,
    spec: RadarSpec,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val band = p.band
    val ringTime: State<Float>?
    val sweepAngle: State<Float>?
    if (reducedMotion) {
        ringTime = null
        sweepAngle = null
    } else {
        val transition = rememberInfiniteTransition()
        ringTime = transition.animateFloat(0f, 1f, infiniteRepeatable(tween(6000, easing = LinearEasing)))
        sweepAngle = transition.animateFloat(0f, 360f, infiniteRepeatable(tween(spec.sweepMillis, easing = LinearEasing)))
    }
    val beaconWidth = spec.beaconHeight * MARK_RATIO
    Box(
        modifier
            .fillMaxWidth()
            .clipToBounds()
            .drawBehind {
                drawBandBackground(p.dark)
                val origin = Offset(
                    size.width / 2f - beaconWidth.toPx() / 2f + DOT_X * beaconWidth.toPx(),
                    spec.topPadding.toPx() + DOT_Y * spec.beaconHeight.toPx()
                )
                drawRadar(origin, band, spec, ringTime?.value, sweepAngle?.value)
                val edgeY = if (spec.edgeOnTop) 0f else size.height - 1.dp.toPx()
                drawRect(band.edge, topLeft = Offset(0f, edgeY), size = size.copy(height = 1.dp.toPx()))
            }
    ) {
        overlay()
        Column(
            Modifier.fillMaxWidth().padding(top = spec.topPadding, bottom = spec.bottomPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(beaconWidth, spec.beaconHeight).drawBehind {
                    // Brilho suave atrás da marca (o drop-shadow do protótipo).
                    drawCircle(
                        Brush.radialGradient(
                            listOf(BrandRed.copy(alpha = if (p.dark) 0.28f else 0.16f), Color.Transparent),
                            center = center,
                            radius = size.height * 0.75f
                        ),
                        radius = size.height * 0.75f
                    )
                }
            ) {
                LogoMark(spec.beaconHeight, dotColor = band.dot)
            }
            content()
        }
    }
}

private fun DrawScope.drawBandBackground(dark: Boolean) {
    if (dark) {
        drawRect(Color(0xFF101216))
        drawGlow(centerY = 0.22f, rx = 0.60f, stops = arrayOf(0f to BrandRed.copy(alpha = 0.28f), 0.70f to Color.Transparent))
    } else {
        drawRect(Brush.verticalGradient(listOf(Color(0xFFF8F8F7), Color(0xFFF0F0EE))))
        val soft = Color(0xFFFCE9E7)
        drawGlow(centerY = 0.16f, rx = 0.55f, stops = arrayOf(0f to soft, 0.40f to soft.copy(alpha = 0.55f), 0.72f to Color.Transparent))
    }
}

// Elipse radial (largura rx da faixa, altura 50%) centrada no topo, como o radial-gradient do protótipo.
private fun DrawScope.drawGlow(centerY: Float, rx: Float, stops: Array<Pair<Float, Color>>) {
    val center = Offset(size.width / 2f, size.height * centerY)
    val radiusX = size.width * rx
    val radiusY = size.height * 0.5f
    if (radiusX <= 0f || radiusY <= 0f) return
    scale(scaleX = 1f, scaleY = radiusY / radiusX, pivot = center) {
        drawCircle(Brush.radialGradient(*stops, center = center, radius = radiusX), radius = radiusX, center = center)
    }
}

private fun DrawScope.drawRadar(origin: Offset, band: BandPalette, spec: RadarSpec, ringTime: Float?, sweepAngle: Float?) {
    // Grade: círculos concêntricos e eixos.
    spec.gridRadii.forEach { radius ->
        drawCircle(band.grid, radius = radius.toPx(), center = origin, style = Stroke(1.dp.toPx()))
    }
    if (spec.axes) {
        drawRect(band.grid, topLeft = Offset(origin.x - 800.dp.toPx(), origin.y), size = androidx.compose.ui.geometry.Size(1600.dp.toPx(), 1.dp.toPx()))
        drawRect(band.grid, topLeft = Offset(origin.x, origin.y - 700.dp.toPx()), size = androidx.compose.ui.geometry.Size(1.dp.toPx(), 1400.dp.toPx()))
    }
    // Varredura: fatia de 40° girando, que some nas bordas.
    val sweepRadius = 500.dp.toPx()
    val maskRadius = sweepRadius * sqrt(2f)
    val alpha = if (sweepAngle == null) 0.5f else spec.sweepAlpha
    drawIntoCanvas { canvas ->
        canvas.saveLayer(Rect(origin, sweepRadius), Paint())
        rotate(sweepAngle ?: 300f, pivot = origin) {
            drawCircle(
                Brush.sweepGradient(
                    0f to Color.Transparent,
                    40f / 360f to band.sweep.copy(alpha = band.sweep.alpha * alpha),
                    41f / 360f to Color.Transparent,
                    1f to Color.Transparent,
                    center = origin
                ),
                radius = sweepRadius,
                center = origin
            )
        }
        drawCircle(
            Brush.radialGradient(0f to Color.Black, 0.55f to Color.Black, 0.70f to Color.Transparent, center = origin, radius = maskRadius),
            radius = sweepRadius,
            center = origin,
            blendMode = BlendMode.DstIn
        )
        canvas.restore()
    }
    // Sonar: 4 anéis de 6 s, defasados 1,5 s. Movimento reduzido: 2 anéis parados.
    val maxRadius = spec.ringRadius.toPx()
    if (ringTime == null) {
        drawCircle(band.ring.copy(alpha = band.ring.alpha * 0.35f), radius = maxRadius * 0.3f, center = origin, style = Stroke(2.dp.toPx()))
        drawCircle(band.ring.copy(alpha = band.ring.alpha * 0.2f), radius = maxRadius * 0.55f, center = origin, style = Stroke(2.dp.toPx()))
        return
    }
    for (i in 0 until 4) {
        val t = ((ringTime - i * 0.25f) % 1f + 1f) % 1f
        val eased = SonarEasing.transform(t)
        val scale = 0.02f + 0.98f * eased
        val opacity = if (t < 0.7f) 1f - 0.75f * SonarEasing.transform(t / 0.7f) else 0.25f * (1f - SonarEasing.transform((t - 0.7f) / 0.3f))
        val stroke = ((6f - 5f * eased) * scale).coerceAtLeast(0.5f).dp.toPx()
        drawCircle(
            band.ring.copy(alpha = band.ring.alpha * opacity.coerceIn(0f, 1f)),
            radius = maxRadius * scale,
            center = origin,
            style = Stroke(stroke)
        )
    }
}

// Cartão flutuante do hero: ponto com "ping", título, subtítulo e, no primeiro, a nota de match.
@Composable
fun BlipCard(blip: LandingBlip, band: BandPalette, delayMillis: Int, reducedMotion: Boolean, modifier: Modifier = Modifier) {
    val drift: State<Float>?
    val ping: State<Float>?
    if (reducedMotion) {
        drift = null
        ping = null
    } else {
        val transition = rememberInfiniteTransition()
        drift = transition.animateFloat(0f, 1f, infiniteRepeatable(tween(7000, easing = LinearEasing)))
        ping = transition.animateFloat(0f, 1f, infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Restart))
    }
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .graphicsLayer {
                val t = drift?.value?.let { (it + delayMillis / 7000f) % 1f } ?: 0f
                translationY = -8.dp.toPx() * (1f - cos(2f * PI.toFloat() * t)) / 2f
            }
            .shadow(14.dp, shape, ambientColor = Color.Black.copy(alpha = 0.2f), spotColor = Color.Black.copy(alpha = 0.25f))
            .background(band.card.copy(alpha = 0.94f), shape)
            .border(1.dp, band.line2, shape)
            .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier.padding(horizontal = 4.dp).size(10.dp).background(BrandRed, CircleShape).drawBehind {
                val t = ping?.value ?: return@drawBehind
                val scale = 0.6f + 1.2f * t
                drawCircle(
                    band.ring.copy(alpha = band.ring.alpha * (1f - t)),
                    radius = 11.dp.toPx() * scale,
                    style = Stroke(2.dp.toPx() * scale)
                )
            }
        )
        Column {
            Text(blip.title, color = band.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(blip.subtitle, color = band.muted, fontSize = 12.5.sp, maxLines = 1)
        }
        blip.score?.let {
            Text(
                it,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(start = 6.dp).background(ButtonRed, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}
