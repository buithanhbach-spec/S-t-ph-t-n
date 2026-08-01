package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameScoreDao {
    @Query("SELECT * FROM game_scores ORDER BY score DESC, timeSpentSeconds ASC LIMIT 30")
    fun getTopScores(): Flow<List<GameScoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(scoreEntity: GameScoreEntity)

    @Query("DELETE FROM game_scores")
    suspend fun clearLeaderboard()
}
