package com.example.mpipcomunication.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

/** Горна лента со копче „Назад“ и наслов на екранот. */
@Composable
fun FinkiTopBar(title: String, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = FinkiDimens.Space2, vertical = FinkiDimens.Space2),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
    ) {
        IconButton(onClick = onBackClick, modifier = Modifier.size(FinkiDimens.TargetMin)) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Назад",
                tint = FinkiTheme.extra.link,
                modifier = Modifier.size(FinkiDimens.IconMd),
            )
        }
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
    }
}

/** Иницијали од име и презиме, без титулата: „Д-р Елена Костова“ → „ЕК“. */
fun initialsOf(fullName: String): String =
    fullName.split(" ")
        .filter { it.isNotBlank() && !it.equals("Д-р", ignoreCase = true) }
        .take(2)
        .joinToString("") { it.first().uppercase() }

/** Круг со иницијалите на лицето. Името секогаш стои до него, па читачот на екран го прескокнува. */
@Composable
fun PersonAvatar(fullName: String, modifier: Modifier = Modifier, size: Dp = 56.dp) {
    val x = FinkiTheme.extra
    Box(
        modifier = modifier
            .size(size)
            .background(x.statusOkBg, CircleShape)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        // Големината е во dp за иницијалите да останат во кругот и при голем фонт.
        val fontSize = with(LocalDensity.current) { (size * 0.36f).toSp() }
        Text(
            initialsOf(fullName),
            style = MaterialTheme.typography.titleLarge.copy(fontSize = fontSize),
            color = x.statusOk,
            maxLines = 1,
            softWrap = false,
        )
    }
}
