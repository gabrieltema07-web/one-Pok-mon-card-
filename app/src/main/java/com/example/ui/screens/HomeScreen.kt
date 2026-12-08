package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameMode
import com.example.model.TrainerProfile
import com.example.model.TrainerRoster
import com.example.model.UnoUiState
import com.example.ui.components.ElementalEmblem
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.DialogueInk
import com.example.ui.theme.InkLight
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PokeballRed
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumDeep
import com.example.ui.theme.StadiumElevated

@Composable
fun HomeScreen(
    uiState: UnoUiState,
    onStartMode: (GameMode, Int) -> Unit,
    onSelectDuelRival: (TrainerProfile) -> Unit,
    onOpenRules: () -> Unit,
    onToggleSound: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(StadiumDeep)) {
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
                            StadiumDeep.copy(alpha = 0.90f),
                            StadiumDeep.copy(alpha = 0.78f),
                            StadiumDeep.copy(alpha = 0.97f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_art_1796663911624),
                            contentDescription = stringResource(id = R.string.app_name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(2.dp, ChampionGold, RoundedCornerShape(14.dp))
                        )
                        Column {
                            Text(
                                text = "MonUNO",
                                style = MaterialTheme.typography.displayLarge,
                                color = ChampionGold,
                                fontSize = 30.sp
                            )
                            Text(
                                text = stringResource(id = R.string.subtitle_home),
                                style = MaterialTheme.typography.labelMedium,
                                color = InkMuted
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .size(48.dp)
                            .background(StadiumCard, CircleShape)
                            .border(1.dp, StadiumBorder, CircleShape)
                            .testTag("home_sound_toggle")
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

                // Earned Liga Badges Strip
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StadiumCard.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, StadiumBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ESTUCHE DE MEDALLAS",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkLight
                            )
                            Text(
                                text = "${uiState.earnedBadges.size}/3",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampionGold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TrainerRoster.allRivals.forEach { rival ->
                                val unlocked = uiState.earnedBadges.contains(rival.badgeName)
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (unlocked) {
                                        rival.specialty.primaryColor.copy(alpha = 0.22f)
                                    } else {
                                        StadiumDeep.copy(alpha = 0.65f)
                                    },
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (unlocked) rival.specialty.lightColor else StadiumBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        ElementalEmblem(
                                            element = rival.specialty,
                                            tint = if (unlocked) rival.specialty.lightColor else InkMuted.copy(alpha = 0.35f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = rival.badgeName.removePrefix("Medalla "),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (unlocked) InkLight else InkMuted.copy(alpha = 0.55f),
                                            fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Mode 1: Liga MonUNO
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = StadiumCard,
                    border = BorderStroke(2.dp, ChampionGold.copy(alpha = 0.85f)),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onStartMode(GameMode.LEAGUE_TOURNAMENT, 0) }
                        .testTag("mode_league_card")
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(StadiumCard, StadiumElevated)
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(ChampionGold, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = DialogueInk
                                    )
                                }
                                Column {
                                    Text(
                                        text = stringResource(id = R.string.mode_league_title),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = ChampionGold
                                    )
                                    Text(
                                        text = "3 Combates de Gimnasio",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkMuted
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                                TrainerRoster.allRivals.forEach { rival ->
                                    Image(
                                        painter = painterResource(id = rival.avatarRes),
                                        contentDescription = rival.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .border(1.5.dp, rival.specialty.lightColor, CircleShape)
                                    )
                                }
                            }
                        }

                        Text(
                            text = stringResource(id = R.string.mode_league_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )

                        Button(
                            onClick = { onStartMode(GameMode.LEAGUE_TOURNAMENT, 0) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampionGold,
                                contentColor = DialogueInk
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DESAFIAR LA LIGA",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // Mode 2: Batalla de 4 Entrenadores
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = StadiumCard,
                    border = BorderStroke(1.5.dp, StadiumBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onStartMode(GameMode.BATTLE_ROYALE_4, 0) }
                        .testTag("mode_4p_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(PokeballRed, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(id = R.string.mode_battle_royale_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkLight
                                )
                                Text(
                                    text = stringResource(id = R.string.mode_battle_royale_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted
                                )
                            }
                        }

                        Button(
                            onClick = { onStartMode(GameMode.BATTLE_ROYALE_4, 0) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PokeballRed,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "INICIAR MESA DE 4",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // Mode 3: Duelo 1 vs 1 with Rival Picker
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = StadiumCard,
                    border = BorderStroke(1.5.dp, StadiumBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(uiState.selectedDuelRival.specialty.primaryColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SportsKabaddi,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(id = R.string.mode_duel_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkLight
                                )
                                Text(
                                    text = "Elige a tu entrenador rival",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TrainerRoster.allRivals.forEach { rival ->
                                val selected = rival.id == uiState.selectedDuelRival.id
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onSelectDuelRival(rival) }
                                        .testTag("select_rival_${rival.id}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) {
                                        rival.specialty.primaryColor.copy(alpha = 0.28f)
                                    } else {
                                        StadiumDeep.copy(alpha = 0.6f)
                                    },
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) rival.specialty.lightColor else StadiumBorder
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = rival.avatarRes),
                                            contentDescription = rival.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .border(2.dp, rival.specialty.lightColor, CircleShape)
                                        )
                                        Text(
                                            text = rival.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkLight,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = rival.specialty.labelEs,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = rival.specialty.lightColor,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { onStartMode(GameMode.DUEL_1V1, 0) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = uiState.selectedDuelRival.specialty.primaryColor,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("start_duel_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DUELO VS ${uiState.selectedDuelRival.name.uppercase()}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // Rules Button
                OutlinedButton(
                    onClick = onOpenRules,
                    border = BorderStroke(1.5.dp, StadiumBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("open_rules_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = ChampionGold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.btn_rules),
                        style = MaterialTheme.typography.labelLarge,
                        color = InkLight
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
