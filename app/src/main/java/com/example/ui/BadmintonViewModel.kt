package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class BadmintonViewModel(private val repository: TournamentRepository) : ViewModel() {

    val savedTournaments = repository.allTournaments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _activeTournamentId = MutableStateFlow<Int?>(null)
    
    val activeTournament: StateFlow<Tournament?> = _activeTournamentId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getTournamentByIdFlow(id)
            } else {
                flowOf(null)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _draftPlayers = MutableStateFlow<List<Player>>(
        listOf(
            Player(id = UUID.randomUUID().toString(), name = "Ali"),
            Player(id = UUID.randomUUID().toString(), name = "Ahmed"),
            Player(id = UUID.randomUUID().toString(), name = "Faiz"),
            Player(id = UUID.randomUUID().toString(), name = "Hassan"),
            Player(id = UUID.randomUUID().toString(), name = "Bilal")
        )
    )
    val draftPlayers: StateFlow<List<Player>> = _draftPlayers.asStateFlow()

    fun addDraftPlayer(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        if (_draftPlayers.value.any { it.name.equals(trimmed, ignoreCase = true) }) return

        val newPlayer = Player(id = UUID.randomUUID().toString(), name = trimmed)
        _draftPlayers.update { it + newPlayer }
    }

    fun editDraftPlayer(id: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        _draftPlayers.update { list ->
            list.map { player ->
                if (player.id == id) player.copy(name = trimmed) else player
            }
        }
    }

    fun deleteDraftPlayer(id: String) {
        _draftPlayers.update { list ->
            list.filter { it.id != id }
        }
    }

    fun generateTournament(tournamentName: String, matchesPerPlayer: Int, onComplete: (Int) -> Unit) {
        viewModelScope.launch {
            val playersList = _draftPlayers.value
            if (playersList.size < 4) return@launch

            val generatedMatches = MatchGenerator.generate(playersList, matchesPerPlayer)

            val initialStatsPlayers = playersList.map {
                it.copy(played = 0, won = 0, lost = 0, pointsScored = 0, pointsAgainst = 0, pointDifference = 0)
            }

            val newTournament = Tournament(
                name = tournamentName.ifBlank { "Badminton Tournament" },
                players = initialStatsPlayers,
                matches = generatedMatches,
                isCompleted = false
            )

            val insertedId = repository.insertTournament(newTournament)
            _activeTournamentId.value = insertedId.toInt()
            onComplete(insertedId.toInt())
        }
    }

    fun loadTournament(id: Int) {
        _activeTournamentId.value = id
    }

    fun deleteTournament(tournament: Tournament) {
        viewModelScope.launch {
            if (_activeTournamentId.value == tournament.id) {
                _activeTournamentId.value = null
            }
            repository.deleteTournament(tournament)
        }
    }

    fun deleteTournamentById(id: Int) {
        viewModelScope.launch {
            if (_activeTournamentId.value == id) {
                _activeTournamentId.value = null
            }
            repository.deleteTournamentById(id)
        }
    }

    fun closeActiveTournament() {
        _activeTournamentId.value = null
    }

    fun saveMatchScore(matchId: Int, scoreA: Int, scoreB: Int, selectedWinner: String) {
        val tournament = activeTournament.value ?: return
        viewModelScope.launch {
            val updatedMatches = tournament.matches.map { match ->
                if (match.id == matchId) {
                    val winnerTeam = if (selectedWinner == "Auto") {
                        if (scoreA > scoreB) "A" else "B"
                    } else {
                        selectedWinner
                    }
                    match.copy(
                        scoreA = scoreA,
                        scoreB = scoreB,
                        status = MatchStatus.COMPLETED,
                        winnerTeam = winnerTeam
                    )
                } else {
                    match
                }
            }

            val updatedPlayers = calculatePlayerStats(tournament.players, updatedMatches)
            val isCompleted = updatedMatches.all { it.status == MatchStatus.COMPLETED }

            val updatedTournament = tournament.copy(
                players = updatedPlayers,
                matches = updatedMatches,
                isCompleted = isCompleted
            )

            repository.updateTournament(updatedTournament)
        }
    }

    fun regenerateActiveTournamentMatches(matchesPerPlayer: Int) {
        val tournament = activeTournament.value ?: return
        viewModelScope.launch {
            val resetPlayers = tournament.players.map {
                it.copy(played = 0, won = 0, lost = 0, pointsScored = 0, pointsAgainst = 0, pointDifference = 0)
            }

            val newMatches = MatchGenerator.generate(resetPlayers, matchesPerPlayer)

            val updatedTournament = tournament.copy(
                players = resetPlayers,
                matches = newMatches,
                isCompleted = false
            )

            repository.updateTournament(updatedTournament)
        }
    }

    private fun calculatePlayerStats(originalPlayers: List<Player>, matches: List<Match>): List<Player> {
        val playerMap = originalPlayers.map { it.id to it.copy(
            played = 0, won = 0, lost = 0, pointsScored = 0, pointsAgainst = 0, pointDifference = 0
        ) }.toMap().toMutableMap()

        for (match in matches) {
            if (match.status != MatchStatus.COMPLETED) continue

            val a1 = match.playerA1
            val a2 = match.playerA2
            val b1 = match.playerB1
            val b2 = match.playerB2

            val pA1 = playerMap[a1] ?: Player(id = a1, name = a1)
            val pA2 = playerMap[a2] ?: Player(id = a2, name = a2)
            val pB1 = playerMap[b1] ?: Player(id = b1, name = b1)
            val pB2 = playerMap[b2] ?: Player(id = b2, name = b2)

            val pointsA = match.scoreA
            val pointsB = match.scoreB

            val newPA1 = pA1.copy(
                played = pA1.played + 1,
                pointsScored = pA1.pointsScored + pointsA,
                pointsAgainst = pA1.pointsAgainst + pointsB
            )
            val newPA2 = pA2.copy(
                played = pA2.played + 1,
                pointsScored = pA2.pointsScored + pointsA,
                pointsAgainst = pA2.pointsAgainst + pointsB
            )
            val newPB1 = pB1.copy(
                played = pB1.played + 1,
                pointsScored = pB1.pointsScored + pointsB,
                pointsAgainst = pB1.pointsAgainst + pointsA
            )
            val newPB2 = pB2.copy(
                played = pB2.played + 1,
                pointsScored = pB2.pointsScored + pointsB,
                pointsAgainst = pB2.pointsAgainst + pointsA
            )

            if (match.winnerTeam == "A") {
                playerMap[a1] = newPA1.copy(won = newPA1.won + 1)
                playerMap[a2] = newPA2.copy(won = newPA2.won + 1)
                playerMap[b1] = newPB1.copy(lost = newPB1.lost + 1)
                playerMap[b2] = newPB2.copy(lost = newPB2.lost + 1)
            } else {
                playerMap[a1] = newPA1.copy(lost = newPA1.lost + 1)
                playerMap[a2] = newPA2.copy(lost = newPA2.lost + 1)
                playerMap[b1] = newPB1.copy(won = newPB1.won + 1)
                playerMap[b2] = newPB2.copy(won = newPB2.won + 1)
            }
        }

        return playerMap.values.map { 
            it.copy(pointDifference = it.pointsScored - it.pointsAgainst)
        }
    }
}

class BadmintonViewModelFactory(private val repository: TournamentRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BadmintonViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BadmintonViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
