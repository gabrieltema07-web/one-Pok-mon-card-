package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsManager
import com.example.game.UnoEngine
import com.example.model.CardValue
import com.example.model.ElementColor
import com.example.model.GameMode
import com.example.model.MatchStats
import com.example.model.PlayerState
import com.example.model.ScreenRoute
import com.example.model.TrainerProfile
import com.example.model.TrainerRoster
import com.example.model.UnoCard
import com.example.model.UnoUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UnoViewModel : ViewModel() {

    private val soundManager = SoundEffectsManager()

    private val _uiState = MutableStateFlow(UnoUiState())
    val uiState: StateFlow<UnoUiState> = _uiState.asStateFlow()

    private var aiJob: Job? = null
    private var unoPenaltyJob: Job? = null

    fun selectDuelRival(trainer: TrainerProfile) {
        soundManager.playCardSelect()
        _uiState.update { it.copy(selectedDuelRival = trainer) }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        soundManager.enabled = next
        if (next) soundManager.playCardSelect()
        _uiState.update { it.copy(soundEnabled = next) }
    }

    fun openRules() {
        soundManager.playCardSelect()
        _uiState.update { it.copy(screen = ScreenRoute.RULES) }
    }

    fun navigateBackToBattleFromRules() {
        soundManager.playCardSelect()
        _uiState.update { it.copy(screen = ScreenRoute.BATTLE) }
    }

    fun navigateHome() {
        aiJob?.cancel()
        unoPenaltyJob?.cancel()
        _uiState.update {
            it.copy(
                screen = ScreenRoute.HOME,
                winner = null,
                pendingWildCard = null,
                isAiThinking = false,
                hasDrawnThisTurn = false,
                unoPenaltyWindowActive = false
            )
        }
    }

    fun startGame(mode: GameMode, leagueStage: Int = 0) {
        aiJob?.cancel()
        unoPenaltyJob?.cancel()
        soundManager.playSpecialCard()

        val deck = UnoEngine.createShuffledDeck().toMutableList()

        val rivals: List<TrainerProfile> = when (mode) {
            GameMode.DUEL_1V1 -> listOf(_uiState.value.selectedDuelRival)
            GameMode.BATTLE_ROYALE_4 -> listOf(
                TrainerRoster.marina,
                TrainerRoster.voltio,
                TrainerRoster.ignis
            )
            GameMode.LEAGUE_TOURNAMENT -> listOf(
                TrainerRoster.allRivals[leagueStage.coerceIn(0, TrainerRoster.allRivals.lastIndex)]
            )
        }

        val players = mutableListOf<PlayerState>()
        val humanHand = List(7) { deck.removeAt(0) }
        players.add(PlayerState(id = "human", name = "Tú", isHuman = true, hand = humanHand))

        rivals.forEach { trainer ->
            val hand = List(7) { deck.removeAt(0) }
            players.add(
                PlayerState(
                    id = trainer.id,
                    name = trainer.name,
                    isHuman = false,
                    trainer = trainer,
                    hand = hand
                )
            )
        }

        // First discard card must be a standard numbered card
        val starterIndex = deck.indexOfFirst { !it.value.isAction }.coerceAtLeast(0)
        val firstCard = deck.removeAt(starterIndex)

        val introLine = when (mode) {
            GameMode.DUEL_1V1 -> "¡Duelo contra ${rivals.first().name}! ${rivals.first().tauntQuote}"
            GameMode.BATTLE_ROYALE_4 -> "¡Batalla de 4 Entrenadores iniciada! Es tu turno."
            GameMode.LEAGUE_TOURNAMENT -> "Combate ${leagueStage + 1}/3 de la Liga: ¡${rivals.first().name} te desafía!"
        }

        _uiState.update {
            it.copy(
                screen = ScreenRoute.BATTLE,
                selectedMode = mode,
                leagueStageIndex = leagueStage,
                players = players,
                currentPlayerIndex = 0,
                direction = 1,
                drawPile = deck,
                discardPile = listOf(firstCard),
                activeColor = firstCard.color,
                pendingWildCard = null,
                needsUnoShout = false,
                unoPenaltyWindowActive = false,
                dialogueText = introLine,
                winner = null,
                isAiThinking = false,
                hasDrawnThisTurn = false,
                matchStats = MatchStats()
            )
        }
    }

    fun startNextLeagueStage() {
        val nextStage = (_uiState.value.leagueStageIndex + 1)
            .coerceAtMost(TrainerRoster.allRivals.lastIndex)
        startGame(GameMode.LEAGUE_TOURNAMENT, nextStage)
    }

    fun rematch() {
        val state = _uiState.value
        startGame(state.selectedMode, state.leagueStageIndex)
    }

    fun onHumanCardTap(card: UnoCard) {
        val state = _uiState.value
        if (!state.isHumanTurn) return
        val topCard = state.topCard ?: return

        if (!card.canPlayOn(topCard, state.activeColor)) {
            soundManager.playErrorBuzz()
            _uiState.update {
                it.copy(
                    dialogueText = "¡Carta inválida! Usa ${state.activeColor.labelEs}, ${topCard.value.labelEs} o un Comodín."
                )
            }
            return
        }

        if (card.value.isWild) {
            soundManager.playCardSelect()
            _uiState.update {
                it.copy(
                    pendingWildCard = card,
                    dialogueText = "¡Elige el elemento para activar ${card.value.moveTitleEs}!"
                )
            }
        } else {
            executePlayCard(playerIndex = 0, card = card, chosenColor = card.color)
        }
    }

    fun onWildColorSelected(color: ElementColor) {
        val state = _uiState.value
        val wildCard = state.pendingWildCard ?: return
        if (color == ElementColor.WILD) return
        _uiState.update { it.copy(pendingWildCard = null) }
        executePlayCard(playerIndex = 0, card = wildCard, chosenColor = color)
    }

    fun onHumanDrawTap() {
        val state = _uiState.value
        if (!state.isHumanTurn) return
        if (state.hasDrawnThisTurn) {
            passTurnAfterDraw()
            return
        }

        soundManager.playCardDraw()
        val (drawDeck, discard) = UnoEngine.replenishDrawPile(state.drawPile, state.discardPile, 1)
        if (drawDeck.isEmpty()) {
            passTurnAfterDraw()
            return
        }

        val mutableDraw = drawDeck.toMutableList()
        val drawn = mutableDraw.removeAt(0)
        val updatedPlayers = state.players.mapIndexed { idx, player ->
            if (idx == 0) {
                player.copy(hand = player.hand + drawn, calledUno = false)
            } else {
                player
            }
        }

        unoPenaltyJob?.cancel()
        val topCard = discard.last()
        val canPlayDrawn = drawn.canPlayOn(topCard, state.activeColor)

        if (canPlayDrawn) {
            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    drawPile = mutableDraw,
                    discardPile = discard,
                    hasDrawnThisTurn = true,
                    unoPenaltyWindowActive = false,
                    needsUnoShout = false,
                    dialogueText = "¡Robaste ${drawn.displayTitleEs()}! Puedes jugarla ahora o pasar turno."
                )
            }
        } else {
            val nextIdx = UnoEngine.nextPlayerIndex(0, state.direction, updatedPlayers.size, 1)
            val nextName = updatedPlayers[nextIdx].name
            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    drawPile = mutableDraw,
                    discardPile = discard,
                    currentPlayerIndex = nextIdx,
                    hasDrawnThisTurn = false,
                    unoPenaltyWindowActive = false,
                    needsUnoShout = false,
                    dialogueText = "Robaste 1 carta sin jugada. Turno de $nextName."
                )
            }
            scheduleAiTurnIfNeeded()
        }
    }

    fun passTurnAfterDraw() {
        val state = _uiState.value
        if (!state.isHumanTurn || !state.hasDrawnThisTurn) return
        val nextIdx = UnoEngine.nextPlayerIndex(0, state.direction, state.players.size, 1)
        val nextName = state.players[nextIdx].name
        soundManager.playCardSelect()
        _uiState.update {
            it.copy(
                currentPlayerIndex = nextIdx,
                hasDrawnThisTurn = false,
                dialogueText = "Pasaste turno. Ahora juega $nextName."
            )
        }
        scheduleAiTurnIfNeeded()
    }

    fun onUnoButtonPressed() {
        val state = _uiState.value
        val human = state.humanPlayer ?: return
        if (state.winner != null) return
        if (human.hand.size <= 2) {
            unoPenaltyJob?.cancel()
            soundManager.playUnoShout()
            val updatedPlayers = state.players.mapIndexed { idx, player ->
                if (idx == 0) player.copy(calledUno = true) else player
            }
            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    unoPenaltyWindowActive = false,
                    needsUnoShout = false,
                    dialogueText = "¡Gritaste ¡UNO! ¡Un paso más hacia la victoria!"
                )
            }
        }
    }

    private fun executePlayCard(playerIndex: Int, card: UnoCard, chosenColor: ElementColor) {
        val state = _uiState.value
        if (state.winner != null) return

        val actingPlayer = state.players[playerIndex]
        val newHand = actingPlayer.hand.filterNot { it.id == card.id }

        if (card.value.isAction) {
            soundManager.playSpecialCard()
        } else {
            soundManager.playCardSelect()
        }

        var newDirection = state.direction
        var steps = 1
        var drawPenalty = 0

        when (card.value) {
            CardValue.SKIP -> steps = 2
            CardValue.REVERSE -> {
                if (state.players.size == 2) {
                    steps = 2
                } else {
                    newDirection = -state.direction
                }
            }
            CardValue.DRAW_TWO -> {
                drawPenalty = 2
                steps = 2
            }
            CardValue.WILD_DRAW_FOUR -> {
                drawPenalty = 4
                steps = 2
            }
            else -> Unit
        }

        var updatedDiscard = state.discardPile + card
        var updatedDraw = state.drawPile

        val victimIndex = UnoEngine.nextPlayerIndex(playerIndex, newDirection, state.players.size, 1)
        val drawnPenaltyCards = mutableListOf<UnoCard>()
        if (drawPenalty > 0 && newHand.isNotEmpty()) {
            val replenished = UnoEngine.replenishDrawPile(updatedDraw, updatedDiscard, drawPenalty)
            updatedDraw = replenished.first
            updatedDiscard = replenished.second
            val mutableDraw = updatedDraw.toMutableList()
            repeat(drawPenalty.coerceAtMost(mutableDraw.size)) {
                drawnPenaltyCards.add(mutableDraw.removeAt(0))
            }
            updatedDraw = mutableDraw
        }

        val updatedPlayers = state.players.mapIndexed { idx, player ->
            when (idx) {
                playerIndex -> {
                    val aiAutoUno = !player.isHuman && newHand.size == 1
                    player.copy(
                        hand = newHand,
                        calledUno = if (player.isHuman) {
                            if (newHand.size == 1) player.calledUno else false
                        } else {
                            aiAutoUno
                        }
                    )
                }
                victimIndex -> {
                    if (drawnPenaltyCards.isNotEmpty()) {
                        player.copy(hand = player.hand + drawnPenaltyCards, calledUno = false)
                    } else {
                        player
                    }
                }
                else -> player
            }
        }

        val updatedActor = updatedPlayers[playerIndex]
        val victimPlayer = updatedPlayers[victimIndex]

        val stats = state.matchStats.copy(
            turnsPlayed = state.matchStats.turnsPlayed + 1,
            specialsUsed = state.matchStats.specialsUsed + if (card.value.isAction) 1 else 0,
            penaltyCardsDealt = state.matchStats.penaltyCardsDealt + drawnPenaltyCards.size
        )

        // Check win condition
        if (updatedActor.hand.isEmpty()) {
            unoPenaltyJob?.cancel()
            val updatedBadges = if (updatedActor.isHuman && state.selectedMode == GameMode.LEAGUE_TOURNAMENT) {
                val rivalBadge = state.players.firstOrNull { !it.isHuman }?.trainer?.badgeName
                if (rivalBadge != null) state.earnedBadges + rivalBadge else state.earnedBadges
            } else {
                state.earnedBadges
            }

            if (updatedActor.isHuman) {
                soundManager.playVictoryFanfare()
            } else {
                soundManager.playDefeatTone()
            }

            val winLine = if (updatedActor.isHuman) {
                "¡Victoria! ¡Usaste ${card.displayTitleEs()} y ganaste el combate!"
            } else {
                "¡${updatedActor.name} se quedó sin cartas y ganó el duelo!"
            }

            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    drawPile = updatedDraw,
                    discardPile = updatedDiscard,
                    activeColor = chosenColor,
                    direction = newDirection,
                    winner = updatedActor,
                    earnedBadges = updatedBadges,
                    isAiThinking = false,
                    unoPenaltyWindowActive = false,
                    needsUnoShout = false,
                    dialogueText = winLine,
                    matchStats = stats
                )
            }
            return
        }

        val nextIdx = UnoEngine.nextPlayerIndex(playerIndex, newDirection, updatedPlayers.size, steps)
        val actorLabel = if (updatedActor.isHuman) "Usaste" else "${updatedActor.name} usó"
        val effectText = when (card.value) {
            CardValue.SKIP -> "¡${victimPlayer.name} queda paralizado y pierde turno!"
            CardValue.REVERSE -> if (updatedPlayers.size == 2) "¡Reflejo! ¡${updatedActor.name} repite turno!" else "¡Cambio de sentido en la arena!"
            CardValue.DRAW_TWO -> "¡${victimPlayer.name} roba 2 cartas!"
            CardValue.WILD -> "¡El elemento cambia a ${chosenColor.labelEs}!"
            CardValue.WILD_DRAW_FOUR -> "¡Tormenta ${chosenColor.labelEs}! ¡${victimPlayer.name} roba 4 cartas!"
            else -> "Turno de ${updatedPlayers[nextIdx].name}."
        }
        val unoAlert = if (!updatedActor.isHuman && updatedActor.hand.size == 1) {
            " ¡${updatedActor.name} grita ¡UNO!!"
        } else {
            ""
        }

        val forgotHumanUno = updatedActor.isHuman && updatedActor.hand.size == 1 && !updatedActor.calledUno

        _uiState.update {
            it.copy(
                players = updatedPlayers,
                drawPile = updatedDraw,
                discardPile = updatedDiscard,
                activeColor = chosenColor,
                direction = newDirection,
                currentPlayerIndex = nextIdx,
                hasDrawnThisTurn = false,
                unoPenaltyWindowActive = forgotHumanUno,
                needsUnoShout = forgotHumanUno,
                dialogueText = "$actorLabel ${card.displayTitleEs()}. $effectText$unoAlert",
                matchStats = stats
            )
        }

        if (forgotHumanUno) {
            startHumanUnoPenaltyTimer()
        }

        scheduleAiTurnIfNeeded()
    }

    private fun startHumanUnoPenaltyTimer() {
        unoPenaltyJob?.cancel()
        unoPenaltyJob = viewModelScope.launch {
            delay(2400L)
            val state = _uiState.value
            val human = state.humanPlayer ?: return@launch
            if (state.winner == null && human.hand.size == 1 && !human.calledUno && state.unoPenaltyWindowActive) {
                val (drawDeck, discard) = UnoEngine.replenishDrawPile(state.drawPile, state.discardPile, 2)
                val mutableDraw = drawDeck.toMutableList()
                val penaltyCards = mutableListOf<UnoCard>()
                repeat(2.coerceAtMost(mutableDraw.size)) {
                    penaltyCards.add(mutableDraw.removeAt(0))
                }
                val catcher = state.players.firstOrNull { !it.isHuman }?.name ?: "Tu rival"
                val updatedPlayers = state.players.mapIndexed { idx, p ->
                    if (idx == 0) p.copy(hand = p.hand + penaltyCards, calledUno = false) else p
                }
                soundManager.playErrorBuzz()
                _uiState.update {
                    it.copy(
                        players = updatedPlayers,
                        drawPile = mutableDraw,
                        discardPile = discard,
                        unoPenaltyWindowActive = false,
                        needsUnoShout = false,
                        dialogueText = "¡Olvidaste gritar ¡UNO!! $catcher te atrapó: +${penaltyCards.size} cartas."
                    )
                }
            }
        }
    }

    private fun scheduleAiTurnIfNeeded() {
        val state = _uiState.value
        if (state.winner != null || state.pendingWildCard != null) return
        val current = state.players.getOrNull(state.currentPlayerIndex) ?: return
        if (current.isHuman) {
            _uiState.update { it.copy(isAiThinking = false) }
            return
        }

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _uiState.update { it.copy(isAiThinking = true) }
            delay(if (state.players.size > 2) 520L else 620L)
            performAiTurn()
        }
    }

    private fun performAiTurn() {
        val state = _uiState.value
        if (state.winner != null) return
        val aiIndex = state.currentPlayerIndex
        val aiPlayer = state.players.getOrNull(aiIndex) ?: return
        if (aiPlayer.isHuman) return
        val topCard = state.topCard ?: return

        val nextIdx = UnoEngine.nextPlayerIndex(aiIndex, state.direction, state.players.size, 1)
        val nextCardCount = state.players[nextIdx].hand.size

        val chosenCard = UnoEngine.chooseBestAiCard(
            hand = aiPlayer.hand,
            topCard = topCard,
            activeColor = state.activeColor,
            nextPlayerCardCount = nextCardCount
        )

        if (chosenCard != null) {
            val chosenColor = if (chosenCard.value.isWild) {
                UnoEngine.chooseBestAiColor(
                    hand = aiPlayer.hand.filterNot { it.id == chosenCard.id },
                    preferredElement = aiPlayer.trainer?.specialty
                )
            } else {
                chosenCard.color
            }
            executePlayCard(aiIndex, chosenCard, chosenColor)
            return
        }

        // AI has no playable card -> draw 1
        soundManager.playCardDraw()
        val (drawDeck, discard) = UnoEngine.replenishDrawPile(state.drawPile, state.discardPile, 1)
        if (drawDeck.isEmpty()) {
            val advanceIdx = UnoEngine.nextPlayerIndex(aiIndex, state.direction, state.players.size, 1)
            _uiState.update {
                it.copy(
                    currentPlayerIndex = advanceIdx,
                    isAiThinking = false,
                    dialogueText = "${aiPlayer.name} no tenía jugada y pasó turno."
                )
            }
            scheduleAiTurnIfNeeded()
            return
        }

        val mutableDraw = drawDeck.toMutableList()
        val drawnCard = mutableDraw.removeAt(0)
        val updatedPlayers = state.players.mapIndexed { idx, p ->
            if (idx == aiIndex) p.copy(hand = p.hand + drawnCard, calledUno = false) else p
        }

        _uiState.update {
            it.copy(
                players = updatedPlayers,
                drawPile = mutableDraw,
                discardPile = discard
            )
        }

        if (drawnCard.canPlayOn(topCard, state.activeColor)) {
            val chosenColor = if (drawnCard.value.isWild) {
                UnoEngine.chooseBestAiColor(
                    hand = updatedPlayers[aiIndex].hand.filterNot { it.id == drawnCard.id },
                    preferredElement = aiPlayer.trainer?.specialty
                )
            } else {
                drawnCard.color
            }
            executePlayCard(aiIndex, drawnCard, chosenColor)
        } else {
            val advanceIdx = UnoEngine.nextPlayerIndex(aiIndex, state.direction, updatedPlayers.size, 1)
            _uiState.update {
                it.copy(
                    currentPlayerIndex = advanceIdx,
                    isAiThinking = false,
                    dialogueText = "${aiPlayer.name} robó 1 carta. Turno de ${updatedPlayers[advanceIdx].name}."
                )
            }
            scheduleAiTurnIfNeeded()
        }
    }

    override fun onCleared() {
        super.onCleared()
        aiJob?.cancel()
        unoPenaltyJob?.cancel()
    }
}
