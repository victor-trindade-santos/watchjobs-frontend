package com.watchjobs.ui.splash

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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.watchjobs.APP_VERSION
import com.watchjobs.i18n.LocalStrings
import com.watchjobs.platform.PlatformKind
import com.watchjobs.platform.prefersReducedMotion
import com.watchjobs.ui.components.LogoMark
import com.watchjobs.ui.theme.WatchJobsColors
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

// Abertura do app: no desktop, a tela cheia com sonar, dica e barra de progresso;
// no Android e na web, a versão enxuta (marca + spinner) que acompanha o tema.
@Composable
fun SplashScreen(platform: PlatformKind, progress: Float, status: String) {
    val reducedMotion = remember { prefersReducedMotion() }
    if (platform == PlatformKind.DESKTOP) {
        DesktopSplash(progress, status, reducedMotion)
    } else {
        MobileSplash(status, reducedMotion)
    }
}

private val SplashBackground = Color(0xFF101216)
private val SplashRed = Color(0xFFE5392E)
private val SplashRedLight = Color(0xFFFF6A5C)
private val SplashTrack = Color(0xFF2A2D33)
private val TipBackground = Color(0xFF1A1D24)
private val TipBorder = Color(0xFF2A2E37)
private val TipText = Color(0xFFC9CCD2)
private val VersionText = Color(0xFF7D8089)

// Posição do ponto branco dentro da marca (viewport 210 x 310 do vetor).
private const val DOT_X = 18f / 210f
private const val DOT_Y = 79f / 310f
private const val MARK_RATIO = 210f / 310f

@Composable
private fun DesktopSplash(progress: Float, status: String, reducedMotion: Boolean) {
    val strings = LocalStrings.current
    val percent = (progress.coerceIn(0f, 1f) * 100).roundToInt()
    BoxWithConstraints(Modifier.fillMaxSize().background(SplashBackground).testTag("splash")) {
        val markHeight: Dp = (maxHeight * 0.17f).coerceIn(96.dp, 170.dp)
        Column(
            Modifier.align(Alignment.Center).offset(y = (-24).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SonarMark(markHeight, reducedMotion)
            Spacer(Modifier.height(markHeight * 0.9f))
            Text(status, color = Color.White, fontSize = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.testTag("splashStatus"))
        }
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth()) {
            TipCard(strings.splashTipLabel, strings.splashTips, Modifier.padding(start = 40.dp, end = 40.dp, bottom = 20.dp))
            Box(Modifier.fillMaxWidth().padding(horizontal = 40.dp).padding(bottom = 14.dp)) {
                Text("v$APP_VERSION", color = VersionText, fontSize = 13.sp, modifier = Modifier.align(Alignment.Center))
                Text(
                    "$percent%",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterEnd).testTag("splashPercent")
                )
            }
            ProgressBar(progress, strings.splashLoading)
        }
    }
}

// Marca centralizada com o sonar de 3 anéis saindo só do ponto branco (loop de 1,6 s).
@Composable
private fun SonarMark(markHeight: Dp, reducedMotion: Boolean) {
    val phase = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition()
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart)
        )
        value
    }
    val markWidth = markHeight * MARK_RATIO
    Box(
        Modifier.size(markWidth, markHeight).drawBehind {
            val center = Offset(size.width * DOT_X, size.height * DOT_Y)
            val start = size.height * 0.06f
            val end = size.height * 0.85f
            for (i in 0 until 3) {
                val p = if (reducedMotion) 0.3f + i * 0.25f else (phase + i / 3f) % 1f
                val alpha = if (reducedMotion) 0.45f - i * 0.12f else (1f - p) * 0.85f
                drawCircle(
                    color = SplashRed.copy(alpha = alpha),
                    radius = start + (end - start) * p,
                    center = center,
                    style = Stroke(width = (3f - 2f * p).dp.toPx())
                )
            }
        }
    ) {
        LogoMark(markHeight, dotColor = Color.White)
    }
}

// Dica que troca a cada 3 s, no canto inferior esquerdo.
@Composable
private fun TipCard(label: String, tips: List<String>, modifier: Modifier) {
    var index by remember { mutableIntStateOf(0) }
    LaunchedEffect(tips) {
        while (true) {
            delay(3_000)
            index = (index + 1) % tips.size
        }
    }
    Column(
        modifier
            .widthIn(max = 440.dp)
            .background(TipBackground, RoundedCornerShape(16.dp))
            .border(1.dp, TipBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, color = SplashRed, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.6.sp)
        Text(tips[index % tips.size], color = TipText, fontSize = 15.sp, lineHeight = 22.sp)
    }
}

// Barra de 8 dp, largura inteira, rente à borda inferior, em degradê vermelho.
@Composable
private fun ProgressBar(progress: Float, label: String) {
    val value = progress.coerceIn(0f, 1f)
    Box(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(SplashTrack)
            .semantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f)
            }
            .drawBehind {
                drawRect(
                    brush = Brush.horizontalGradient(listOf(SplashRed, SplashRedLight), endX = size.width * value),
                    size = size.copy(width = size.width * value)
                )
            }
    )
}

@Composable
private fun MobileSplash(status: String, reducedMotion: Boolean) {
    val dark = WatchJobsColors.palette.dark
    val background = if (dark) Color(0xFF1E1F22) else Color.White
    val dot = if (dark) Color(0xFFF8F8F7) else Color(0xFF1B1B1B)
    val track = if (dark) Color(0xFF3A3B40) else Color(0xFFE6E6E6)
    Box(
        Modifier.fillMaxSize().background(background).testTag("splash").semantics { contentDescription = status },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Centraliza a peça e o ponto juntos, como no ícone.
            Row { LogoMark(96.dp, dotColor = dot) }
            Spacer(Modifier.height(32.dp))
            if (reducedMotion) {
                CircularProgressIndicator(
                    progress = { 0.75f },
                    modifier = Modifier.size(28.dp),
                    color = SplashRed,
                    trackColor = track,
                    strokeWidth = 3.dp
                )
            } else {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = SplashRed,
                    trackColor = track,
                    strokeWidth = 3.dp
                )
            }
        }
    }
}
