package com.example.data

import com.example.data.db.GameScoreDao
import com.example.data.db.GameScoreEntity
import kotlinx.coroutines.flow.Flow

class GameRepository(private val gameScoreDao: GameScoreDao) {
    val topScores: Flow<List<GameScoreEntity>> = gameScoreDao.getTopScores()

    suspend fun saveScore(scoreEntity: GameScoreEntity) {
        gameScoreDao.insertScore(scoreEntity)
    }

    suspend fun clearAllScores() {
        gameScoreDao.clearLeaderboard()
    }
}
