package com.example.mpipcomunication.call.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mpipcomunication.call.CallPeer
import com.example.mpipcomunication.call.CallState
import com.example.mpipcomunication.call.EndReason
import com.example.mpipcomunication.call.formatCallDuration
import com.example.mpipcomunication.call.formatCallTime
import com.example.mpipcomunication.ui.theme.FinkiOutlinedButton
import com.example.mpipcomunication.ui.theme.FinkiPrimaryButton
import com.example.mpipcomunication.ui.theme.FinkiSosButton
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiPalette
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme
import org.webrtc.EglBase

// ───────────────────────── 11 · Повикување и дозвола ─────────────────────────

@Composable
internal fun OutgoingCallScreen(peer: CallPeer, onHangUp: () -> Unit) = CallLayout(
    info = { PeerInfo(peer.initials, peer.name, peer.role, "Се јавуваме…") },
    actions = { HangUpButton(onHangUp) },
)

/** Она што се гледа зад панелот: соговорникот, без копчиња. */
@Composable
internal fun PromptBackground(call: CallState, elapsedSeconds: Long) {
    val (peer, status) = when (call) {
        is CallState.Outgoing -> call.peer to "Се јавуваме…"
        is CallState.Incoming -> call.peer to "Ве повикува"
        is CallState.Active -> call.peer to callStatusText(call, elapsedSeconds)
        is CallState.Ended, CallState.Idle -> return
    }
    CallLayout(info = { PeerInfo(peer.initials, peer.name, peer.role, status) }, actions = {})
}

/** Панел над екранот за повик. Содржината под него е избледена и не се чита. */
@Composable
internal fun PermissionPanel(
    prompt: PermissionPrompt,
    peer: CallPeer,
    onAllow: () -> Unit,
    onNotNow: () -> Unit,
    content: @Composable () -> Unit,
) {
    val microphone = prompt.permission == CallPermission.Microphone
    val shape = RoundedCornerShape(topStart = FinkiDimens.RadiusLg, topEnd = FinkiDimens.RadiusLg)
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(Modifier.weight(1f).alpha(0.35f).clearAndSetSemantics {}) { content() }
        Surface(
            shape = shape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.5.dp, FinkiTheme.extra.border),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = FinkiDimens.Space5)
                    .padding(top = 28.dp, bottom = FinkiDimens.Space5),
            ) {
                Icon(
                    if (microphone) CallIcons.Mic else CallIcons.Video,
                    contentDescription = null,
                    tint = FinkiTheme.extra.link,
                    modifier = Modifier.size(FinkiDimens.IconLg),
                )
                Spacer(Modifier.height(FinkiDimens.Space4))
                Text(
                    if (microphone) "Дозволете микрофон" else "Дозволете камера",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(FinkiDimens.Space4))
                Text(
                    if (microphone) {
                        "За да ве слушне ${peer.firstName}, ни треба микрофонот. Го користиме само додека трае повикот."
                    } else {
                        "За да ве види ${peer.firstName}, ни треба камерата. Ја користиме само додека трае видеото."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(FinkiDimens.Space4))
                FinkiPrimaryButton(
                    if (prompt.needsSettings) "Отвори поставки" else "Дозволи",
                    onAllow,
                    Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(FinkiDimens.Space4))
                FinkiOutlinedButton("Не сега", onNotNow, Modifier.fillMaxWidth())
            }
        }
    }
}

// ───────────────────────── 12 · Дојдовен повик ─────────────────────────

@Composable
internal fun IncomingCallScreen(peer: CallPeer, onAccept: () -> Unit, onDecline: () -> Unit) = CallLayout(
    info = { PeerInfo(peer.initials, peer.name, peer.role, "Ве повикува") },
    actions = {
        FinkiPrimaryButton(
            "Јави се", onAccept, Modifier.fillMaxWidth().heightIn(min = 80.dp), CallIcons.Phone,
        )
        Spacer(Modifier.height(FinkiDimens.Space4))
        FinkiSosButton("Одбиј", onDecline, Modifier.fillMaxWidth(), CallIcons.HangUp)
    },
)

// ───────────────────────── 13 и 14 · Разговор ─────────────────────────

@Composable
internal fun VoiceCallScreen(
    call: CallState.Active,
    elapsedSeconds: Long,
    onToggleMic: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleVideo: () -> Unit,
    onHangUp: () -> Unit,
) = CallLayout(
    info = {
        PeerInfo(
            initials = call.peer.initials,
            title = call.peer.name,
            subtitle = call.peer.role,
            status = callStatusText(call, elapsedSeconds),
            ringsActive = !call.reconnecting,
            announceStatus = call.reconnecting || call.connectedAt == null,
        )
        if (call.reconnecting) {
            Spacer(Modifier.height(FinkiDimens.Space3))
            WeakInternetBanner()
        }
    },
    actions = {
        CallControls(call, onToggleMic, onToggleSpeaker, onToggleVideo)
        Spacer(Modifier.height(20.dp))
        HangUpButton(onHangUp)
    },
)

private fun callStatusText(call: CallState.Active, elapsedSeconds: Long) = when {
    call.reconnecting -> "Се поврзуваме пак…"
    call.connectedAt == null -> "Се поврзуваме…"
    else -> formatCallTime(elapsedSeconds)
}

@Composable
private fun WeakInternetBanner(modifier: Modifier = Modifier) {
    val extra = FinkiTheme.extra
    Row(
        modifier
            .fillMaxWidth()
            .background(extra.statusReviewBg, RoundedCornerShape(FinkiDimens.RadiusMd))
            .padding(horizontal = FinkiDimens.Space4, vertical = FinkiDimens.Space3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
    ) {
        Icon(CallIcons.WifiOff, contentDescription = null, tint = extra.statusReview, modifier = Modifier.size(FinkiDimens.IconMd))
        Text(
            "Слаб интернет. Почекајте малку, не прекинувајте.",
            style = MaterialTheme.typography.labelSmall,
            color = extra.statusReview,
        )
    }
}

// ───────────────────────── 15 · Видео ─────────────────────────

@Composable
internal fun VideoCallScreen(
    call: CallState.Active,
    elapsedSeconds: Long,
    eglContext: EglBase.Context?,
    onToggleMic: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleVideo: () -> Unit,
    onHangUp: () -> Unit,
    localVideoOn: Boolean = call.localVideo != null,
) {
    val extra = FinkiTheme.extra
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().background(extra.statusOkBg)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (call.remoteVideo != null && eglContext != null) {
                VideoView(call.remoteVideo, eglContext, Modifier.fillMaxSize())
            } else {
                Text(
                    "Видео од ${call.peer.firstName}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = extra.statusOk,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            Column(
                Modifier
                    .statusBarsPadding()
                    .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space4),
                verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(
                        Modifier
                            .weight(1f, fill = false)
                            .background(colors.background, RoundedCornerShape(FinkiDimens.RadiusMd))
                            .padding(horizontal = FinkiDimens.Space4, vertical = FinkiDimens.Space2),
                    ) {
                        Text(call.peer.name, style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
                        Text(
                            callStatusText(call, elapsedSeconds),
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.inkMuted,
                        )
                    }
                    Spacer(Modifier.size(FinkiDimens.Space4))
                    OwnVideo(call, eglContext)
                }
                if (call.reconnecting) WeakInternetBanner()
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .background(
                    colors.background,
                    RoundedCornerShape(topStart = FinkiDimens.RadiusLg, topEnd = FinkiDimens.RadiusLg),
                )
                .navigationBarsPadding()
                .padding(horizontal = FinkiDimens.Space5)
                .padding(top = 20.dp, bottom = FinkiDimens.Space5),
        ) {
            CallControls(call, onToggleMic, onToggleSpeaker, onToggleVideo, localVideoOn)
            Spacer(Modifier.height(FinkiDimens.Space4))
            HangUpButton(onHangUp)
        }
    }
}

@Composable
private fun OwnVideo(call: CallState.Active, eglContext: EglBase.Context?) {
    val shape = RoundedCornerShape(FinkiDimens.RadiusLg)
    Box(
        Modifier
            .size(width = 104.dp, height = 144.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(2.dp, MaterialTheme.colorScheme.background, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (call.localVideo != null && eglContext != null) {
            VideoView(call.localVideo, eglContext, Modifier.fillMaxSize().padding(2.dp).clip(shape), mirror = true)
        } else {
            Text("Вие", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

// ───────────────────────── 16 · Крај ─────────────────────────

/** [onSendMessage] е null додека нема екран за пораки; тогаш копчето е исклучено. */
@Composable
internal fun CallEndedScreen(
    call: CallState.Ended,
    onCallAgain: () -> Unit,
    onSendMessage: (() -> Unit)?,
    onHome: () -> Unit,
) = CallLayout(
    info = {
        PeerInfo(
            initials = call.peer.initials,
            title = "Повикот заврши",
            subtitle = call.peer.name,
            status = endedText(call),
            ringsActive = false,
        )
    },
    actions = {
        FinkiPrimaryButton("Повикај пак", onCallAgain, Modifier.fillMaxWidth(), CallIcons.Phone)
        Spacer(Modifier.height(FinkiDimens.Space3))
        FinkiOutlinedButton(
            "Прати порака",
            onClick = { onSendMessage?.invoke() },
            modifier = Modifier.fillMaxWidth(),
            icon = CallIcons.Message,
            enabled = onSendMessage != null,
        )
        Spacer(Modifier.height(FinkiDimens.Space3))
        FinkiOutlinedButton("Почетна", onHome, Modifier.fillMaxWidth(), CallIcons.Home)
    },
)

private fun endedText(call: CallState.Ended): String? = when {
    call.durationSeconds != null -> formatCallDuration(call.durationSeconds)
    else -> when (call.reason) {
        EndReason.HungUp -> null
        EndReason.Declined -> "Повикот е одбиен"
        EndReason.Busy -> "Линијата е зафатена"
        EndReason.NoAnswer -> "Нема одговор"
        EndReason.ConnectionLost -> "Нема врска. Проверете го интернетот."
        EndReason.Failed -> "Повикот не успеа. Обидете се пак."
    }
}

// ───────────────────────── Заеднички делови ─────────────────────────

@Composable
private fun CallLayout(
    info: @Composable ColumnScope.() -> Unit,
    actions: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = FinkiDimens.Space5)
            .padding(bottom = FinkiDimens.Space5),
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = FinkiDimens.Space4),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    content = info,
                )
            }
            actions()
        }
    }
}

@Composable
private fun PeerInfo(
    initials: String,
    title: String,
    subtitle: String,
    status: String?,
    ringsActive: Boolean = true,
    announceStatus: Boolean = true,
) {
    CallAvatar(initials, ringsActive)
    Spacer(Modifier.height(28.dp))
    Text(
        title,
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.semantics { heading() },
    )
    Spacer(Modifier.height(FinkiDimens.Space2))
    Text(
        subtitle,
        style = MaterialTheme.typography.bodyLarge,
        color = FinkiTheme.extra.inkMuted,
        textAlign = TextAlign.Center,
    )
    if (status != null) {
        Spacer(Modifier.height(FinkiDimens.Space4))
        Text(
            status,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            // Тајмерот не се најавува секоја секунда.
            modifier = if (announceStatus) {
                Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            } else {
                Modifier
            },
        )
    }
}

@Composable
private fun CallAvatar(initials: String, ringsActive: Boolean) {
    val extra = FinkiTheme.extra
    Box(
        Modifier
            .size(232.dp)
            .border(17.5.dp, if (ringsActive) FinkiPalette.Blue else extra.divider, CircleShape)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(169.dp).border(6.5.dp, if (ringsActive) FinkiPalette.Steel else extra.border, CircleShape))
        Box(
            Modifier.size(134.dp).background(extra.statusOkBg, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            // Кругот е со фиксна големина, па буквите не растат со системскиот фонт.
            val size = with(LocalDensity.current) { 48.dp.toSp() }
            Text(
                initials,
                style = MaterialTheme.typography.displaySmall.copy(fontSize = size, lineHeight = size),
                color = extra.statusOk,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun HangUpButton(onClick: () -> Unit) =
    FinkiSosButton("Прекини", onClick, Modifier.fillMaxWidth(), CallIcons.HangUp)

@Composable
private fun CallControls(
    call: CallState.Active,
    onToggleMic: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleVideo: () -> Unit,
    localVideoOn: Boolean = call.localVideo != null,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space2)) {
        ControlTile(
            "Микрофон", if (call.micOn) CallIcons.Mic else CallIcons.MicOff, call.micOn,
            if (call.micOn) "Вклучен" else "Исклучен", onToggleMic,
        )
        ControlTile(
            "Звучник", CallIcons.Speaker, call.speakerOn,
            if (call.speakerOn) "Вклучен" else "Исклучен", onToggleSpeaker,
        )
        if (localVideoOn) {
            ControlTile("Само звук", CallIcons.Phone, false, null, onToggleVideo)
        } else {
            ControlTile("Видео", CallIcons.Video, false, null, onToggleVideo)
        }
    }
}

@Composable
private fun RowScope.ControlTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    state: String?,
    onClick: () -> Unit,
) {
    val extra = FinkiTheme.extra
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .semantics { if (state != null) stateDescription = state },
        shape = RoundedCornerShape(FinkiDimens.RadiusLg),
        color = if (selected) extra.statusOkBg else colors.surfaceContainerLow,
        contentColor = if (selected) extra.statusOk else extra.link,
        border = BorderStroke(1.5.dp, if (selected) colors.primary else extra.border),
    ) {
        Column(
            Modifier.heightIn(min = 96.dp).padding(horizontal = 6.dp, vertical = FinkiDimens.Space3),
            verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space2, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 16.sp),
            )
        }
    }
}

// ───────────────────────── Прегледи (Android Studio) ─────────────────────────

private val previewPeer = CallPeer("1", "Ана Петрова", "Негувател")

@Preview(name = "11 · Дозвола", widthDp = 390, heightDp = 844)
@Composable
private fun PermissionPreview() = FinkiTheme(darkTheme = false) {
    PermissionPanel(PermissionPrompt(CallPermission.Microphone), previewPeer, {}, {}) {
        PromptBackground(CallState.Outgoing(previewPeer), 0)
    }
}

@Preview(name = "11 · Повикување", widthDp = 390, heightDp = 844)
@Composable
private fun OutgoingPreview() = FinkiTheme(darkTheme = false) { OutgoingCallScreen(previewPeer) {} }

@Preview(name = "12 · Дојдовен повик", widthDp = 390, heightDp = 844)
@Composable
private fun IncomingPreview() = FinkiTheme(darkTheme = false) { IncomingCallScreen(previewPeer, {}, {}) }

@Preview(name = "13 · Разговор", widthDp = 390, heightDp = 844)
@Composable
private fun VoicePreview() = FinkiTheme(darkTheme = false) {
    VoiceCallScreen(CallState.Active(previewPeer, connectedAt = 0), 134, {}, {}, {}, {})
}

@Preview(name = "14 · Слаб интернет", widthDp = 390, heightDp = 844)
@Composable
private fun ReconnectingPreview() = FinkiTheme(darkTheme = false) {
    VoiceCallScreen(CallState.Active(previewPeer, connectedAt = 0, reconnecting = true), 134, {}, {}, {}, {})
}

@Preview(name = "15 · Видео", widthDp = 390, heightDp = 844)
@Composable
private fun VideoPreview() = FinkiTheme(darkTheme = true) {
    VideoCallScreen(CallState.Active(previewPeer, connectedAt = 0), 134, null, {}, {}, {}, {}, localVideoOn = true)
}

@Preview(name = "16 · Крај", widthDp = 390, heightDp = 844)
@Composable
private fun EndedPreview() = FinkiTheme(darkTheme = false) {
    CallEndedScreen(CallState.Ended(previewPeer, EndReason.HungUp, 134), {}, {}, {})
}
