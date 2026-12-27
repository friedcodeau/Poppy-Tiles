package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.catalog.StageCatalog
import com.example.data.catalog.ToyCatalog
import com.example.model.ToyCategory
import com.example.model.ToyDefinition
import com.example.ui.components.SurpriseEggArtwork
import com.example.ui.components.ToyCharacterArtwork
import com.example.ui.theme.CandyBerry
import com.example.ui.theme.GrapeSpark
import com.example.ui.theme.MintPop
import com.example.ui.theme.SunnyMarigold
import com.example.viewmodel.AppProgressUiState
import kotlinx.coroutines.launch

@Composable
fun ToyBoxScreen(
    uiState: AppProgressUiState,
    onBack: () -> Unit,
    onPlayFirstStage: () -> Unit,
    onInteractWithToy: (ToyDefinition) -> Unit
) {
    BackHandler { onBack() }

    var spotlightToy by remember { mutableStateOf<ToyDefinition?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_toy_box_bg_1798085639592),
            contentDescription = stringResource(R.string.toy_box_bg_description),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("toy_box_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back_button_description),
                            tint = Color(0xFF2D1E3E),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.toy_box_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFF2D1E3E)
                    )
                    Text(
                        text = stringResource(R.string.toy_box_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF5D4B73)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SunnyMarigold,
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = stringResource(
                            R.string.toy_count_format,
                            uiState.collectedCount,
                            uiState.totalToys
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF2D1E3E),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            // Adaptive 10-Toy Shelf Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (uiState.collectedCount == 0) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "empty_prompt") {
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = Color.White.copy(alpha = 0.94f),
                            shadowElevation = 5.dp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = stringResource(R.string.toy_box_empty_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CandyBerry,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.toy_box_empty_body),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF5A4570),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onPlayFirstStage,
                                    shape = RoundedCornerShape(22.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CandyBerry),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("toy_box_play_first_button")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.toy_box_play_first_cta),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }

                items(
                    items = ToyCatalog.toys,
                    key = { it.id }
                ) { toy ->
                    val isCollected = uiState.isToyCollected(toy.id)
                    ToyShelfCard(
                        toy = toy,
                        isCollected = isCollected,
                        onClick = {
                            if (isCollected) {
                                onInteractWithToy(toy)
                                spotlightToy = toy
                            }
                        }
                    )
                }
            }
        }

        // Interactive Toy Spotlight Modal
        spotlightToy?.let { selected ->
            ToySpotlightDialog(
                toy = selected,
                onDance = { onInteractWithToy(selected) },
                onDismiss = { spotlightToy = null }
            )
        }
    }
}

@Composable
private fun ToyShelfCard(
    toy: ToyDefinition,
    isCollected: Boolean,
    onClick: () -> Unit
) {
    val stage = remember(toy.stageNumber) { StageCatalog.byNumber(toy.stageNumber) }
    val isKpop = toy.category == ToyCategory.KPOP_STAR

    Card(
        onClick = onClick,
        enabled = isCollected,
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(
            width = if (isCollected) 2.dp else 1.dp,
            color = if (isCollected) toy.primaryColor.copy(alpha = 0.6f) else Color(0xFFD9CBEB)
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.95f),
            disabledContainerColor = Color.White.copy(alpha = 0.72f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isCollected) 6.dp else 1.dp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("toy_card_${toy.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .background(
                        Brush.radialGradient(
                            colors = if (isCollected) {
                                listOf(toy.primaryColor.copy(alpha = 0.24f), Color.Transparent)
                            } else {
                                listOf(Color(0xFFEDE4FF), Color.Transparent)
                            }
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCollected) {
                    ToyCharacterArtwork(
                        toy = toy,
                        animateIdle = true,
                        modifier = Modifier.size(104.dp)
                    )
                } else {
                    SurpriseEggArtwork(
                        eggStyle = stage.eggStyle,
                        isSilhouette = true,
                        modifier = Modifier.size(84.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isCollected) toy.name else stringResource(R.string.toy_locked_stage_label, toy.stageNumber),
                style = MaterialTheme.typography.titleMedium,
                color = if (isCollected) Color(0xFF2D1E3E) else Color(0xFF8A7A9E),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when {
                    !isCollected -> Color(0xFFF0E8FA)
                    isKpop -> GrapeSpark.copy(alpha = 0.14f)
                    else -> MintPop.copy(alpha = 0.16f)
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isKpop) Icons.Rounded.AutoAwesome else Icons.Rounded.Pets,
                        contentDescription = null,
                        tint = when {
                            !isCollected -> Color(0xFF9C8CB0)
                            isKpop -> GrapeSpark
                            else -> Color(0xFF0A8F6E)
                        },
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = stringResource(
                            if (isKpop) R.string.toy_category_kpop else R.string.toy_category_animal
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            !isCollected -> Color(0xFF9C8CB0)
                            isKpop -> GrapeSpark
                            else -> Color(0xFF0A8F6E)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ToySpotlightDialog(
    toy: ToyDefinition,
    onDance: () -> Unit,
    onDismiss: () -> Unit
) {
    val danceAnim = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val triggerDance: () -> Unit = {
        onDance()
        scope.launch {
            danceAnim.snapTo(1f)
            danceAnim.animateTo(
                0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(34.dp),
            color = Color.White,
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val toySpotlightDesc = stringResource(R.string.toy_spotlight_character_description, toy.name)
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(toy.primaryColor.copy(alpha = 0.30f), Color.Transparent)
                            ),
                            shape = CircleShape
                        )
                        .semantics { contentDescription = toySpotlightDesc }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClick = triggerDance
                        )
                        .testTag("spotlight_character_button"),
                    contentAlignment = Alignment.Center
                ) {
                    ToyCharacterArtwork(
                        toy = toy,
                        dancePhase = danceAnim.value,
                        modifier = Modifier.size(196.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = toy.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFF2D1E3E)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = toy.tagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6B5880),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = triggerDance,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CandyBerry),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("spotlight_dance_button")
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.toy_spotlight_dance_cta),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("spotlight_close_button")
                ) {
                    Text(
                        text = stringResource(R.string.toy_spotlight_close_cta),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
