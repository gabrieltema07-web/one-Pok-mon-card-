package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ElectricGold
import com.example.ui.theme.ElectricGoldDark
import com.example.ui.theme.ElectricGoldLight
import com.example.ui.theme.FireRed
import com.example.ui.theme.FireRedDark
import com.example.ui.theme.FireRedLight
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.GrassGreenDark
import com.example.ui.theme.GrassGreenLight
import com.example.ui.theme.WaterBlue
import com.example.ui.theme.WaterBlueDark
import com.example.ui.theme.WaterBlueLight
import com.example.ui.theme.WildBorderGold
import com.example.ui.theme.WildObsidian

enum class ElementColor(
    val labelEs: String,
    val primaryColor: Color,
    val lightColor: Color,
    val darkColor: Color
) {
    FIRE("Fuego", FireRed, FireRedLight, FireRedDark),
    WATER("Agua", WaterBlue, WaterBlueLight, WaterBlueDark),
    GRASS("Planta", GrassGreen, GrassGreenLight, GrassGreenDark),
    ELECTRIC("Eléctrico", ElectricGold, ElectricGoldLight, ElectricGoldDark),
    WILD("Maestro", WildObsidian, WildBorderGold, WildObsidian);

    companion object {
        val standardElements = listOf(FIRE, WATER, GRASS, ELECTRIC)
    }
}

enum class CardValue(
    val symbol: String,
    val labelEs: String,
    val moveTitleEs: String
) {
    ZERO("0", "0", "Golpe 0"),
    ONE("1", "1", "Golpe 1"),
    TWO("2", "2", "Golpe 2"),
    THREE("3", "3", "Golpe 3"),
    FOUR("4", "4", "Golpe 4"),
    FIVE("5", "5", "Golpe 5"),
    SIX("6", "6", "Golpe 6"),
    SEVEN("7", "7", "Golpe 7"),
    EIGHT("8", "8", "Golpe 8"),
    NINE("9", "9", "Golpe 9"),
    SKIP("⊘", "Bloqueo", "Parálisis"),
    REVERSE("⇄", "Reversa", "Reflejo"),
    DRAW_TWO("+2", "Toma 2", "Ataque Doble"),
    WILD("★", "Comodín", "Cambio Elemental"),
    WILD_DRAW_FOUR("+4", "Hiper +4", "Tormenta +4");

    val isAction: Boolean
        get() = this == SKIP || this == REVERSE || this == DRAW_TWO || this == WILD || this == WILD_DRAW_FOUR

    val isWild: Boolean
        get() = this == WILD || this == WILD_DRAW_FOUR
}

@Immutable
data class UnoCard(
    val id: Int,
    val color: ElementColor,
    val value: CardValue
) {
    fun canPlayOn(topCard: UnoCard, activeColor: ElementColor): Boolean {
        if (color == ElementColor.WILD) return true
        if (color == activeColor) return true
        if (value == topCard.value) return true
        return false
    }

    fun displayTitleEs(): String {
        return if (value.isWild) {
            value.moveTitleEs
        } else {
            "${value.moveTitleEs} (${color.labelEs})"
        }
    }
}

enum class GameMode {
    DUEL_1V1,
    BATTLE_ROYALE_4,
    LEAGUE_TOURNAMENT
}

@Immutable
data class TrainerProfile(
    val id: String,
    val name: String,
    val title: String,
    val specialty: ElementColor,
    @DrawableRes val avatarRes: Int,
    val badgeName: String,
    val tauntQuote: String
)

object TrainerRoster {
    val marina = TrainerProfile(
        id = "marina",
        name = "Marina",
        title = "Líder Marea",
        specialty = ElementColor.WATER,
        avatarRes = R.drawable.img_trainer_water_1796663914000,
        badgeName = "Medalla Cascada",
        tauntQuote = "¡Mis cartas fluyen como el océano!"
    )

    val voltio = TrainerProfile(
        id = "voltio",
        name = "Voltio",
        title = "As del Trueno",
        specialty = ElementColor.ELECTRIC,
        avatarRes = R.drawable.img_trainer_electric_1796663913441,
        badgeName = "Medalla Voltaje",
        tauntQuote = "¡A toda velocidad, sin parar!"
    )

    val ignis = TrainerProfile(
        id = "ignis",
        name = "Ignis",
        title = "Campeón Ígneo",
        specialty = ElementColor.FIRE,
        avatarRes = R.drawable.img_trainer_fire_1796663913223,
        badgeName = "Medalla Llama",
        tauntQuote = "¡Prepárate para mi estrategia ardiente!"
    )

    val allRivals = listOf(marina, voltio, ignis)
}

@Immutable
data class PlayerState(
    val id: String,
    val name: String,
    val isHuman: Boolean,
    val trainer: TrainerProfile? = null,
    val hand: List<UnoCard> = emptyList(),
    val calledUno: Boolean = false
)

enum class ScreenRoute {
    HOME,
    BATTLE,
    RULES
}

@Immutable
data class MatchStats(
    val turnsPlayed: Int = 0,
    val specialsUsed: Int = 0,
    val penaltyCardsDealt: Int = 0
)

@Immutable
data class UnoUiState(
    val screen: ScreenRoute = ScreenRoute.HOME,
    val selectedMode: GameMode = GameMode.BATTLE_ROYALE_4,
    val selectedDuelRival: TrainerProfile = TrainerRoster.ignis,
    val leagueStageIndex: Int = 0,
    val earnedBadges: Set<String> = emptySet(),
    val players: List<PlayerState> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val direction: Int = 1, // 1 = clockwise, -1 = counter-clockwise
    val drawPile: List<UnoCard> = emptyList(),
    val discardPile: List<UnoCard> = emptyList(),
    val activeColor: ElementColor = ElementColor.FIRE,
    val pendingWildCard: UnoCard? = null,
    val needsUnoShout: Boolean = false,
    val unoPenaltyWindowActive: Boolean = false,
    val dialogueText: String = "¡Elige un modo de batalla para comenzar!",
    val winner: PlayerState? = null,
    val isAiThinking: Boolean = false,
    val hasDrawnThisTurn: Boolean = false,
    val soundEnabled: Boolean = true,
    val matchStats: MatchStats = MatchStats()
) {
    val topCard: UnoCard?
        get() = discardPile.lastOrNull()

    val humanPlayer: PlayerState?
        get() = players.firstOrNull { it.isHuman }

    val isHumanTurn: Boolean
        get() = winner == null &&
            pendingWildCard == null &&
            players.getOrNull(currentPlayerIndex)?.isHuman == true
}
