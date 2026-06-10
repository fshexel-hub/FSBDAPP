package com.example.data

import kotlinx.coroutines.flow.Flow

class TournamentRepository(private val tournamentDao: TournamentDao) {
    val allTournaments: Flow<List<Tournament>> = tournamentDao.getAllTournaments()

    fun getTournamentByIdFlow(id: Int): Flow<Tournament?> {
        return tournamentDao.getTournamentByIdFlow(id)
    }

    suspend fun getTournamentById(id: Int): Tournament? {
        return tournamentDao.getTournamentById(id)
    }

    suspend fun insertTournament(tournament: Tournament): Long {
        return tournamentDao.insertTournament(tournament)
    }

    suspend fun updateTournament(tournament: Tournament) {
        tournamentDao.updateTournament(tournament)
    }

    suspend fun deleteTournament(tournament: Tournament) {
        tournamentDao.deleteTournament(tournament)
    }

    suspend fun deleteTournamentById(id: Int) {
        tournamentDao.deleteTournamentById(id)
    }
}
