package com.watchjobs.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.watchjobs.i18n.LocalStrings
import com.watchjobs.platform.google.GoogleButtonSlot
import com.watchjobs.ui.components.ErrorBanner
import com.watchjobs.ui.components.Hairline
import com.watchjobs.ui.theme.ThemeMode
import com.watchjobs.ui.theme.WatchJobsColors
import com.watchjobs.viewmodel.GoogleSignInViewModel

// Bloco "ou" + "Continuar com Google" das telas de Login e Cadastro.
// onSuccess recebe newUser: true quando o backend criou a conta agora.
@Composable
fun GoogleSignInSection(viewModel: GoogleSignInViewModel, onSuccess: (newUser: Boolean) -> Unit) {
    val state by viewModel.state.collectAsState()
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AuthDivider()
        state.error?.let { ErrorBanner(it) }
        if (viewModel.hostsButton) {
            GoogleButtonSlot(Modifier.fillMaxWidth().testTag("googleButton")) { result -> viewModel.onResult(result, onSuccess) }
        } else {
            GoogleSignInButton(
                loading = state.loading,
                onClick = { viewModel.signIn(onSuccess) },
                modifier = Modifier.fillMaxWidth().testTag("googleButton")
            )
        }
    }
}

@Composable
fun AuthDivider(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().testTag("authDivider"), verticalAlignment = Alignment.CenterVertically) {
        Hairline(Modifier.weight(1f))
        Text("  ${LocalStrings.current.orDivider}  ", style = MaterialTheme.typography.labelSmall, color = WatchJobsColors.Muted)
        Hairline(Modifier.weight(1f))
    }
}

// Segue as diretrizes de marca do Google: fundo branco no tema claro, escuro no tema escuro, logo "G" colorido e texto fiel.
@Composable
fun GoogleSignInButton(loading: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val dark = WatchJobsColors.mode == ThemeMode.DARK
    val container = if (dark) Color(0xFF131314) else Color.White
    val content = if (dark) Color(0xFFE3E3E3) else Color(0xFF1F1F1F)
    val border = if (dark) Color(0xFF8E918F) else Color(0xFF747775)
    OutlinedButton(
        onClick = onClick,
        enabled = !loading,
        shape = RectangleShape,
        border = BorderStroke(1.dp, border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container.copy(alpha = 0.6f),
            disabledContentColor = content.copy(alpha = 0.6f)
        ),
        modifier = modifier.heightIn(min = 42.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(color = content, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
        } else {
            GoogleLogo(Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(LocalStrings.current.continueWithGoogle, style = MaterialTheme.typography.labelLarge)
    }
}

// "G" simplificado com as quatro cores da marca.
@Composable
private fun GoogleLogo(modifier: Modifier) {
    Canvas(modifier) {
        val stroke = size.minDimension * 0.22f
        val inset = stroke / 2
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)
        fun arc(color: Color, start: Float, sweep: Float) =
            drawArc(color, start, sweep, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(stroke))
        arc(Color(0xFFEA4335), 200f, 115f)
        arc(Color(0xFFFBBC05), 140f, 60f)
        arc(Color(0xFF34A853), 40f, 100f)
        arc(Color(0xFF4285F4), -20f, 60f)
        drawLine(
            Color(0xFF4285F4),
            start = Offset(size.width / 2, size.height / 2),
            end = Offset(size.width - inset / 2, size.height / 2),
            strokeWidth = stroke
        )
    }
}
