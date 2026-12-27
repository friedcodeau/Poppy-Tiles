package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.SpeedTier
import com.example.ui.components.SurpriseEggArtwork
import com.example.ui.components.drawMiniHeart
import com.example.ui.components.drawStarShape
import com.example.ui.theme.CandyBerry
import com.example.ui.theme.GrapeSpark
import com.example.ui.theme.LaneColors
import com.example.ui.theme.MintPop
import com.example.ui.theme.SkyBubble
import com.example.ui.theme.SunnyMarigold
import com.example.viewmodel.ActiveTile
import com.example.viewmodel.GameBoardState
import com.example.viewmodel.GameHudState
import com.example.viewmodel.GamePhase
import com.example.viewmodel.GameSessionViewModel
import com.example.viewmodel.TileState
import kotlinx.coroutines.delay

@Composable
fun PianoGameScreen(
    viewModel: GameSessionViewModel,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onStageCleared: (stageNumber: Int, notesHit: Int, totalNotes: Int) -> Unit,
    onExitToMap: () -> Unit
) {
    // Only low-frequency HUD state is collected here—60-120fps tile motion stays inside Canvas draw phase
    val hudState by viewModel.hudState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopMusicOnExit()
        }
    }

    BackHandler {
        when (hudState.phase) {
            GamePhase.PLAYING, GamePhase.COUNTDOWN -> viewModel.pause()
            GamePhase.PAUSED -> viewModel.resume()
            GamePhase.MISSED_TILE, GamePhase.READY, GamePhase.STAGE_CLEAR -> {
                viewModel.stopMusicOnExit()
                onExitToMap()
            }
        }
    }

    LaunchedEffect(hudState.phase) {
        if (hudState.phase == GamePhase.PLAYING || hudState.phase == GamePhase.STAGE_CLEAR) {
            var lastFrameNs = 0L
            while (true) {
                val frameNs = withFrameNanos { it }
                if (lastFrameNs != 0L) {
                    val dtSec = (frameNs - lastFrameNs) / 1_000_000_000f
                    viewModel.stepFrame(dtSec)
                }
                lastFrameNs = frameNs
            }
        }
    }

    var navigatedToEgg by remember(hudState.stage.stageNumber) { mutableStateOf(false) }
    val triggerEggTransition: () -> Unit = {
        if (!navigatedToEgg) {
            navigatedToEgg = true
            onStageCleared(
                hudState.stage.stageNumber,
                hudState.notesHit,
                hudState.totalNotes
            )
        }
    }

    LaunchedEffect(hudState.phase) {
        if (hudState.phase == GamePhase.STAGE_CLEAR) {
            delay(1450L)
            triggerEggTransition()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF6FC),
                        Color(0xFFF6F2FF),
                        Color(0xFFFFFAF0)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.Center)
        ) {
            GameTopHud(
                hudState = hudState,
                soundEnabled = soundEnabled,
                onPause = {
                    when (hudState.phase) {
                        GamePhase.PLAYING, GamePhase.COUNTDOWN -> viewModel.pause()
                        else -> {
                            viewModel.stopMusicOnExit()
                            onExitToMap()
                        }
                    }
                },
                onToggleSound = onToggleSound
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                val boardDescription = stringResource(
                    R.string.game_board_accessibility_description,
                    hudState.stage.stageNumber,
                    hudState.stage.title,
                    hudState.stage.laneCount
                )
                val boardStateDesc = stringResource(
                    R.string.game_board_state_format,
                    hudState.notesHit,
                    hudState.totalNotes
                )

                PianoLanesCanvas(
                    laneCount = hudState.stage.laneCount,
                    boardState = viewModel.boardState,
                    onLaneTapped = viewModel::onLaneTapped,
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics {
                            contentDescription = boardDescription
                            stateDescription = boardStateDesc
                        }
                        .testTag("piano_game_board")
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = hudState.phase == GamePhase.READY,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 24.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = CandyBerry,
                        shadowElevation = 8.dp
                    ) {
                        Text(
                            text = stringResource(R.string.game_tap_to_start),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                        )
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = hudState.showNewLaneBanner &&
                        hudState.phase != GamePhase.STAGE_CLEAR &&
                        hudState.phase != GamePhase.MISSED_TILE,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = if (hudState.phase == GamePhase.READY) 86.dp else 18.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MintPop,
                        shadowElevation = 6.dp
                    ) {
                        Text(
                            text = stringResource(R.string.game_new_lane_unlocked),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = hudState.phase == GamePhase.COUNTDOWN && hudState.countdownNumber > 0,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            CountdownOverlay(countdownNumber = hudState.countdownNumber)
        }

        AnimatedVisibility(
            visible = hudState.phase == GamePhase.MISSED_TILE,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            MissedTileOverlay(
                onContinue = viewModel::continueAfterMiss,
                onRetry = viewModel::restart,
                onExit = {
                    viewModel.stopMusicOnExit()
                    onExitToMap()
                }
            )
        }

        AnimatedVisibility(
            visible = hudState.phase == GamePhase.PAUSED,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            PauseOverlay(
                stageTitle = hudState.stage.title,
                onResume = viewModel::resume,
                onRestart = viewModel::restart,
                onExit = {
                    viewModel.stopMusicOnExit()
                    onExitToMap()
                }
            )
        }

        AnimatedVisibility(
            visible = hudState.phase == GamePhase.STAGE_CLEAR,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            StageClearOverlay(
                hudState = hudState,
                onContinueNow = triggerEggTransition
            )
        }
    }
}

@Composable
private fun GameTopHud(
    hudState: GameHudState,
    soundEnabled: Boolean,
    onPause: () -> Unit,
    onToggleSound: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        shadowElevation = 4.dp,
        shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    IconButton(
                        onClick = onPause,
                        modifier = Modifier.testTag("pause_game_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = stringResource(R.string.pause_button_description),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${hudState.stage.stageNumber}. ${hudState.stage.title}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    SpeedTierBadge(speedTier = hudState.speedTier)
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("game_sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = stringResource(
                                if (soundEnabled) R.string.sound_on_description else R.string.sound_off_description
                            ),
                            tint = if (soundEnabled) GrapeSpark else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFEEE6FA))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(hudState.progressFraction.coerceIn(0.04f, 1f))
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFFF5A8E),
                                        Color(0xFFFFB703),
                                        Color(0xFF18C99E),
                                        Color(0xFF42A5FF)
                                    )
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                SurpriseEggArtwork(
                    eggStyle = hudState.stage.eggStyle,
                    crackStage = 0,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun SpeedTierBadge(speedTier: SpeedTier) {
    val (labelRes, color, icon) = when (speedTier) {
        SpeedTier.SLOW -> Triple(R.string.game_speed_slow, MintPop, Icons.Rounded.Spa)
        SpeedTier.MEDIUM -> Triple(R.string.game_speed_medium, SunnyMarigold, Icons.Rounded.MusicNote)
        SpeedTier.FAST -> Triple(R.string.game_speed_fast, CandyBerry, Icons.Rounded.Bolt)
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.16f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }
    }
}

@Composable
private fun PianoLanesCanvas(
    laneCount: Int,
    boardState: GameBoardState,
    onLaneTapped: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.pointerInput(laneCount) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    if (event.type == PointerEventType.Press) {
                        val width = size.width.toFloat().coerceAtLeast(1f)
                        event.changes.forEach { change ->
                            if (change.pressed && !change.previousPressed) {
                                val laneIndex = ((change.position.x / width) * laneCount)
                                    .toInt()
                                    .coerceIn(0, laneCount - 1)
                                onLaneTapped(laneIndex)
                                change.consume()
                            }
                        }
                    }
                }
            }
        }
    ) {
        // Subscribe strictly during DrawScope so 60-120fps ticks never recompose parent Composables!
        @Suppress("UNUSED_VARIABLE")
        val tick = boardState.frameVersion

        val w = size.width
        val h = size.height
        val laneW = w / laneCount
        val footerHeight = h * 0.11f

        for (lane in 0 until laneCount) {
            val (baseColor, deepColor) = LaneColors[lane % LaneColors.size]
            val laneLeft = lane * laneW
            val tintAlpha = if (lane % 2 == 0) 0.06f else 0.11f
            drawRect(
                color = baseColor.copy(alpha = tintAlpha),
                topLeft = Offset(laneLeft, 0f),
                size = Size(laneW, h)
            )

            if (boardState.missedTileLane == lane) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x00FF5A8E),
                            Color(0x40FF5A8E)
                        )
                    ),
                    topLeft = Offset(laneLeft, 0f),
                    size = Size(laneW, h)
                )
            }

            val flash = if (lane < boardState.laneFlashAlpha.size) boardState.laneFlashAlpha[lane] else 0f
            if (flash > 0.01f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            baseColor.copy(alpha = flash * 0.12f),
                            baseColor.copy(alpha = flash * 0.36f)
                        )
                    ),
                    topLeft = Offset(laneLeft, 0f),
                    size = Size(laneW, h)
                )
            }

            if (lane > 0) {
                drawLine(
                    color = Color(0x28432A5C),
                    start = Offset(laneLeft, 0f),
                    end = Offset(laneLeft, h),
                    strokeWidth = 3f
                )
            }

            val padMargin = laneW * 0.07f
            val padTop = h - footerHeight
            drawRoundRect(
                color = deepColor.copy(alpha = 0.25f),
                topLeft = Offset(laneLeft + padMargin, padTop + 6f),
                size = Size(laneW - padMargin * 2f, footerHeight - 12f),
                cornerRadius = CornerRadius(22f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.90f),
                topLeft = Offset(laneLeft + padMargin, padTop),
                size = Size(laneW - padMargin * 2f, footerHeight - 14f),
                cornerRadius = CornerRadius(22f)
            )
            drawRoundRect(
                color = baseColor.copy(alpha = 0.72f),
                topLeft = Offset(laneLeft + padMargin, padTop),
                size = Size(laneW - padMargin * 2f, footerHeight - 14f),
                cornerRadius = CornerRadius(22f),
                style = Stroke(width = 4f)
            )

            val keyCenter = Offset(laneLeft + laneW * 0.5f, padTop + (footerHeight - 14f) * 0.5f)
            drawLaneEmblem(lane, keyCenter, (footerHeight * 0.22f).coerceAtMost(24f), baseColor)
        }

        drawLine(
            color = Color(0x45FF4F8B),
            start = Offset(0f, h - footerHeight - 14f),
            end = Offset(w, h - footerHeight - 14f),
            strokeWidth = 4f
        )

        for (i in boardState.tiles.indices) {
            drawCandyPianoTile(boardState.tiles[i], laneW, h)
        }

        for (i in boardState.particles.indices) {
            val p = boardState.particles[i]
            val px = p.x * w
            val py = p.y * h
            val col = p.color.copy(alpha = p.life.coerceIn(0f, 1f))
            if (p.isStar) {
                drawStarShape(Offset(px, py), p.size * p.life, col)
            } else {
                drawMiniHeart(Offset(px, py), p.size * p.life * 0.9f, col)
            }
        }
    }
}

private fun DrawScope.drawCandyPianoTile(tile: ActiveTile, laneW: Float, boardH: Float) {
    val (baseColor, deepColor) = LaneColors[tile.lane % LaneColors.size]
    val padX = laneW * 0.08f
    val tileW = laneW - padX * 2f
    val tileH = tile.height * boardH
    val left = tile.lane * laneW + padX
    val top = tile.y * boardH

    val alpha = when (tile.state) {
        TileState.HIT -> (1f - tile.fadeProgress).coerceIn(0f, 1f)
        else -> 1f
    }
    val expand = if (tile.state == TileState.HIT) tile.fadeProgress * 18f else 0f

    if (tile.state == TileState.MISSED) {
        drawRoundRect(
            color = Color(0xCCFFD166),
            topLeft = Offset(left - 10f, top - 10f),
            size = Size(tileW + 20f, tileH + 20f),
            cornerRadius = CornerRadius(34f)
        )
    }

    drawRoundRect(
        color = deepColor.copy(alpha = alpha),
        topLeft = Offset(left - expand * 0.5f, top + 9f - expand * 0.5f),
        size = Size(tileW + expand, tileH + expand),
        cornerRadius = CornerRadius(28f)
    )

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                baseColor.copy(alpha = alpha),
                deepColor.copy(alpha = alpha * 0.92f)
            ),
            startY = top,
            endY = top + tileH
        ),
        topLeft = Offset(left - expand * 0.5f, top - expand * 0.5f),
        size = Size(tileW + expand, tileH + expand),
        cornerRadius = CornerRadius(28f)
    )

    drawRoundRect(
        color = Color.White.copy(alpha = 0.34f * alpha),
        topLeft = Offset(left + tileW * 0.12f, top + 10f),
        size = Size(tileW * 0.76f, tileH * 0.22f),
        cornerRadius = CornerRadius(18f)
    )

    drawRoundRect(
        color = Color.White.copy(alpha = 0.85f * alpha),
        topLeft = Offset(left - expand * 0.5f, top - expand * 0.5f),
        size = Size(tileW + expand, tileH + expand),
        cornerRadius = CornerRadius(28f),
        style = Stroke(width = 4f)
    )

    val cx = left + tileW * 0.5f
    val cy = top + tileH * 0.54f
    val eyeDx = tileW * 0.17f
    val eyeR = (tileW * 0.065f).coerceIn(5f, 11f)
    val faceInk = Color(0xFF2D1E3E).copy(alpha = alpha)

    drawCircle(faceInk, eyeR, Offset(cx - eyeDx, cy - tileH * 0.06f))
    drawCircle(faceInk, eyeR, Offset(cx + eyeDx, cy - tileH * 0.06f))
    drawCircle(Color.White.copy(alpha = alpha), eyeR * 0.42f, Offset(cx - eyeDx - eyeR * 0.25f, cy - tileH * 0.06f - eyeR * 0.25f))
    drawCircle(Color.White.copy(alpha = alpha), eyeR * 0.42f, Offset(cx + eyeDx - eyeR * 0.25f, cy - tileH * 0.06f - eyeR * 0.25f))

    drawCircle(Color.White.copy(alpha = 0.42f * alpha), eyeR * 1.1f, Offset(cx - eyeDx * 1.45f, cy + tileH * 0.04f))
    drawCircle(Color.White.copy(alpha = 0.42f * alpha), eyeR * 1.1f, Offset(cx + eyeDx * 1.45f, cy + tileH * 0.04f))
    if (tile.state == TileState.MISSED) {
        drawCircle(faceInk, eyeR * 0.78f, Offset(cx, cy + tileH * 0.07f), style = Stroke(width = 4.5f))
    } else {
        drawArc(
            color = faceInk,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - eyeDx * 0.65f, cy - tileH * 0.01f),
            size = Size(eyeDx * 1.3f, tileH * 0.16f),
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawLaneEmblem(lane: Int, center: Offset, radius: Float, color: Color) {
    when (lane % 4) {
        0 -> drawStarShape(center, radius, color)
        1 -> drawMiniHeart(center, radius * 0.95f, color)
        2 -> drawCircle(color, radius * 0.72f, center)
        else -> {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(center.x, center.y - radius)
                lineTo(center.x + radius * 0.85f, center.y)
                lineTo(center.x, center.y + radius)
                lineTo(center.x - radius * 0.85f, center.y)
                close()
            }
            drawPath(path, color)
        }
    }
}

@Composable
private fun MissedTileOverlay(
    onContinue: () -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x882D1E3E)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(34.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .widthIn(max = 390.dp)
                .testTag("missed_tile_modal")
        ) {
            Column(
                modifier = Modifier.padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SunnyMarigold.copy(alpha = 0.22f),
                    modifier = Modifier.size(66.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = CandyBerry,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.game_missed_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = CandyBerry,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.game_missed_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintPop),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("missed_continue_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.game_missed_continue_cta),
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SunnyMarigold,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("missed_retry_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.game_missed_retry_cta),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                OutlinedButton(
                    onClick = onExit,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("missed_exit_button")
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.game_exit_cta),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun CountdownOverlay(countdownNumber: Int) {
    val badgeColor = when (countdownNumber) {
        3 -> SunnyMarigold
        2 -> SkyBubble
        else -> CandyBerry
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x522D1E3E))
            .testTag("countdown_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shadowElevation = 6.dp
            ) {
                Text(
                    text = stringResource(R.string.game_countdown_ready),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                )
            }

            AnimatedContent(
                targetState = countdownNumber,
                transitionSpec = {
                    (scaleIn(
                        initialScale = 0.45f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) + fadeIn()) togetherWith (scaleOut(targetScale = 1.35f) + fadeOut())
                },
                label = "countdown_number"
            ) { num ->
                Surface(
                    shape = CircleShape,
                    color = badgeColor,
                    shadowElevation = 14.dp,
                    modifier = Modifier.size(136.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = num.toString(),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 68.sp),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PauseOverlay(
    stageTitle: String,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x882D1E3E)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .widthIn(max = 380.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.game_pause_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stageTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = onResume,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintPop),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("pause_resume_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.game_resume_cta), style = MaterialTheme.typography.titleMedium)
                }

                Button(
                    onClick = onRestart,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SunnyMarigold,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("pause_restart_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.game_restart_cta), style = MaterialTheme.typography.titleMedium)
                }

                OutlinedButton(
                    onClick = onExit,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("pause_exit_button")
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.game_exit_cta), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun StageClearOverlay(
    hudState: GameHudState,
    onContinueNow: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x662D1E3E)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            onClick = onContinueNow,
            shape = RoundedCornerShape(34.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .widthIn(max = 380.dp)
                .testTag("stage_clear_card")
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { starIndex ->
                        val earned = starIndex < hudState.earnedStars
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (earned) SunnyMarigold else Color(0xFFE0D4EE),
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.game_stage_clear_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = CandyBerry,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.game_stage_clear_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                SurpriseEggArtwork(
                    eggStyle = hudState.stage.eggStyle,
                    crackStage = 0,
                    modifier = Modifier.size(100.dp)
                )
            }
        }
    }
}
