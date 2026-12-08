package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ElementColor
import com.example.model.GameMode
import com.example.model.PlayerState
import com.example.model.TrainerRoster
import com.example.model.UnoCard
import com.example.model.UnoUiState
import com.example.ui.components.ElementalEmblem
import com.example.ui.components.MonUnoCardBack
import com.example.ui.components.MonUnoCardView
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.DialogueBg
import com.example.ui.theme.DialogueInk
import com.example.ui.theme.HpAmber
import com.example.ui.theme.HpGreen
import com.example.ui.theme.HpRed
import com.example.ui.theme.InkLight
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PokeballRed
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumDeep

@Composable
fun BattleScreen(
    uiState: UnoUiState,
    canPassTurn: Boolean,
    onCardTap: (UnoCard) -> Unit,
    onDrawTap: () -> Unit,
    onPassTurn: () -> Unit,
    onWildColorPicked: (ElementColor) -> Unit,
    onUnoTap: () -> Unit,
    onRematch: () -> Unit,
    onNextLeagueStage: () -> Unit,
    onExitToMenu: () -> Unit,
    onOpenRules: () -> Unit,
    onToggleSound: () -> Unit
) {
    BackHandler { onExitToMenu() }

    val human = uiState.humanPlayer
    val rivals = remember(uiState.players) { uiState.players.filter { !it.isHuman } }
    val topCard = uiState.topCard
    val playableIds = remember(topCard?.id, uiState.activeColor, uiState.isHumanTurn, human?.hand) {
        if (uiState.isHumanTurn && topCard != null && human != null) {
            human.hand.filter { it.canPlayOn(topCard, uiState.activeColor) }.map { it.id }.toSet()
        } else {
            emptySet()
        }
    }
    val hasPlayable = playableIds.isNotEmpty()

    Box(modifier = Modifier.fillMaxSize().background(StadiumDeep)) {
        // Stadium Background
        Image(
            painter = painterResource(id = R.drawable.img_arena_bg_1796663912640),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            StadiumDeep.copy(alpha = 0.88f),
                            StadiumDeep.copy(alpha = 0.68f),
                            StadiumDeep.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 620.dp).fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Top Control Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onExitToMenu,
                        modifier = Modifier
                            .size(48.dp)
                            .background(StadiumCard.copy(alpha = 0.85f), CircleShape)
                            .border(1.dp, StadiumBorder, CircleShape)
                            .testTag("battle_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.btn_exit_battle),
                            tint = InkLight
                        )
                    }

                    // Mode & Turn Direction Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StadiumCard.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, StadiumBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.direction == 1) {
                                    Icons.AutoMirrored.Filled.RotateRight
                                } else {
                                    Icons.AutoMirrored.Filled.RotateLeft
                                },
                                contentDescription = null,
                                tint = ChampionGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when (uiState.selectedMode) {
                                    GameMode.LEAGUE_TOURNAMENT -> "LIGA ${uiState.leagueStageIndex + 1}/3"
                                    GameMode.BATTLE_ROYALE_4 -> "MESA DE 4"
                                    GameMode.DUEL_1V1 -> "DUELO 1V1"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = InkLight
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = onOpenRules,
                            modifier = Modifier
                                .size(48.dp)
                                .background(StadiumCard.copy(alpha = 0.85f), CircleShape)
                                .border(1.dp, StadiumBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                contentDescription = stringResource(id = R.string.cd_rules),
                                tint = InkLight
                            )
                        }
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier
                                .size(48.dp)
                                .background(StadiumCard.copy(alpha = 0.85f), CircleShape)
                                .border(1.dp, StadiumBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = if (uiState.soundEnabled) {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                },
                                contentDescription = stringResource(id = R.string.cd_sound_toggle),
                                tint = if (uiState.soundEnabled) ChampionGold else InkMuted
                            )
                        }
                    }
                }

                // 2. Rival Trainers HUD (Pokemon Battle Status Plates)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rivals.forEach { rivalPlayer ->
                        val isTurn = uiState.players.getOrNull(uiState.currentPlayerIndex)?.id == rivalPlayer.id && uiState.winner == null
                        RivalStatusPlate(
                            player = rivalPlayer,
                            isCurrentTurn = isTurn,
                            compact = rivals.size > 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 3. Center Battle Ring (Draw Pile + Discard Pile + Active Element)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Active Element Pill
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = uiState.activeColor.primaryColor.copy(alpha = 0.9f),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ElementalEmblem(
                                element = uiState.activeColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "ELEMENTO: ${uiState.activeColor.labelEs.uppercase()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Draw Deck
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            MonUnoCardBack(
                                remainingCount = uiState.drawPile.size,
                                highlightDraw = uiState.isHumanTurn && !hasPlayable && !canPassTurn,
                                onClick = onDrawTap
                            )
                            Text(
                                text = if (canPassTurn) "Robaste" else stringResource(id = R.string.btn_draw),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (uiState.isHumanTurn && !hasPlayable) ChampionGold else InkMuted
                            )
                        }

                        Spacer(modifier = Modifier.width(24.dp))

                        // Discard Top Card
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (topCard != null) {
                                MonUnoCardView(
                                    card = topCard,
                                    isPlayable = true,
                                    isHighlighted = false,
                                    cardWidth = 88.dp,
                                    cardHeight = 126.dp,
                                    onClick = null
                                )
                            }
                            Text(
                                text = "Descarte",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkMuted
                            )
                        }

                        if (canPassTurn) {
                            Spacer(modifier = Modifier.width(14.dp))
                            Button(
                                onClick = onPassTurn,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StadiumCard,
                                    contentColor = ChampionGold
                                ),
                                border = BorderStroke(1.5.dp, ChampionGold),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp).testTag("pass_turn_button")
                            ) {
                                Icon(Icons.Default.Forward, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Pasar", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                // 4. Classic RPG Dialogue Box
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DialogueBg,
                    border = BorderStroke(3.dp, StadiumBorder),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.dialogueText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = DialogueInk,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.isAiThinking) "•••" else "▼",
                            style = MaterialTheme.typography.labelLarge,
                            color = PokeballRed
                        )
                    }
                }

                // 5. Human Player Hand & ¡UNO! Control
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (uiState.isHumanTurn) ChampionGold else StadiumCard,
                                border = BorderStroke(
                                    1.dp,
                                    if (uiState.isHumanTurn) Color.White else StadiumBorder
                                )
                            ) {
                                Text(
                                    text = if (uiState.isHumanTurn) "TU TURNO" else "ESPERANDO...",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (uiState.isHumanTurn) DialogueInk else InkMuted,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Text(
                                text = "Tus cartas: ${human?.hand?.size ?: 0}",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkLight
                            )
                        }

                        // ¡UNO! Action Button
                        val showUnoPulse = (human?.hand?.size ?: 9) <= 2 && human?.calledUno == false
                        UnoShoutButton(
                            isActive = showUnoPulse,
                            isUrgent = uiState.unoPenaltyWindowActive,
                            called = human?.calledUno == true,
                            onClick = onUnoTap
                        )
                    }

                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                            .testTag("human_hand_row"),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy((-14).dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        items(
                            items = human?.hand.orEmpty(),
                            key = { it.id },
                            contentType = { "uno_card" }
                        ) { card ->
                            val isPlayable = playableIds.contains(card.id)
                            MonUnoCardView(
                                card = card,
                                isPlayable = isPlayable,
                                isHighlighted = false,
                                onClick = { onCardTap(card) }
                            )
                        }
                    }
                }
            }
        }

        // Wild Element Picker Overlay
        if (uiState.pendingWildCard != null) {
            WildElementPickerModal(onPick = onWildColorPicked)
        }

        // Victory / Defeat Modal
        if (uiState.winner != null) {
            BattleOutcomeModal(
                uiState = uiState,
                onRematch = onRematch,
                onNextLeagueStage = onNextLeagueStage,
                onExitToMenu = onExitToMenu
            )
        }
    }
}

@Composable
private fun RivalStatusPlate(
    player: PlayerState,
    isCurrentTurn: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val cardCount = player.hand.size
    val progress = (cardCount / 10f).coerceIn(0.08f, 1f)
    val hpColor = when {
        cardCount <= 2 -> HpRed
        cardCount <= 4 -> HpAmber
        else -> HpGreen
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (isCurrentTurn) StadiumCard else StadiumCard.copy(alpha = 0.80f),
        border = BorderStroke(
            width = if (isCurrentTurn) 2.dp else 1.dp,
            color = if (isCurrentTurn) ChampionGold else StadiumBorder
        ),
        shadowElevation = if (isCurrentTurn) 8.dp else 2.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = if (compact) 8.dp else 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (player.trainer != null) {
                    Image(
                        painter = painterResource(id = player.trainer.avatarRes),
                        contentDescription = player.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(if (compact) 34.dp else 44.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, player.trainer.specialty.lightColor, CircleShape)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = player.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isCurrentTurn) ChampionGold else InkLight,
                            fontSize = if (compact) 13.sp else 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (cardCount == 1) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = PokeballRed
                            ) {
                                Text(
                                    text = "UNO!",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    if (!compact && player.trainer != null) {
                        Text(
                            text = "${player.trainer.title} · ${player.trainer.specialty.labelEs}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = hpColor,
                    trackColor = StadiumDeep,
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Text(
                    text = "$cardCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkLight,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun UnoShoutButton(
    isActive: Boolean,
    isUrgent: Boolean,
    called: Boolean,
    onClick: () -> Unit
) {
    val shouldAnimate = isUrgent || isActive
    val pulseState = if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "uno_pulse")
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(420),
                repeatMode = RepeatMode.Reverse
            ),
            label = "uno_scale"
        )
    } else {
        null
    }

    val containerColor = when {
        called -> HpGreen
        isUrgent -> PokeballRed
        isActive -> ChampionGold
        else -> StadiumCard
    }
    val contentColor = when {
        called -> Color.White
        isUrgent -> Color.White
        isActive -> DialogueInk
        else -> InkMuted
    }

    Button(
        onClick = onClick,
        enabled = isActive || isUrgent,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = if (called) HpGreen else StadiumCard.copy(alpha = 0.65f),
            disabledContentColor = if (called) Color.White else InkMuted.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isUrgent || isActive) Color.White else StadiumBorder
        ),
        modifier = Modifier
            .graphicsLayer {
                val scale = pulseState?.value ?: 1f
                scaleX = scale
                scaleY = scale
            }
            .height(48.dp)
            .testTag("uno_shout_button")
    ) {
        Text(
            text = if (called) "¡UNO LISTO!" else stringResource(id = R.string.btn_uno),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun WildElementPickerModal(onPick: (ElementColor) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = StadiumCard,
            border = BorderStroke(2.dp, ChampionGold),
            shadowElevation = 16.dp,
            modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.choose_element).uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampionGold,
                    textAlign = TextAlign.Center
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ElementChoiceButton(ElementColor.FIRE, onPick, Modifier.weight(1f))
                        ElementChoiceButton(ElementColor.WATER, onPick, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ElementChoiceButton(ElementColor.GRASS, onPick, Modifier.weight(1f))
                        ElementChoiceButton(ElementColor.ELECTRIC, onPick, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ElementChoiceButton(
    element: ElementColor,
    onPick: (ElementColor) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(84.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onPick(element) }
            .testTag("pick_element_${element.name.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        color = element.primaryColor,
        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ElementalEmblem(element = element, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = element.labelEs.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }
    }
}

@Composable
private fun BattleOutcomeModal(
    uiState: UnoUiState,
    onRematch: () -> Unit,
    onNextLeagueStage: () -> Unit,
    onExitToMenu: () -> Unit
) {
    val winner = uiState.winner ?: return
    val humanWon = winner.isHuman
    val hasNextLeague = humanWon &&
        uiState.selectedMode == GameMode.LEAGUE_TOURNAMENT &&
        uiState.leagueStageIndex < TrainerRoster.allRivals.lastIndex
    val conqueredLeague = humanWon &&
        uiState.selectedMode == GameMode.LEAGUE_TOURNAMENT &&
        uiState.leagueStageIndex == TrainerRoster.allRivals.lastIndex
    val defeatedTrainer = uiState.players.firstOrNull { !it.isHuman }?.trainer

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StadiumCard,
            border = BorderStroke(2.5.dp, if (humanWon) ChampionGold else PokeballRed),
            shadowElevation = 20.dp,
            modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (humanWon) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(ChampionGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = DialogueInk,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Text(
                        text = if (conqueredLeague) "¡CAMPEÓN DE LA LIGA!" else "¡VICTORIA!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ChampionGold,
                        textAlign = TextAlign.Center
                    )
                    if (uiState.selectedMode == GameMode.LEAGUE_TOURNAMENT && defeatedTrainer != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = defeatedTrainer.specialty.primaryColor.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, defeatedTrainer.specialty.lightColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ElementalEmblem(
                                    element = defeatedTrainer.specialty,
                                    tint = defeatedTrainer.specialty.lightColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Ganaste la ${defeatedTrainer.badgeName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkLight
                                )
                            }
                        }
                    }
                } else {
                    if (winner.trainer != null) {
                        Image(
                            painter = painterResource(id = winner.trainer.avatarRes),
                            contentDescription = winner.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, winner.trainer.specialty.lightColor, CircleShape)
                        )
                    }
                    Text(
                        text = "DERROTA",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PokeballRed,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${winner.name} se quedó sin cartas primero.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkMuted,
                        textAlign = TextAlign.Center
                    )
                }

                // Match Stats
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StadiumDeep.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, StadiumBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatCell("Turnos", "${uiState.matchStats.turnsPlayed}")
                        StatCell("Especiales", "${uiState.matchStats.specialsUsed}")
                        StatCell("Castigos", "+${uiState.matchStats.penaltyCardsDealt}")
                    }
                }

                AnimatedVisibility(visible = hasNextLeague) {
                    Button(
                        onClick = onNextLeagueStage,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampionGold,
                            contentColor = DialogueInk
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.btn_next_rival).uppercase(),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Button(
                    onClick = onRematch,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasNextLeague) StadiumBorder else ChampionGold,
                        contentColor = if (hasNextLeague) InkLight else DialogueInk
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("rematch_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(id = R.string.btn_rematch).uppercase(),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onExitToMenu,
                    border = BorderStroke(1.dp, StadiumBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.btn_back_menu).uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = InkLight
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = ChampionGold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            fontSize = 12.sp
        )
    }
}
