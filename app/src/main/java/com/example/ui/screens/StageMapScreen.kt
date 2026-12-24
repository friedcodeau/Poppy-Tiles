package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.ToyCatalog
import com.example.data.local.StageProgressEntity
import com.example.model.SongGenre
import com.example.model.StageDefinition
import com.example.ui.components.SurpriseEggArtwork
import com.example.ui.components.ToyCharacterArtwork
import com.example.ui.theme.CandyBerry
import com.example.ui.theme.GrapeSpark
import com.example.ui.theme.MintPop
import com.example.ui.theme.SunnyMarigold
import com.example.viewmodel.AppProgressUiState

@Composable
fun StageMapScreen(
    uiState: AppProgressUiState,
    onSelectStage: (Int) -> Unit,
    onOpenToyBox: () -> Unit,
    onToggleSound: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "play_cta_pulse")
    val ctaScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cta_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item(key = "hero_header") {
                StageMapHeroHeader(
                    uiState = uiState,
                    ctaScale = ctaScale,
                    onPlayNext = { onSelectStage(uiState.nextPlayableStage) },
                    onOpenToyBox = onOpenToyBox,
                    onToggleSound = onToggleSound
                )
            }

            item(key = "path_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }

            items(
                items = uiState.stages,
                key = { it.stageNumber }
            ) { stage ->
                val progress = uiState.stageProgress[stage.stageNumber]
                val isUnlocked = uiState.isStageUnlocked(stage.stageNumber)
                val isHatched = uiState.isToyCollected(stage.rewardToyId)
                val isNextFocus = stage.stageNumber == uiState.nextPlayableStage

                StageCard(
                    stage = stage,
                    progress = progress,
                    isUnlocked = isUnlocked,
                    isHatched = isHatched,
                    isNextFocus = isNextFocus,
                    onClick = { if (isUnlocked) onSelectStage(stage.stageNumber) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp)
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun StageMapHeroHeader(
    uiState: AppProgressUiState,
    ctaScale: Float,
    onPlayNext: () -> Unit,
    onOpenToyBox: () -> Unit,
    onToggleSound: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(292.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_stage_map_1798085638273),
            contentDescription = stringResource(R.string.hero_banner_description),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
        )

        // Soft bottom fade for crisp text contrast over bright pastel sky
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x552D1E3E),
                            Color(0x182D1E3E),
                            Color(0x882D1E3E)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: App title + Toy Box + Sound Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White.copy(alpha = 0.92f),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = CandyBerry,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF2D1E3E)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onOpenToyBox,
                        shape = RoundedCornerShape(24.dp),
                        color = SunnyMarigold,
                        shadowElevation = 5.dp,
                        modifier = Modifier.testTag("open_toy_box_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = stringResource(R.string.toy_box_label),
                                tint = Color(0xFF2D1E3E),
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = stringResource(
                                    R.string.toy_count_format,
                                    uiState.collectedCount,
                                    uiState.totalToys
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF2D1E3E)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.92f),
                        shadowElevation = 4.dp
                    ) {
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("sound_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.soundEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = stringResource(
                                    if (uiState.soundEnabled) {
                                        R.string.sound_on_description
                                    } else {
                                        R.string.sound_off_description
                                    }
                                ),
                                tint = if (uiState.soundEnabled) GrapeSpark else Color(0xFF8A7A9E),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // Headline + Big Toddler-Friendly Play CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.stage_map_headline),
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.stage_map_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onPlayNext,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CandyBerry,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .scale(ctaScale)
                        .height(60.dp)
                        .fillMaxWidth(0.78f)
                        .testTag("play_next_stage_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (uiState.allStagesCompleted) {
                            stringResource(R.string.play_all_complete_cta)
                        } else {
                            stringResource(R.string.play_next_stage_cta, uiState.nextPlayableStage)
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun StageCard(
    stage: StageDefinition,
    progress: StageProgressEntity?,
    isUnlocked: Boolean,
    isHatched: Boolean,
    isNextFocus: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rewardToy = ToyCatalog.byId(stage.rewardToyId)
    val borderStroke = when {
        isNextFocus -> BorderStroke(3.dp, stage.themePrimary)
        isUnlocked -> BorderStroke(1.5.dp, stage.themePrimary.copy(alpha = 0.35f))
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    }

    Card(
        onClick = onClick,
        enabled = isUnlocked,
        shape = RoundedCornerShape(26.dp),
        border = borderStroke,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.68f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isNextFocus) 7.dp else 3.dp,
            disabledElevation = 0.dp
        ),
        modifier = modifier.testTag("stage_card_${stage.stageNumber}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
                .alpha(if (isUnlocked) 1f else 0.72f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Stage Number Medallion
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (isUnlocked) {
                            Brush.linearGradient(listOf(stage.themePrimary, stage.themeSecondary))
                        } else {
                            Brush.linearGradient(listOf(Color(0xFFC9BDD8), Color(0xFFB3A5C7)))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isUnlocked) {
                    Text(
                        text = stage.stageNumber.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = stringResource(
                            R.string.stage_locked_hint,
                            (stage.stageNumber - 1).coerceAtLeast(1)
                        ),
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Song title, subtitle, genre + lane badges & stars
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stage.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isUnlocked) {
                        stage.songSubtitle
                    } else {
                        stringResource(R.string.stage_locked_hint, stage.stageNumber - 1)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StageTagPill(
                        text = stringResource(
                            if (stage.genre == SongGenre.KPOP) R.string.genre_kpop else R.string.genre_nursery
                        ),
                        containerColor = if (stage.genre == SongGenre.KPOP) {
                            GrapeSpark.copy(alpha = 0.14f)
                        } else {
                            MintPop.copy(alpha = 0.16f)
                        },
                        contentColor = if (stage.genre == SongGenre.KPOP) GrapeSpark else Color(0xFF0A8F6E)
                    )
                    StageTagPill(
                        text = stringResource(R.string.lanes_count_badge, stage.laneCount),
                        containerColor = stage.themePrimary.copy(alpha = 0.14f),
                        contentColor = stage.themePrimary
                    )
                }

                if (progress?.isCompleted == true) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        repeat(3) { starIdx ->
                            val earned = starIdx < progress.starsEarned
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (earned) SunnyMarigold else Color(0xFFE0D4EE),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (isHatched) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = CandyBerry,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = rewardToy.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = CandyBerry,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right side: Hatched Toy preview OR Stage's Surprise Egg preview
            Box(
                modifier = Modifier.size(66.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isHatched) {
                    ToyCharacterArtwork(
                        toy = rewardToy,
                        animateIdle = false,
                        modifier = Modifier.size(64.dp)
                    )
                } else {
                    SurpriseEggArtwork(
                        eggStyle = stage.eggStyle,
                        crackStage = 0,
                        isSilhouette = !isUnlocked,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StageTagPill(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
