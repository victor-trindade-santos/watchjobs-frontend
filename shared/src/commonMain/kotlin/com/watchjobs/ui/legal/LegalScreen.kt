package com.watchjobs.ui.legal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.watchjobs.AppLinks
import com.watchjobs.i18n.LegalSection
import com.watchjobs.i18n.LocalStrings
import com.watchjobs.ui.components.GhostButton
import com.watchjobs.ui.components.Hairline
import com.watchjobs.ui.components.LanguageSwitch
import com.watchjobs.ui.components.WatchJobsLogo
import com.watchjobs.ui.theme.WatchJobsColors

enum class LegalKind { PRIVACY, TERMS }

// Política de Privacidade e Termos de Uso (texto-base, com aviso de revisão jurídica).
@Composable
fun LegalScreen(kind: LegalKind, onBack: () -> Unit) {
    val s = LocalStrings.current.legal
    val uriHandler = LocalUriHandler.current
    val title = if (kind == LegalKind.PRIVACY) s.privacyTitle else s.termsTitle
    val intro = if (kind == LegalKind.PRIVACY) s.privacyIntro else s.termsIntro
    val sections = if (kind == LegalKind.PRIVACY) s.privacySections else s.termsSections
    Column(Modifier.fillMaxSize().background(WatchJobsColors.Background)) {
        Row(
            Modifier.fillMaxWidth().background(WatchJobsColors.White).padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WatchJobsLogo(Modifier.clickable(role = Role.Button, onClick = onBack))
            Spacer(Modifier.weight(1f))
            LanguageSwitch()
            GhostButton(s.back, onBack, modifier = Modifier.testTag("legalBack"))
        }
        Hairline()
        Box(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).testTag(if (kind == LegalKind.PRIVACY) "privacyPage" else "termsPage"),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                Modifier.widthIn(max = 760.dp).fillMaxWidth().padding(horizontal = 24.dp, vertical = 40.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(title, style = MaterialTheme.typography.headlineLarge, color = WatchJobsColors.Ink, modifier = Modifier.semantics { heading() })
                Text(s.updated, style = MaterialTheme.typography.bodySmall, color = WatchJobsColors.Muted)
                Text(
                    s.reviewNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = WatchJobsColors.Muted,
                    modifier = Modifier
                        .border(1.dp, WatchJobsColors.Divider, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
                Text(intro, style = MaterialTheme.typography.bodyLarge, color = WatchJobsColors.Ink)
                sections.forEach { LegalBlock(it) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.contactLabel, style = MaterialTheme.typography.bodyLarge, color = WatchJobsColors.Ink)
                    Text(
                        AppLinks.CONTACT_EMAIL,
                        style = MaterialTheme.typography.bodyLarge,
                        color = WatchJobsColors.RedDark,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable(role = Role.Button) {
                            runCatching { uriHandler.openUri("mailto:${AppLinks.CONTACT_EMAIL}") }
                        }
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun LegalBlock(section: LegalSection) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
        Text(
            section.title,
            style = MaterialTheme.typography.titleLarge,
            color = WatchJobsColors.Ink,
            modifier = Modifier.semantics { heading() }
        )
        section.paragraphs.forEach { paragraph ->
            Text(paragraph, style = MaterialTheme.typography.bodyLarge, color = WatchJobsColors.InkSoft)
        }
    }
}
