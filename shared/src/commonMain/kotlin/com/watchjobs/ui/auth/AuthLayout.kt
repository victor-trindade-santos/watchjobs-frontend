package com.watchjobs.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.watchjobs.i18n.LocalStrings
import com.watchjobs.ui.components.Hairline
import com.watchjobs.ui.components.LanguageSwitch
import com.watchjobs.ui.components.SectionLabel
import com.watchjobs.ui.components.WatchJobsLogo
import com.watchjobs.ui.theme.WatchJobsColors

// Layout das telas de entrada: painel da marca à esquerda (telas largas) e o formulário à direita.
// O seletor PT/EN fica sempre visível; com onHome (web), a logo volta para a landing.
@Composable
fun AuthLayout(onHome: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val s = LocalStrings.current
    BoxWithConstraints(Modifier.fillMaxSize().background(WatchJobsColors.Background)) {
        if (maxWidth >= 900.dp) {
            Row(Modifier.fillMaxSize()) {
                BrandPanel(onHome, Modifier.weight(1.1f).fillMaxHeight())
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    Box(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(Modifier.widthIn(max = 440.dp).fillMaxWidth().padding(40.dp), content = content)
                    }
                    LanguageSwitch(Modifier.align(Alignment.TopEnd).padding(20.dp))
                }
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                Column(
                    Modifier.fillMaxWidth().background(WatchJobsColors.BrandDark).padding(horizontal = 24.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        WatchJobsLogo(onDark = true, modifier = Modifier.homeLink(onHome, s.backToHome))
                        Spacer(Modifier.weight(1f))
                        LanguageSwitch(
                            trackColor = DarkTrack,
                            activeColor = DarkActive,
                            activeText = WatchJobsColors.OnAccent,
                            inactiveText = WatchJobsColors.BrandMuted
                        )
                    }
                    Text(s.brandTitleShort, style = MaterialTheme.typography.titleLarge, color = WatchJobsColors.OnAccent)
                }
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    Column(Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(24.dp), content = content)
                }
            }
        }
    }
}

private val DarkTrack = Color(0xFF2A2A2A)
private val DarkActive = Color(0xFF454545)

private fun Modifier.homeLink(onHome: (() -> Unit)?, label: String): Modifier =
    if (onHome == null) this
    else this.clickable(onClickLabel = label, role = Role.Button, onClick = onHome).testTag("authHome")

@Composable
private fun BrandPanel(onHome: (() -> Unit)?, modifier: Modifier) {
    val s = LocalStrings.current
    Column(modifier.background(WatchJobsColors.BrandDark).padding(horizontal = 56.dp, vertical = 44.dp)) {
        WatchJobsLogo(
            onDark = true,
            markHeight = 28.dp,
            fontSize = MaterialTheme.typography.titleLarge.fontSize * 1.15f,
            modifier = Modifier.homeLink(onHome, s.backToHome)
        )
        Spacer(Modifier.weight(1f))
        SectionLabel(s.brandKicker, color = WatchJobsColors.Red)
        Spacer(Modifier.height(14.dp))
        Text(s.brandTitle, style = MaterialTheme.typography.displaySmall, color = WatchJobsColors.OnAccent)
        Spacer(Modifier.height(16.dp))
        Text(
            s.brandText,
            style = MaterialTheme.typography.bodyLarge,
            color = WatchJobsColors.BrandMuted,
            modifier = Modifier.widthIn(max = 420.dp)
        )
        Spacer(Modifier.height(36.dp))
        // Mini-quadro de candidaturas, com o mesmo desenho do My Applications.
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            PreviewColumn(s.previewInProgress) {
                PreviewCard("Northlight Systems", "Senior Product Designer", s.previewHrInterview, s.previewWhen1)
            }
            PreviewColumn(s.previewOffers) {
                PreviewCard("Ferrolane", "Staff Product Designer", s.previewOffer, s.previewWhen2)
            }
        }
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(40.dp))
        Text("© 2026 WatchJobs", style = MaterialTheme.typography.bodySmall, color = WatchJobsColors.BrandFaint)
    }
}

@Composable
private fun PreviewColumn(title: String, content: @Composable () -> Unit) {
    Column(Modifier.width(230.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title.uppercase(), style = MaterialTheme.typography.labelMedium, color = WatchJobsColors.OnAccent)
        Box(Modifier.fillMaxWidth().height(2.dp).background(WatchJobsColors.Red))
        content()
    }
}

// Miniatura de um cartão do quadro de candidaturas (mesmo desenho do My Applications).
@Composable
private fun PreviewCard(company: String, role: String, stage: String, highlight: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(WatchJobsColors.Surface)
            .border(1.dp, WatchJobsColors.Border)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(company, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = WatchJobsColors.Muted)
        Text(role, style = MaterialTheme.typography.titleMedium, color = WatchJobsColors.Ink)
        Hairline()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stage, style = MaterialTheme.typography.bodySmall, color = WatchJobsColors.Muted, modifier = Modifier.weight(1f))
            Text(highlight, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = WatchJobsColors.Red)
        }
    }
}
