package com.watchjobs.ui.landing

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.watchjobs.AppLinks
import com.watchjobs.i18n.LandingDownload
import com.watchjobs.i18n.LandingStrings
import com.watchjobs.i18n.LocalStrings
import com.watchjobs.platform.prefersReducedMotion
import com.watchjobs.ui.components.LanguageSwitch
import com.watchjobs.ui.components.LogoMark
import com.watchjobs.ui.legal.LegalKind
import kotlinx.coroutines.launch

private enum class Section { FEATURES, FAQ, DOWNLOAD }

// Página inicial pública do site (só na web): cabeçalho fixo, hero com radar, funcionalidades,
// perguntas frequentes, downloads, chamada final e rodapé. Reproduz o protótipo 4 aprovado.
@Composable
fun LandingScreen(
    onLogin: () -> Unit,
    onSignup: () -> Unit,
    onOpenLegal: (LegalKind) -> Unit,
    onToggleTheme: () -> Unit
) {
    val p = landingPalette()
    val strings = LocalStrings.current
    val s = strings.landing
    val reducedMotion = remember { prefersReducedMotion() }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val offsets = remember { mutableStateMapOf<Section, Int>() }
    val uri = LocalUriHandler.current
    val open: (String) -> Unit = { url -> runCatching { uri.openUri(url) } }
    val scrollTo: (Section?) -> Unit = { section ->
        scope.launch { scroll.animateScrollTo(section?.let { offsets[it] } ?: 0) }
    }
    fun Modifier.anchor(section: Section) = onGloballyPositioned { offsets[section] = it.positionInParent().y.toInt() }

    BoxWithConstraints(Modifier.fillMaxSize().background(p.bg).testTag("landing")) {
        val w = maxWidth
        Column(Modifier.fillMaxSize()) {
            Header(p, s, w, onLogin, onSignup, onToggleTheme, scrollTo, themeLabel = if (p.dark) strings.themeToLight else strings.themeToDark)
            Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(scroll)) {
                Hero(p, s, w, reducedMotion, onLogin, onSignup)
                Features(p, s, w, Modifier.anchor(Section.FEATURES))
                Faq(p, s, w, open, Modifier.anchor(Section.FAQ))
                Downloads(p, s, w, open, onLogin, Modifier.anchor(Section.DOWNLOAD))
                FinalCta(p, s, w, reducedMotion, onLogin, onSignup)
                Footer(s, w, open, onOpenLegal, onTop = { scrollTo(null) })
            }
        }
    }
}

@Composable
private fun Header(
    p: LandingPalette,
    s: LandingStrings,
    w: Dp,
    onLogin: () -> Unit,
    onSignup: () -> Unit,
    onToggleTheme: () -> Unit,
    scrollTo: (Section?) -> Unit,
    themeLabel: String
) {
    val phone = w <= 640.dp
    Column(Modifier.fillMaxWidth().background(p.bg.copy(alpha = 0.96f))) {
        Wrap(w) {
            Column(Modifier.fillMaxWidth().padding(vertical = if (phone) 12.dp else 0.dp)) {
                Row(
                    Modifier.fillMaxWidth().height(if (phone) 44.dp else 76.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LandingLogo(p.ink, s.logoHome, Modifier.clickable(role = Role.Button) { scrollTo(null) })
                    if (w > 860.dp) {
                        Spacer(Modifier.width(40.dp))
                        NavLink(s.navFeatures, p) { scrollTo(Section.FEATURES) }
                        Spacer(Modifier.width(28.dp))
                        NavLink(s.navFaq, p) { scrollTo(Section.FAQ) }
                    }
                    Spacer(Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        LanguageSwitch(trackColor = p.alt, activeColor = p.card, activeText = p.ink, inactiveText = p.muted)
                        Box(
                            Modifier
                                .size(40.dp)
                                .background(p.alt, RoundedCornerShape(8.dp))
                                .clickable(role = Role.Button, onClick = onToggleTheme)
                                .semantics { contentDescription = themeLabel }
                                .testTag("landingTheme"),
                            contentAlignment = Alignment.Center
                        ) {
                            LineIcon(if (p.dark) LineIconKind.SUN else LineIconKind.MOON, p.ink, 19.dp)
                        }
                        if (phone) {
                            Box(
                                Modifier
                                    .size(40.dp)
                                    .background(p.alt, RoundedCornerShape(8.dp))
                                    .clickable(role = Role.Button) { scrollTo(Section.DOWNLOAD) }
                                    .semantics { contentDescription = s.dlNav },
                                contentAlignment = Alignment.Center
                            ) {
                                LineIcon(LineIconKind.DOWNLOAD, p.ink, 18.dp, strokeWidth = 2.2f)
                            }
                        } else {
                            LandingButton({ scrollTo(Section.DOWNLOAD) }, ButtonKind.GHOST, p, Modifier.testTag("landingDownloadNav")) { color ->
                                LineIcon(LineIconKind.DOWNLOAD, color, 18.dp, strokeWidth = 2.2f)
                                if (w > 1100.dp) ButtonText(s.dlNav, color)
                            }
                            LandingButton(onLogin, ButtonKind.GHOST, p, Modifier.testTag("landingLogin")) { ButtonText(s.login, it) }
                            LandingButton(onSignup, ButtonKind.PRIMARY, p, Modifier.testTag("landingSignup")) { ButtonText(s.signup, it) }
                        }
                    }
                }
                if (phone) {
                    Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LandingButton(onLogin, ButtonKind.GHOST, p, Modifier.weight(1f).border(1.dp, p.divider, RoundedCornerShape(8.dp)).testTag("landingLogin")) {
                            ButtonText(s.login, it)
                        }
                        LandingButton(onSignup, ButtonKind.PRIMARY, p, Modifier.weight(1f).testTag("landingSignup")) { ButtonText(s.signup, it) }
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.divider))
    }
}

@Composable
private fun LandingLogo(ink: Color, label: String, modifier: Modifier = Modifier) {
    Row(
        modifier.semantics(mergeDescendants = true) { contentDescription = label },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LogoMark(30.dp, dotColor = ink)
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = ink)) { append("Watch") }
                withStyle(SpanStyle(color = BrandRed)) { append("Jobs") }
            },
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.4).sp
        )
    }
}

@Composable
private fun NavLink(text: String, p: LandingPalette, onClick: () -> Unit) {
    Text(
        text,
        color = p.text2,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick).padding(vertical = 8.dp)
    )
}

private fun clampSp(min: Float, value: Float, max: Float) = value.coerceIn(min, max).sp

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Hero(p: LandingPalette, s: LandingStrings, w: Dp, reducedMotion: Boolean, onLogin: () -> Unit, onSignup: () -> Unit) {
    val phone = w <= 640.dp
    val band = p.band
    val spec = RadarSpec(
        beaconHeight = if (phone) 111.dp else 143.dp,
        topPadding = if (phone) 64.dp else 88.dp,
        bottomPadding = if (phone) 80.dp else 112.dp,
        ringRadius = 650.dp,
        gridRadii = listOf(150.dp, 310.dp, 490.dp, 700.dp),
        axes = true,
        sweepMillis = 9000,
        sweepAlpha = 1f,
        edgeOnTop = false
    )
    RadarBand(
        p,
        spec,
        reducedMotion,
        overlay = {
            if (w > 860.dp) {
                val near = if (w <= 1100.dp) 0.02f else null
                BlipCard(s.blips[0], band, 0, reducedMotion, Modifier.align(Alignment.TopStart).padding(start = w * (near ?: 0.04f), top = 150.dp))
                BlipCard(s.blips[1], band, 2000, reducedMotion, Modifier.align(Alignment.TopEnd).padding(end = w * (near ?: 0.03f), top = 100.dp))
                if (near == null) {
                    BlipCard(s.blips[2], band, 4000, reducedMotion, Modifier.align(Alignment.TopStart).padding(start = w * 0.05f, top = 540.dp))
                    BlipCard(s.blips[3], band, 5500, reducedMotion, Modifier.align(Alignment.TopEnd).padding(end = w * 0.04f, top = 550.dp))
                }
            }
        }
    ) {
        Wrap(w) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    buildAnnotatedString {
                        append(s.heroTitleStart)
                        // Espaço inquebrável: o destaque não se parte em duas linhas.
                        withStyle(SpanStyle(background = ButtonRed, color = Color.White)) {
                            append("\u2009${s.heroTitleHighlight.replace(' ', '\u00A0')}\u2009")
                        }
                    },
                    color = band.ink,
                    fontSize = clampSp(42f, w.value * 0.062f, 88f),
                    lineHeight = 1.08.em,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.045).em,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 44.dp).widthIn(max = 920.dp).semantics { heading() }.testTag("heroTitle")
                )
                Text(
                    s.heroSubtitle,
                    color = band.text2,
                    fontSize = if (phone) 18.sp else 20.sp,
                    lineHeight = 1.5.em,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 28.dp).widthIn(max = 660.dp)
                )
                CtaButtons(p, s.signup, s.login, phone, band.ink, onLogin, onSignup, Modifier.padding(top = 36.dp), "landingHeroSignup")
                val checks: @Composable () -> Unit = {
                    s.heroChecks.forEach { CheckItem(it, band.check, band.text2, fontSize = 15, iconSize = 18.dp) }
                }
                if (phone) {
                    Column(Modifier.padding(top = 32.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { checks() }
                } else {
                    FlowRow(
                        Modifier.padding(top = 32.dp),
                        horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) { checks() }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CtaButtons(
    p: LandingPalette,
    primary: String,
    secondary: String,
    phone: Boolean,
    ink: Color,
    onLogin: () -> Unit,
    onSignup: () -> Unit,
    modifier: Modifier,
    primaryTag: String
) {
    val primaryButton: @Composable (Modifier) -> Unit = { m ->
        LandingButton(onSignup, ButtonKind.PRIMARY, p, m.testTag(primaryTag), large = true) {
            ButtonText(primary, it, large = true)
            LineIcon(LineIconKind.ARROW_RIGHT, it, 18.dp, strokeWidth = 2.4f)
        }
    }
    val secondaryButton: @Composable (Modifier) -> Unit = { m ->
        LandingButton(onLogin, ButtonKind.SECONDARY, p, m, large = true, ink = ink) { ButtonText(secondary, it, large = true) }
    }
    if (phone) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            primaryButton(Modifier.fillMaxWidth())
            secondaryButton(Modifier.fillMaxWidth())
        }
    } else {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            primaryButton(Modifier)
            secondaryButton(Modifier)
        }
    }
}

@Composable
private fun SectionTitle(text: String, color: Color, w: Dp, align: TextAlign = TextAlign.Start, modifier: Modifier = Modifier) {
    Text(
        text,
        color = color,
        fontSize = clampSp(32f, w.value * 0.04f, 54f),
        lineHeight = 1.05.em,
        letterSpacing = (-0.04).em,
        fontWeight = FontWeight.ExtraBold,
        textAlign = align,
        modifier = modifier.padding(top = 12.dp).semantics { heading() }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Features(p: LandingPalette, s: LandingStrings, w: Dp, modifier: Modifier) {
    val phone = w <= 640.dp
    Box(modifier.fillMaxWidth().background(p.alt).padding(vertical = if (phone) 88.dp else 120.dp).testTag("landingFeatures")) {
        Wrap(w) {
            Column {
                val head: @Composable (Modifier) -> Unit = { m ->
                    Column(m) {
                        Kicker(s.featKicker, p.redDark)
                        SectionTitle(s.featTitle, p.ink, w)
                    }
                }
                val sub: @Composable (Modifier) -> Unit = { m ->
                    Column(m) {
                        Text(s.featSubtitle, color = p.text2, fontSize = 19.sp, lineHeight = 1.5.em, modifier = Modifier.widthIn(max = 640.dp))
                        FlowRow(
                            Modifier.padding(top = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            s.extras.forEach {
                                Text(
                                    it,
                                    color = p.text2,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .background(p.card, RoundedCornerShape(999.dp))
                                        .border(1.dp, p.border, RoundedCornerShape(999.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
                if (w > 1100.dp) {
                    Row(horizontalArrangement = Arrangement.spacedBy(56.dp), verticalAlignment = Alignment.Bottom) {
                        head(Modifier.weight(1f))
                        sub(Modifier.weight(1f))
                    }
                } else {
                    head(Modifier)
                    sub(Modifier.padding(top = 16.dp))
                }
                s.features.forEachIndexed { index, feature ->
                    FeatureRow(p, s, w, index, feature.title, feature.description, feature.bullets)
                }
            }
        }
    }
}

@Composable
private fun FeatureRow(p: LandingPalette, s: LandingStrings, w: Dp, index: Int, title: String, description: String, bullets: List<String>) {
    val phone = w <= 640.dp
    val single = w <= 860.dp
    val text: @Composable (Modifier) -> Unit = { m ->
        Column(m) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("0${index + 1}", color = p.redDark, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Box(Modifier.width(48.dp).height(2.dp).background(p.red))
            }
            Text(
                title,
                color = p.ink,
                fontSize = if (phone) 28.sp else clampSp(26f, w.value * 0.028f, 38f),
                lineHeight = 1.12.em,
                letterSpacing = (-0.03).em,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 16.dp).semantics { heading() }
            )
            Text(description, color = p.text2, fontSize = 18.sp, lineHeight = 1.55.em, modifier = Modifier.padding(top = 16.dp))
            Column(Modifier.padding(top = 22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                bullets.forEach { CheckItem(it, p.red, p.ink) }
            }
        }
    }
    val panel: @Composable (Modifier) -> Unit = { m ->
        val label = listOf(s.m1Label, s.m2Label, s.m3Label, s.m4Label, s.m5Label)[index]
        Box(
            m
                .background(p.redSoft, RoundedCornerShape(if (phone) 16.dp else 20.dp))
                .defaultMinSize(minHeight = if (phone) 0.dp else 380.dp)
                .padding(if (phone) 16.dp else if (single || w <= 1100.dp) 28.dp else 44.dp)
                .semantics(mergeDescendants = true) { contentDescription = label },
            contentAlignment = Alignment.Center
        ) {
            when (index) {
                0 -> KanbanMock(p, s, compact = phone)
                1 -> FiltersMock(p, s, compact = phone)
                2 -> NotificationsMock(p, s)
                3 -> AnalyticsMock(p, s)
                else -> DocumentMock(p, s, compact = phone)
            }
        }
    }
    val top = if (single) 72.dp else 104.dp
    if (single) {
        Column(Modifier.padding(top = top), verticalArrangement = Arrangement.spacedBy(32.dp)) {
            text(Modifier.fillMaxWidth())
            panel(Modifier.fillMaxWidth())
        }
    } else {
        val gap = if (w <= 1100.dp) 48.dp else 88.dp
        Row(Modifier.padding(top = top), horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
            if (index % 2 == 0) {
                text(Modifier.weight(1f))
                panel(Modifier.weight(1f))
            } else {
                panel(Modifier.weight(1f))
                text(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Faq(p: LandingPalette, s: LandingStrings, w: Dp, open: (String) -> Unit, modifier: Modifier) {
    val phone = w <= 640.dp
    var expanded by remember { mutableIntStateOf(0) }
    Box(modifier.fillMaxWidth().background(p.bg).padding(vertical = if (phone) 88.dp else 120.dp).testTag("landingFaq")) {
        Wrap(w, maxWidth = 920.dp) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Kicker(s.faqKicker, p.redDark)
                SectionTitle(s.faqTitle, p.ink, w, TextAlign.Center)
                Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        buildAnnotatedString {
                            append(s.faqSubtitle)
                            withStyle(SpanStyle(color = p.redDark, fontWeight = FontWeight.Bold)) { append(AppLinks.CONTACT_EMAIL) }
                            append(".")
                        },
                        color = p.text2,
                        fontSize = 19.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.clickable(role = Role.Button) { open("mailto:${AppLinks.CONTACT_EMAIL}") }
                    )
                }
                Column(Modifier.padding(top = 48.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    s.faqs.forEachIndexed { index, faq ->
                        val isOpen = expanded == index
                        val shape = RoundedCornerShape(14.dp)
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(p.card, shape)
                                .border(1.dp, if (isOpen) p.red else p.divider, shape)
                                .animateContentSize()
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable(role = Role.Button) { expanded = if (isOpen) -1 else index }
                                    .semantics { stateDescription = if (isOpen) "expanded" else "collapsed" }
                                    .padding(horizontal = if (phone) 18.dp else 24.dp, vertical = 20.dp)
                                    .testTag("faq$index"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    faq.question,
                                    color = p.ink,
                                    fontSize = if (phone) 16.5.sp else 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f).semantics { heading() }
                                )
                                Box(
                                    Modifier.size(34.dp).background(if (isOpen) ButtonRed else p.alt, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LineIcon(
                                        LineIconKind.CHEVRON_DOWN,
                                        if (isOpen) Color.White else p.ink,
                                        18.dp,
                                        Modifier.rotate(if (isOpen) 180f else 0f),
                                        strokeWidth = 2.4f
                                    )
                                }
                            }
                            if (isOpen) {
                                Text(
                                    faq.answer,
                                    color = p.text2,
                                    fontSize = if (phone) 16.sp else 17.sp,
                                    lineHeight = 1.55.em,
                                    modifier = Modifier.padding(
                                        start = if (phone) 18.dp else 24.dp,
                                        end = if (phone) 18.dp else 76.dp,
                                        bottom = if (phone) 20.dp else 24.dp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Downloads(p: LandingPalette, s: LandingStrings, w: Dp, open: (String) -> Unit, onLogin: () -> Unit, modifier: Modifier) {
    val phone = w <= 640.dp
    val single = w <= 860.dp
    Box(modifier.fillMaxWidth().background(p.alt).padding(vertical = if (phone) 88.dp else 120.dp).testTag("landingDownload")) {
        Wrap(w) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Kicker(s.dlKicker, p.redDark)
                SectionTitle(s.dlTitle, p.ink, w, TextAlign.Center)
                Text(
                    s.dlSubtitle,
                    color = p.text2,
                    fontSize = 19.sp,
                    lineHeight = 1.5.em,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp).widthIn(max = 640.dp)
                )
                val cards = listOf(
                    Triple(s.dlAndroid, LineIconKind.PHONE) { open(AppLinks.RELEASES_URL) },
                    Triple(s.dlWindows, LineIconKind.MONITOR) { open(AppLinks.RELEASES_URL) },
                    Triple(s.dlWeb, LineIconKind.GLOBE, onLogin)
                )
                if (single) {
                    Column(Modifier.padding(top = 52.dp).widthIn(max = 560.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        cards.forEachIndexed { i, (item, icon, action) -> DownloadCard(p, item, icon, i == 2, phone, action, Modifier.fillMaxWidth()) }
                    }
                } else {
                    Row(Modifier.padding(top = 52.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        cards.forEachIndexed { i, (item, icon, action) -> DownloadCard(p, item, icon, i == 2, phone, action, Modifier.weight(1f)) }
                    }
                }
                Text(
                    buildAnnotatedString {
                        append(s.dlAll)
                        withStyle(SpanStyle(color = p.redDark, fontWeight = FontWeight.Bold)) { append(s.dlAllLink) }
                    },
                    color = p.text2,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 28.dp).clickable(role = Role.Button) { open(AppLinks.RELEASES_URL) }
                )
            }
        }
    }
}

@Composable
private fun DownloadCard(
    p: LandingPalette,
    item: LandingDownload,
    icon: LineIconKind,
    secondary: Boolean,
    phone: Boolean,
    action: () -> Unit,
    modifier: Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .background(p.card, shape)
            .border(1.dp, p.divider, shape)
            .padding(if (phone) 22.dp else 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(48.dp).background(p.redSoft, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            LineIcon(icon, p.redDark, 26.dp)
        }
        Text(item.name, color = p.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.02).em, modifier = Modifier.padding(top = 8.dp))
        Text(item.description, color = p.text2, fontSize = 16.sp, lineHeight = 1.5.em)
        Text(item.meta, color = p.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        LandingButton(
            action,
            if (secondary) ButtonKind.SECONDARY else ButtonKind.PRIMARY,
            p,
            Modifier.padding(top = 8.dp).testTag("download${item.name}")
        ) { ButtonText(item.button, it) }
    }
}

@Composable
private fun FinalCta(p: LandingPalette, s: LandingStrings, w: Dp, reducedMotion: Boolean, onLogin: () -> Unit, onSignup: () -> Unit) {
    val phone = w <= 640.dp
    val band = p.band
    val spec = RadarSpec(
        beaconHeight = if (phone) 88.dp else 103.dp,
        topPadding = if (phone) 80.dp else 112.dp,
        bottomPadding = if (phone) 88.dp else 120.dp,
        ringRadius = 550.dp,
        gridRadii = listOf(150.dp, 310.dp, 490.dp),
        axes = false,
        sweepMillis = 14000,
        sweepAlpha = 0.6f,
        edgeOnTop = true
    )
    RadarBand(p, spec, reducedMotion) {
        Wrap(w) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    s.ctaTitle,
                    color = band.ink,
                    fontSize = clampSp(34f, w.value * 0.048f, 64f),
                    lineHeight = 1.04.em,
                    letterSpacing = (-0.045).em,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 40.dp).widthIn(max = 860.dp).semantics { heading() }
                )
                Text(
                    s.ctaSubtitle,
                    color = band.text2,
                    fontSize = 19.sp,
                    lineHeight = 1.5.em,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 20.dp).widthIn(max = 600.dp)
                )
                CtaButtons(p, s.ctaButton, s.login, phone, band.ink, onLogin, onSignup, Modifier.padding(top = 34.dp), "landingCtaSignup")
            }
        }
    }
}

@Composable
private fun Footer(s: LandingStrings, w: Dp, open: (String) -> Unit, onOpenLegal: (LegalKind) -> Unit, onTop: () -> Unit) {
    val phone = w <= 640.dp
    val light = Color(0xFFF8F8F7)
    val muted = Color(0xFFA6A6A3)
    Column(Modifier.fillMaxWidth().background(Color(0xFF1B1B1B)).padding(top = 72.dp, bottom = 36.dp).testTag("landingFooter")) {
        Wrap(w) {
            Column {
                val brand: @Composable (Modifier) -> Unit = { m ->
                    Column(m) {
                        Row(
                            Modifier.clickable(role = Role.Button, onClick = onTop).semantics(mergeDescendants = true) { contentDescription = s.logoHome },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LogoMark(30.dp, dotColor = light)
                            Text(
                                buildAnnotatedString {
                                    withStyle(SpanStyle(color = Color.White)) { append("Watch") }
                                    withStyle(SpanStyle(color = BrandRed)) { append("Jobs") }
                                },
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.4).sp
                            )
                        }
                        Text(s.footTagline, color = Color(0xFFBDBDBD), fontSize = 15.sp, lineHeight = 1.5.em, modifier = Modifier.padding(top = 16.dp).widthIn(max = 340.dp))
                    }
                }
                val legal: @Composable (Modifier) -> Unit = { m ->
                    FooterColumn(s.footLegal, muted, m) {
                        FooterLink(s.footPrivacy, light, "footPrivacy") { onOpenLegal(LegalKind.PRIVACY) }
                        FooterLink(s.footTerms, light, "footTerms") { onOpenLegal(LegalKind.TERMS) }
                    }
                }
                val connect: @Composable (Modifier) -> Unit = { m ->
                    FooterColumn(s.footConnect, muted, m) {
                        FooterLink("LinkedIn", light, "footLinkedin") { open(AppLinks.LINKEDIN_URL) }
                        FooterLink(s.footGithub, light, "footGithub") { open(AppLinks.GITHUB_URL) }
                        FooterLink(s.footContact, light, "footContact") { open("mailto:${AppLinks.CONTACT_EMAIL}") }
                    }
                }
                if (phone) {
                    brand(Modifier.fillMaxWidth())
                    Row(Modifier.padding(top = 40.dp), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                        legal(Modifier.weight(1f))
                        connect(Modifier.weight(1f))
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(48.dp)) {
                        brand(Modifier.weight(2f))
                        legal(Modifier.weight(1f))
                        connect(Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(56.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF363634)))
                val bottom: @Composable () -> Unit = {
                    Text(s.footCopy, color = muted, fontSize = 14.sp)
                    Text(AppLinks.CONTACT_EMAIL, color = muted, fontSize = 14.sp)
                }
                if (phone) {
                    Column(Modifier.padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { bottom() }
                } else {
                    Row(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalArrangement = Arrangement.SpaceBetween) { bottom() }
                }
            }
        }
    }
}

@Composable
private fun FooterColumn(title: String, color: Color, modifier: Modifier, links: @Composable () -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            title.uppercase(),
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.12.em,
            modifier = Modifier.padding(bottom = 4.dp).semantics { heading() }
        )
        links()
    }
}

@Composable
private fun FooterLink(text: String, color: Color, tag: String, onClick: () -> Unit) {
    Text(
        text,
        color = color,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick).padding(vertical = 2.dp).testTag(tag)
    )
}

