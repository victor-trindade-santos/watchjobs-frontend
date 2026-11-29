package com.watchjobs.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.watchjobs.i18n.AppLanguage
import com.watchjobs.i18n.I18n
import com.watchjobs.i18n.LocalLanguageSelector
import com.watchjobs.i18n.LocalStrings
import com.watchjobs.ui.theme.WatchJobsColors

// Seletor PT | EN (segmentado). As cores podem ser trocadas para fundos escuros, como o painel da marca.
@Composable
fun LanguageSwitch(
    modifier: Modifier = Modifier,
    trackColor: Color = WatchJobsColors.Background,
    activeColor: Color = WatchJobsColors.White,
    activeText: Color = WatchJobsColors.Ink,
    inactiveText: Color = WatchJobsColors.Muted
) {
    val select = LocalLanguageSelector.current
    val current = I18n.language
    val label = LocalStrings.current.languageLabel
    Row(
        modifier
            .background(trackColor, RoundedCornerShape(8.dp))
            .padding(3.dp)
            .semantics { contentDescription = label }
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppLanguage.entries.forEach { language ->
            val active = language == current
            Box(
                Modifier
                    .then(if (active) Modifier.shadow(2.dp, RoundedCornerShape(6.dp)) else Modifier)
                    .background(if (active) activeColor else Color.Transparent, RoundedCornerShape(6.dp))
                    .selectable(selected = active, role = Role.RadioButton) { select(language) }
                    .defaultMinSize(minWidth = 38.dp, minHeight = 32.dp)
                    .padding(horizontal = 10.dp)
                    .testTag("language${language.label}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    language.label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (active) activeText else inactiveText
                )
            }
        }
    }
}
