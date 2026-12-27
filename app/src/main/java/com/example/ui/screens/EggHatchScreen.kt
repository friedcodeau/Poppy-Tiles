package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SoundController
import com.example.data.catalog.StageCatalog
import com.example.data.catalog.ToyCatalog
import com.example.model.ToyCategory
import com.example.ui.components.HatchedShellHalves
import com.example.ui.components.SurpriseEggArtwork
import com.example.ui.components.ToyCharacterArtwork
import com.example.ui.components.drawMiniHeart
import com.example.ui.components.drawStarShape
import com.example.ui.theme.CandyBerry
import com.example.ui.theme.GrapeSpark
import com.example.ui.theme.MintPop
import com.example.ui.theme.SunnyMarigold
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun EggHatchScreen(
    stageNumber: Int,
    alreadyCollectedInitial: Boolean,
    soundEngine: SoundController,
    onEggHatched: (stageNumber: Int, onResult: (Boolean) -> Unit) -> Unit,
    onPlayToyJingle: () -> Unit,
    onPlayNextStage: (Int) -> Unit,
    onReplayStage: () -> Unit,
    onOpenToyBox: () -> Unit,
    onBackToMap: () -> Unit
) {
    BackHandler { onBackToMap() }

    val stage = remember(stageNumber) { StageCatalog.byNumber(stageNumber) }
    val toy = remember(stageNumber) { ToyCatalog.byStage(stageNumber) }
    val hasNextStage = stageNumber < StageCatalog.stages.size
    val scope = rememberCoroutineScope()

    var crackStage by remember { mutableIntStateOf(0) } // 0, 1, 2 = cracking, 3 = hatched!
    var isNewlyHatched by remember { mutableStateOf(!alreadyCollectedInitial) }

    val wobbleAnim = remember { Animatable(0f) }
    val eggSquashAnim = remember { Animatable(1f) }
    val toyDanceAnim = remember { Animatable(0f) }
    val confettiAnim = remember { Animatable(0f) }

    val shellSeparation by animateFloatAsState(
        targetValue = if (crackStage >= 3) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "shell_sep"
    )
    val toyRevealScale by animateFloatAsState(
        targetValue = if (crackStage >= 3) 1f else 0.15f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "toy_scale"
    )

    val idlePulse = rememberInfiniteTransition(label = "egg_pulse")
    val tapRingScale by idlePulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_scale"
    )

    LaunchedEffect(crackStage) {
        if (crackStage == 3) {
            confettiAnim.snapTo(0f)
            confettiAnim.animateTo(1f, animationSpec = tween(1400))
        }
    }

    val handleEggTap = {
        if (crackStage < 3) {
            val next = crackStage + 1
            crackStage = next
            soundEngine.playEggCrack(next)
            scope.launch {
                eggSquashAnim.snapTo(0.84f)
                eggSquashAnim.animateTo(
                    1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy)
                )
            }
            scope.launch {
                val direction = if (next % 2 == 1) 1f else -1f
                wobbleAnim.snapTo(direction * 14f)
                wobbleAnim.animateTo(
                    0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioHighBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            if (next == 3) {
                onEggHatched(stageNumber) { wasNew ->
                    isNewlyHatched = wasNew
                }
            }
        }
    }

    val handleToyDanceTap: () -> Unit = {
        onPlayToyJingle()
        scope.launch {
            toyDanceAnim.snapTo(1f)
            toyDanceAnim.animateTo(
                0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Dreamy pastel K-pop concert spotlight backdrop
        Image(
            painter = painterResource(id = R.drawable.img_egg_hatch_stage_1798085639263),
            contentDescription = stringResource(R.string.egg_spotlight_description),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle scrim for readable typography at top & bottom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x662D1E3E),
                            Color(0x142D1E3E),
                            Color(0x702D1E3E)
                        )
                    )
                )
        )

        // Confetti burst layer when hatched
        if (crackStage >= 3) {
            HatchConfettiBurst(
                progress = confettiAnim.value,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Stage Banner
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 520.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (crackStage >= 3) SunnyMarigold else Color.White.copy(alpha = 0.92f),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = when {
                            crackStage < 3 -> stage.eggStyle.eggName
                            isNewlyHatched -> stringResource(R.string.egg_hatched_banner)
                            else -> stringResource(R.string.egg_rehatched_banner)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF2D1E3E),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (crackStage < 3) {
                    Text(
                        text = stringResource(
                            when (crackStage) {
                                0 -> R.string.egg_tap_prompt_0
                                1 -> R.string.egg_tap_prompt_1
                                else -> R.string.egg_tap_prompt_2
                            }
                        ),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3 Tap Progress Dots
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(3) { idx ->
                            val filled = idx < crackStage
                            Box(
                                modifier = Modifier
                                    .size(if (filled) 18.dp else 14.dp)
                                    .background(
                                        color = if (filled) SunnyMarigold else Color.White.copy(alpha = 0.55f),
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }

            // Center Spotlight Area: Interactive Egg -> Hatched Surprise Toy!
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (crackStage < 3) {
                    val eggDesc = stringResource(R.string.egg_interactive_description)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(270.dp)
                            .semantics { contentDescription = eggDesc }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Button,
                                onClick = handleEggTap
                            )
                            .testTag("crack_egg_button")
                    ) {
                        // Pulsing tap invitation aura
                        Box(
                            modifier = Modifier
                                .size(230.dp)
                                .scale(tapRingScale)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0x66FFF59D),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        )

                        SurpriseEggArtwork(
                            eggStyle = stage.eggStyle,
                            crackStage = crackStage,
                            modifier = Modifier
                                .size(230.dp)
                                .graphicsLayer {
                                    rotationZ = wobbleAnim.value
                                    scaleX = eggSquashAnim.value
                                    scaleY = eggSquashAnim.value
                                }
                        )
                    }
                } else {
                    // Popped shell halves + springing Surprise Toy!
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(300.dp)
                    ) {
                        HatchedShellHalves(
                            eggStyle = stage.eggStyle,
                            separationProgress = shellSeparation,
                            modifier = Modifier.size(260.dp)
                        )

                        val toyDesc = stringResource(R.string.egg_revealed_toy_description, toy.name)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(250.dp)
                                .scale(toyRevealScale)
                                .semantics { contentDescription = toyDesc }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Button,
                                    onClick = handleToyDanceTap
                                )
                                .testTag("revealed_toy_button")
                        ) {
                            ToyCharacterArtwork(
                                toy = toy,
                                dancePhase = toyDanceAnim.value,
                                modifier = Modifier.size(230.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Toy Reveal Card & Navigation CTAs
            AnimatedVisibility(
                visible = crackStage >= 3,
                enter = fadeIn() + scaleIn(),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color.White.copy(alpha = 0.96f),
                    shadowElevation = 10.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Category Pill (K-Pop Star vs Cute Animal)
                        val isKpop = toy.category == ToyCategory.KPOP_STAR
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isKpop) GrapeSpark.copy(alpha = 0.16f) else MintPop.copy(alpha = 0.18f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isKpop) Icons.Rounded.AutoAwesome else Icons.Rounded.Pets,
                                    contentDescription = null,
                                    tint = if (isKpop) GrapeSpark else Color(0xFF0A8F6E),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(
                                        if (isKpop) R.string.toy_category_kpop else R.string.toy_category_animal
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isKpop) GrapeSpark else Color(0xFF0A8F6E)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = toy.name,
                            style = MaterialTheme.typography.displaySmall,
                            color = Color(0xFF2D1E3E),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = toy.tagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6B5880),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.egg_tap_toy_hint),
                            style = MaterialTheme.typography.labelMedium,
                            color = CandyBerry
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Primary CTA: Next Stage or Stage Map
                        Button(
                            onClick = {
                                if (hasNextStage) onPlayNextStage(stageNumber + 1) else onBackToMap()
                            },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CandyBerry),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .testTag("egg_next_stage_button")
                        ) {
                            Text(
                                text = if (hasNextStage) {
                                    stringResource(R.string.egg_next_stage_cta, stageNumber + 1)
                                } else {
                                    stringResource(R.string.egg_all_stages_done_cta)
                                },
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = if (hasNextStage) {
                                    Icons.AutoMirrored.Rounded.ArrowForward
                                } else {
                                    Icons.Rounded.Home
                                },
                                contentDescription = null
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Secondary Row: Toy Box & Replay
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenToyBox,
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SunnyMarigold,
                                    contentColor = Color(0xFF2D1E3E)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("egg_toy_box_button")
                            ) {
                                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.egg_visit_toy_box_cta), style = MaterialTheme.typography.labelLarge)
                            }

                            Button(
                                onClick = onReplayStage,
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFEDE4FF),
                                    contentColor = GrapeSpark
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("egg_replay_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.egg_replay_stage_cta), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HatchConfettiBurst(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val colors = listOf(
        Color(0xFFFF4F8B),
        Color(0xFFFFD166),
        Color(0xFF18C99E),
        Color(0xFF42A5FF),
        Color(0xFF9366FF),
        Color.White
    )
    Canvas(modifier = modifier) {
        if (progress <= 0f || progress >= 1f) return@Canvas
        val cx = size.width * 0.5f
        val cy = size.height * 0.44f
        val maxDist = minOf(size.width, size.height) * 0.56f
        val alpha = (1f - progress).coerceIn(0f, 1f)

        for (i in 0 until 24) {
            val angle = (2.0 * PI * i) / 24.0
            val speedFactor = 0.6f + (i % 4) * 0.18f
            val dist = progress * maxDist * speedFactor
            val px = cx + (cos(angle) * dist).toFloat()
            val py = cy + (sin(angle) * dist).toFloat() + progress * progress * size.height * 0.16f
            val col = colors[i % colors.size].copy(alpha = alpha)
            val radius = (14f + (i % 3) * 6f) * (1f - progress * 0.35f)
            if (i % 2 == 0) {
                drawStarShape(Offset(px, py), radius, col)
            } else {
                drawMiniHeart(Offset(px, py), radius, col)
            }
        }
    }
}
