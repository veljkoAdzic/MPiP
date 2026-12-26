package com.example.mpipcomunication.ui.theme

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mpipcomunication.R

// ───────────────────────── Фокус ─────────────────────────

/** Рамка за фокус од 3dp во бојата `focus` (тастатура, прекинувачи, D-pad). */
@Composable
private fun Modifier.finkiFocusRing(interactionSource: MutableInteractionSource, shape: Shape): Modifier {
    val focused by interactionSource.collectIsFocusedAsState()
    return if (focused) this.border(3.dp, _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme.extra.focus, shape) else this
}

// ───────────────────────── Копчиња ─────────────────────────

@Composable
private fun FinkiButtonImpl(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    icon: ImageVector?,
    enabled: Boolean,
    containerColor: Color,
    contentColor: Color,
    border: BorderStroke?,
    minHeight: Dp,
) {
    val extra = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme.extra
    val shape = RoundedCornerShape(_root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.RadiusMd)
    val interaction = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = minHeight)
            .widthIn(min = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.TargetMin)
            .finkiFocusRing(interaction, shape),
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = extra.surfaceSunken,
            disabledContentColor = extra.inkMuted,
        ),
        border = if (enabled) border else BorderStroke(2.dp, extra.border),
        contentPadding = PaddingValues(horizontal = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space5, vertical = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space3),
        interactionSource = interaction,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = _root_ide_package_.androidx.compose.ui.Modifier.Companion.size(
                _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.IconMd))
            Spacer(
                _root_ide_package_.androidx.compose.ui.Modifier.Companion.width(
                    _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space2))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

/** Главната акција на екранот — една по екран. */
@Composable
fun FinkiPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) = FinkiButtonImpl(
    text, onClick, modifier, icon, enabled,
    containerColor = MaterialTheme.colorScheme.primary,
    contentColor = MaterialTheme.colorScheme.onPrimary,
    border = null,
    minHeight = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.TargetMin,
)

/** Втора акција со полнење (на пр. „Одложи“). */
@Composable
fun FinkiSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) = FinkiButtonImpl(
    text, onClick, modifier, icon, enabled,
    containerColor = MaterialTheme.colorScheme.secondary,
    contentColor = MaterialTheme.colorScheme.onSecondary,
    border = null,
    minHeight = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.TargetMin,
)

/** Трета акција или „Откажи“. */
@Composable
fun FinkiOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) = FinkiButtonImpl(
    text, onClick, modifier, icon, enabled,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    contentColor = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme.extra.link,
    border = BorderStroke(2.dp, _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme.extra.border),
    minHeight = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.TargetMin,
)

/** SOS и итни повици. Висина 72dp. */
@Composable
fun FinkiSosButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = Icons.Rounded.Call,
    enabled: Boolean = true,
) = FinkiButtonImpl(
    text, onClick, modifier, icon, enabled,
    containerColor = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme.extra.danger,
    contentColor = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme.extra.onDanger,
    border = null,
    minHeight = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.TargetLarge,
)

// ───────────────────────── Статус ─────────────────────────

/** Исходите од заедничкиот договор за набљудувања + отворен инцидент. Зборовите се фиксни. */
enum class ObservationStatus(val label: String) {
    NoConcern("Нема загриженост"),          // NO_CONFIGURED_CONCERN
    ReviewRequested("Потребна проверка"),   // REVIEW_REQUESTED
    UnableToAssess("Не може да се процени"),// UNABLE_TO_ASSESS
    Interrupted("Прекинато"),               // INTERRUPTED
    Incident("Потребна е помош"),           // отворен инцидент / SOS
}

@Composable
fun StatusBadge(status: ObservationStatus, modifier: Modifier = Modifier) {
    val x = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme.extra
    val (fg, bg, icon) = when (status) {
        ObservationStatus.NoConcern -> Triple(x.statusOk, x.statusOkBg, Icons.Rounded.CheckCircle)
        ObservationStatus.ReviewRequested -> Triple(x.statusReview, x.statusReviewBg, Icons.Rounded.Warning)
        ObservationStatus.UnableToAssess -> Triple(x.statusUnknown, x.statusUnknownBg, Icons.Rounded.Info)
        ObservationStatus.Interrupted -> Triple(x.statusUnknown, x.statusUnknownBg, Icons.Rounded.Close)
        ObservationStatus.Incident -> Triple(x.danger, x.dangerBg, Icons.Rounded.Notifications)
    }
    Row(
        modifier = modifier
            .heightIn(min = 40.dp)
            .background(bg, RoundedCornerShape(percent = 50))
            .padding(start = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space3, end = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space4, top = 6.dp, bottom = 6.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(_root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space2),
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = _root_ide_package_.androidx.compose.ui.Modifier.Companion.size(
            _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.IconMd))
        Text(status.label, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}

// ───────────────────────── Плочка и картичка ─────────────────────────

/** Голема плочка за почетниот екран на пациентот (мрежа од 2 колони). `badge` е кратка ознака, на пр. „2 нови“. */
@Composable
fun ActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emergency: Boolean = false,
    badge: String? = null,
) {
    val x = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme.extra
    val shape = RoundedCornerShape(_root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.RadiusLg)
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier.finkiFocusRing(interaction, shape),
        shape = shape,
        color = if (emergency) x.danger else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (emergency) x.onDanger else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(2.dp, if (emergency) x.danger else x.border),
        shadowElevation = if (emergency) 0.dp else 1.dp,
        interactionSource = interaction,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 136.dp)
                .padding(start = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space4, top = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space4, end = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space3, bottom = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space4),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (emergency) x.onDanger else x.link,
                    modifier = Modifier.size(_root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.IconLg),
                )
                if (badge != null) {
                    Text(
                        badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(percent = 50))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
            Spacer(
                _root_ide_package_.androidx.compose.ui.Modifier.Companion.height(
                    _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space4))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Картичка за набљудување, потсетник или инцидент. */
@Composable
fun InfoCard(
    status: ObservationStatus,
    title: String,
    body: String,
    meta: String,
    modifier: Modifier = Modifier,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val x = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme.extra
    val incident = status == ObservationStatus.Incident
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(_root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.RadiusMd),
        color = if (incident) x.dangerBg else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(if (incident) 2.dp else 1.dp, if (incident) x.danger else x.divider),
        shadowElevation = if (incident) 0.dp else 1.dp,
    ) {
        Column(
            modifier = _root_ide_package_.androidx.compose.ui.Modifier.Companion.padding(
                _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space4),
            verticalArrangement = Arrangement.spacedBy(_root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space3),
        ) {
            StatusBadge(status)
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Text(body, style = MaterialTheme.typography.bodyMedium)
            Text(meta, style = MaterialTheme.typography.bodySmall, color = x.inkMuted)
            if (actions != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(_root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space4), content = actions)
            }
        }
    }
}

// ───────────────────────── Лого, подножје, почетен екран ─────────────────────────

/** Знакот на Близу. Ја следи темата на FinkiTheme (и кога темната тема е форсирана). */
@Composable
fun BlizuMark(
    modifier: Modifier = Modifier.size(120.dp),
    contentDescription: String? = null,
) {
    Image(
        painter = painterResource(if (_root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme.extra.isDark) R.drawable.blizu_mark_dark else R.drawable.blizu_mark),
        contentDescription = contentDescription,
        modifier = modifier,
    )
}

const val FINKI_LOGO_DESCRIPTION =
    "Лого на ФИНКИ – Факултет за информатички науки и компјутерско инженерство, " +
        "Универзитет „Св. Кирил и Методиј“ во Скопје"

/** Однос ширина/висина на finki_logo.png (3534 × 600). */
private const val LOGO_ASPECT = 3534f / 600f

/** Логото на ФИНКИ на светла плочка (`logo-plate`), во оригиналните бои. */
@Composable
fun FinkiLogo(
    modifier: Modifier = Modifier,
    imageModifier: Modifier = _root_ide_package_.androidx.compose.ui.Modifier.Companion.width(
        _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.LogoSplashWidth).aspectRatio(LOGO_ASPECT),
) {
    Box(
        modifier
            .background(
                _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme.extra.logoPlate, RoundedCornerShape(
                    _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.RadiusMd))
            .padding(_root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space3),
    ) {
        Image(
            painter = painterResource(R.drawable.finki_logo),
            contentDescription = FINKI_LOGO_DESCRIPTION,
            modifier = imageModifier,
        )
    }
}

/** Подножје за „За апликацијата“, „Поставки“, најава и почетниот екран на негувателот. */
@Composable
fun FinkiFooter(modifier: Modifier = Modifier) {
    val x = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme.extra
    Column(modifier.fillMaxWidth()) {
        HorizontalDivider(color = x.divider)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(x.surfaceSunken)
                .padding(horizontal = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space5, vertical = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space4),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(_root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space2),
        ) {
            FinkiLogo(
                imageModifier = _root_ide_package_.androidx.compose.ui.Modifier.Companion
                    .height(_root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.LogoFooterHeight)
                    .aspectRatio(LOGO_ASPECT, matchHeightConstraintsFirst = true),
            )
            Text(
                "Студентски проект · ФИНКИ, УКИМ",
                style = MaterialTheme.typography.bodySmall,
                color = x.inkMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Почетен екран „Близу“: знакот во средина на концентрични кругови што бледнеат,
 * името, пораката „Тука сме за Вас.“ и логото на ФИНКИ при дното.
 * Прикажувајте го само додека апликацијата навистина се вчитува.
 */
@Composable
fun FinkiSplashScreen(
    modifier: Modifier = Modifier,
    appName: String = "Близу",
    tagline: String = "Тука сме за Вас.",
    showProgress: Boolean = false,
) {
    val x = mk.ukim.finki.blizu.core.designsystem.FinkiTheme.extra
    val dimens = mk.ukim.finki.blizu.core.designsystem.FinkiDimens
    val ringColor = mk.ukim.finki.blizu.core.designsystem.FinkiPalette.Blue
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Знакот е ~38% од ширината на екранот, како во дизајнот.
            val markSize = maxWidth * 0.38f
            val ringStroke = maxWidth * 0.017f
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(bottom = dimens.Space6),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.weight(1f))
                Box(contentAlignment = Alignment.Center) {
                    // Кругови околу знакот: радиус × множител, сè побледи нанадвор.
                    Canvas(Modifier.size(markSize)) {
                        val r = size.minDimension / 2f
                        val stroke = Stroke(width = ringStroke.toPx())
                        listOf(1.62f to 0.36f, 2.12f to 0.22f, 2.64f to 0.13f, 3.10f to 0.07f)
                            .forEach { (scale, alpha) ->
                                drawCircle(ringColor.copy(alpha = alpha), radius = r * scale, style = stroke)
                            }
                    }
                    BlizuMark(Modifier.size(markSize))
                }
                Spacer(Modifier.weight(1f))
                Text(
                    appName,
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 48.sp, lineHeight = 56.sp),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(dimens.Space3))
                Text(
                    tagline,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 24.sp, lineHeight = 32.sp),
                    color = x.inkMuted,
                    textAlign = TextAlign.Center,
                )
                if (showProgress) {
                    Spacer(Modifier.height(dimens.Space5))
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.weight(0.6f))
                FinkiLogo(
                    imageModifier = Modifier
                        .width(this@BoxWithConstraints.maxWidth * 0.68f)
                        .aspectRatio(LOGO_ASPECT),
                )
            }
        }
    }
}

// ───────────────────────── Прегледи (Android Studio) ─────────────────────────

@Preview(name = "Splash – светла", widthDp = 360, heightDp = 720)
@Preview(name = "Splash – темна", widthDp = 360, heightDp = 720, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SplashPreview() = _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme {
    FinkiSplashScreen()
}

@Preview(name = "Компоненти – светла", widthDp = 360)
@Preview(name = "Компоненти – темна", widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComponentsPreview() =
    _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                _root_ide_package_.androidx.compose.ui.Modifier.Companion.padding(
                    _root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space5
                ),
                verticalArrangement = Arrangement.spacedBy(_root_ide_package_.mk.ukim.finki.blizu.core.designsystem.FinkiDimens.Space4)
            ) {
                FinkiPrimaryButton("Го зедов лекот", onClick = {})
                FinkiOutlinedButton("Подоцна", onClick = {})
                FinkiSosButton("Повикај помош", onClick = {})
                StatusBadge(ObservationStatus.ReviewRequested)
                InfoCard(
                    status = ObservationStatus.NoConcern,
                    title = "Ноќна проверка",
                    body = "Камерата и микрофонот снимаа 2 минути.",
                    meta = "10 декември, 02:30 · Тим 7",
                )
                FinkiFooter()
            }
        }
    }
