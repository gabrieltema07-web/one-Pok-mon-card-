package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ElementColor
import com.example.ui.components.ElementalEmblem
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.InkLight
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PokeballRed
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumDeep

@Composable
fun RulesScreen(onBack: () -> Unit) {
    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumDeep)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .background(StadiumCard, CircleShape)
                            .border(1.dp, StadiumBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.btn_back_menu),
                            tint = InkLight
                        )
                    }
                    Text(
                        text = stringResource(id = R.string.btn_rules),
                        style = MaterialTheme.typography.headlineLarge,
                        color = ChampionGold
                    )
                }

                RuleSectionCard(
                    title = "1. Objetivo del Combate",
                    body = "Sé el primer Entrenador en quedarte sin cartas en la mano. En cada turno juega una carta que coincida en Elemento (color) o en Número/Símbolo con la carta superior del descarte."
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StadiumCard,
                    border = BorderStroke(1.dp, StadiumBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "2. Los 4 Elementos",
                            style = MaterialTheme.typography.titleLarge,
                            color = ChampionGold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ElementColor.standardElements.forEach { elem ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(elem.primaryColor, CircleShape)
                                            .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ElementalEmblem(element = elem, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = elem.labelEs,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkLight
                                    )
                                }
                            }
                        }
                    }
                }

                RuleSectionCard(
                    title = "3. Cartas Especiales",
                    body = "• Bloqueo (⊘): Paraliza al siguiente entrenador y pierde su turno.\n" +
                        "• Reversa (⇄): Invierte el orden de turnos (en duelo 1v1 actúa como Bloqueo).\n" +
                        "• Toma 2 (+2): El siguiente rival roba 2 cartas y pierde turno.\n" +
                        "• Comodín (★): Juega sobre cualquier carta y elige el nuevo Elemento.\n" +
                        "• Hiper +4 (+4): Cambia el Elemento y obliga al rival a robar 4 cartas."
                )

                RuleSectionCard(
                    title = "4. ¡No olvides gritar ¡UNO!!",
                    body = "Cuando te queden 2 cartas, pulsa el botón ¡UNO! antes de lanzar tu penúltima carta (o dentro de los 2 segundos siguientes). Si lo olvidas, tu rival te atrapará y robarás 2 cartas de castigo.",
                    accentBorder = PokeballRed
                )
            }
        }
    }
}

@Composable
private fun RuleSectionCard(
    title: String,
    body: String,
    accentBorder: Color = StadiumBorder
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = StadiumCard,
        border = BorderStroke(1.dp, accentBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = ChampionGold
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = InkMuted
            )
        }
    }
}
