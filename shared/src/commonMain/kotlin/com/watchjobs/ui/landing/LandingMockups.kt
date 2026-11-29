package com.watchjobs.ui.landing

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.watchjobs.i18n.LandingStrings

// Mini-telas das funcionalidades, desenhadas em Compose a partir do protótipo (kanban, filtros, avisos, analytics, currículo).

@Composable
private fun MockCard(p: LandingPalette, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(10.dp, shape, ambientColor = Color.Black.copy(alpha = 0.2f), spotColor = Color.Black.copy(alpha = 0.3f))
            .background(p.card, shape)
            .border(1.dp, p.divider, shape),
        content = content
    )
}

@Composable
private fun CardHeader(p: LandingPalette, title: String, action: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
        action()
    }
    Divider(p)
}

@Composable
private fun Divider(p: LandingPalette) {
    Box(Modifier.fillMaxWidth().height(1.dp).background(p.divider))
}

@Composable
private fun Tag(text: String, color: Color, background: Color) {
    Text(
        text,
        color = color,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 6.dp).background(background, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 1.dp)
    )
}

// M1: quadro kanban na visão detalhada (4 colunas; 2 no celular).
@Composable
fun KanbanMock(p: LandingPalette, s: LandingStrings, compact: Boolean) {
    MockCard(p) {
        CardHeader(p, s.tabBoard) {
            Row(Modifier.background(p.alt, RoundedCornerShape(6.dp)).padding(2.dp)) {
                Text(s.viewSimple, color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                Text(
                    s.viewDetailed,
                    color = p.ink,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .shadow(1.dp, RoundedCornerShape(5.dp))
                        .background(p.card, RoundedCornerShape(5.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        val columns = listOf(s.colReview, s.colInterview, s.colTest, s.colOffer).withIndex().toList()
        val rows = if (compact) columns.chunked(2) else listOf(columns)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (index, title) ->
                        val offer = index == 3
                        Column(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .defaultMinSize(minHeight = if (compact) 0.dp else 190.dp)
                                .background(p.alt, RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp, vertical = 8.dp)
                        ) {
                            Text(
                                title.uppercase(),
                                color = if (offer) p.redDark else p.muted,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 3.dp)
                            )
                            KanbanColumnCards(p, s, index)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KanbanColumnCards(p: LandingPalette, s: LandingStrings, column: Int) {
    when (column) {
        0 -> {
            KanbanCard(p, s.c4Role, "Nimbus Labs")
            KanbanCard(p, s.c3Role, "Orbita")
        }
        1 -> KanbanCard(p, s.c5Role, "Vértice", tag = s.c5Tag)
        2 -> KanbanCard(p, s.c6Role, "Lumen Pay", tag = s.c6Tag, hot = true)
        else -> KanbanCard(p, s.c8Role, "Acme Tech", tag = s.c8Tag, success = true)
    }
}

@Composable
private fun KanbanCard(p: LandingPalette, role: String, company: String, tag: String? = null, hot: Boolean = false, success: Boolean = false) {
    val shape = RoundedCornerShape(6.dp)
    Column(
        Modifier
            .padding(top = 6.dp)
            .fillMaxWidth()
            .then(if (hot) Modifier.border(2.dp, p.red.copy(alpha = 0.25f), shape) else Modifier)
            .background(p.card, shape)
            .border(1.dp, if (hot) p.red else p.divider, shape)
            .padding(7.dp)
    ) {
        Text(role, color = p.ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 13.sp)
        Text(company, color = p.muted, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
        tag?.let {
            if (success) Tag(it, p.success, p.success.copy(alpha = 0.14f)) else Tag(it, p.redDark, p.redSoft)
        }
    }
}

// M2: painel de filtros e lista de vagas ordenada por match.
@Composable
fun FiltersMock(p: LandingPalette, s: LandingStrings, compact: Boolean) {
    MockCard(p) {
        val filters: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                FilterGroup(p, s.m2Mode, listOf(s.m2Remote to true, s.m2Hybrid to true, s.m2Onsite to false), compact, first = true)
                FilterGroup(p, s.m2Level, listOf(s.m2Junior to false, s.m2Mid to true, s.m2Senior to true), compact)
                FilterGroup(p, s.m2Contract, listOf(s.m2Clt to true, s.m2Pj to false), compact)
            }
        }
        val results: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    "⌕ kotlin",
                    color = p.muted,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth().border(1.dp, p.border, RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 8.dp)
                )
                ResultRow(p, s.c1Role, s.c1Meta, "94%")
                ResultRow(p, s.c8Role, s.c8Meta, "91%")
                ResultRow(p, s.c4Role, s.c4Meta, "86%")
                ResultRow(p, s.c5Role, s.c5Meta, "80%", last = true)
            }
        }
        if (compact) {
            filters(Modifier.fillMaxWidth())
            Divider(p)
            results(Modifier.fillMaxWidth())
        } else {
            Row(Modifier.height(IntrinsicSize.Max)) {
                filters(Modifier.width(170.dp))
                Box(Modifier.width(1.dp).fillMaxHeight().background(p.divider))
                results(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FilterGroup(p: LandingPalette, title: String, options: List<Pair<String, Boolean>>, compact: Boolean, first: Boolean = false) {
    Text(title, color = p.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = if (first) 0.dp else 12.dp, bottom = 6.dp))
    if (compact) {
        options.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { (label, on) -> Box(Modifier.weight(1f)) { CheckOption(p, label, on) } }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    } else {
        options.forEach { (label, on) -> CheckOption(p, label, on) }
    }
}

@Composable
private fun CheckOption(p: LandingPalette, label: String, on: Boolean) {
    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        val shape = RoundedCornerShape(3.dp)
        Box(
            Modifier.size(14.dp).border(1.5.dp, if (on) p.red else p.border, shape).padding(3.dp)
                .then(if (on) Modifier.background(p.red, RoundedCornerShape(1.dp)) else Modifier)
        )
        Text(label, color = p.ink, fontSize = 12.5.sp)
    }
}

@Composable
private fun ResultRow(p: LandingPalette, role: String, meta: String, score: String, last: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(role, color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(meta, color = p.muted, fontSize = 11.5.sp)
        }
        Text(
            score,
            color = p.success,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.background(p.success.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
    if (!last) Divider(p)
}

// M3: menu de notificações com dois avisos não lidos.
@Composable
fun NotificationsMock(p: LandingPalette, s: LandingStrings) {
    MockCard(p) {
        CardHeader(p, s.m3Title) {
            Text(s.m3MarkAll, color = p.redDark, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.6.sp)
        }
        s.notifications.forEachIndexed { index, item ->
            val unread = index < 2
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(if (unread) p.redSoft.copy(alpha = 0.55f) else Color.Transparent)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    Modifier.padding(top = 6.dp).size(9.dp)
                        .then(if (unread) Modifier.background(p.red, CircleShape) else Modifier.border(1.5.dp, p.border, CircleShape))
                )
                Column(Modifier.weight(1f)) {
                    Text(item.title, color = p.ink, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    Text(item.subtitle, color = p.muted, fontSize = 12.sp)
                }
                Text(item.score.orEmpty(), color = p.muted, fontSize = 11.5.sp, maxLines = 1)
            }
            Divider(p)
        }
        Text(
            s.m3More,
            color = p.ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// M4: indicadores e funil de candidaturas.
@Composable
fun AnalyticsMock(p: LandingPalette, s: LandingStrings) {
    MockCard(p) {
        CardHeader(p, s.m4Title) {
            Text(s.m4Period, color = p.redDark, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.6.sp)
        }
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Kpi(p, s.m4Applications, "31", "65%")
                Kpi(p, s.m4Interviews, "9", "29%")
                Kpi(p, s.m4Offers, "2", null)
            }
            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                FunnelRow(p, s.colSaved, 1f, "48", p.ink)
                FunnelRow(p, s.m4Applications, 0.65f, "31", p.ink)
                FunnelRow(p, s.m4Interviews, 0.19f, "9", p.ink)
                FunnelRow(p, s.m4Offers, 0.05f, "2", p.red)
            }
        }
    }
}

@Composable
private fun RowScope.Kpi(p: LandingPalette, label: String, value: String, rate: String?) {
    Column(
        Modifier.weight(1f).border(1.dp, p.divider, RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, color = p.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, color = p.ink, fontSize = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
            rate?.let { Text(it, color = p.success, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp, bottom = 5.dp)) }
        }
    }
}

@Composable
private fun FunnelRow(p: LandingPalette, label: String, fraction: Float, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, color = p.ink, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(92.dp))
        Box(Modifier.weight(1f)) {
            Box(Modifier.fillMaxWidth(fraction).height(14.dp).background(color, RoundedCornerShape(4.dp)))
        }
        Text(value, color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(30.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}

// M5: currículo adaptado, versões e exportação.
@Composable
fun DocumentMock(p: LandingPalette, s: LandingStrings, compact: Boolean) {
    MockCard(p) {
        val page: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier.padding(18.dp)) {
                Text(s.m5Doc, color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Line(p, 0.6f)
                Box(Modifier.padding(top = 16.dp).fillMaxWidth(0.4f).height(8.dp).background(p.red, RoundedCornerShape(4.dp)))
                Line(p, 1f); Line(p, 0.92f); Line(p, 0.76f)
                Box(Modifier.padding(top = 16.dp).fillMaxWidth(0.3f).height(8.dp).background(p.red, RoundedCornerShape(4.dp)))
                Line(p, 0.88f); Line(p, 0.7f)
            }
        }
        val versions: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier.padding(14.dp)) {
                Text(s.m5Versions, color = p.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                VersionRow(p, "v3", s.now, on = true)
                VersionRow(p, "v2", s.yesterday)
                VersionRow(p, "v1", s.m5Ago)
            }
        }
        if (compact) {
            page(Modifier.fillMaxWidth())
            Divider(p)
            versions(Modifier.fillMaxWidth())
        } else {
            Row(Modifier.height(IntrinsicSize.Max)) {
                page(Modifier.weight(1f))
                Box(Modifier.width(1.dp).fillMaxHeight().background(p.divider))
                versions(Modifier.width(140.dp))
            }
        }
        Divider(p)
        Row(Modifier.padding(horizontal = 18.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                s.m5Pdf,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.background(ButtonRed, RoundedCornerShape(6.dp)).padding(horizontal = 10.dp, vertical = 6.dp)
            )
            Text(
                s.m5Word,
                color = p.ink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.border(1.5.dp, p.ink, RoundedCornerShape(6.dp)).padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun Line(p: LandingPalette, fraction: Float) {
    Box(Modifier.padding(top = 8.dp).fillMaxWidth(fraction).height(7.dp).background(p.divider, RoundedCornerShape(4.dp)))
}

@Composable
private fun VersionRow(p: LandingPalette, version: String, time: String, on: Boolean = false) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (on) Modifier.background(p.redSoft, RoundedCornerShape(6.dp)) else Modifier)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val color = if (on) p.redDark else p.ink
        val weight = if (on) FontWeight.Bold else FontWeight.Normal
        Text(version, color = color, fontSize = 12.sp, fontWeight = weight)
        Text(time, color = color, fontSize = 12.sp, fontWeight = weight)
    }
}
