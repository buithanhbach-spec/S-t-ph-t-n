package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_scores")
data class GameScoreEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentName: String,
    val studentClass: String,
    val avatarId: String,
    val subjectName: String,
    val score: Int,
    val maxCombo: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val stars: Int,
    val timeSpentSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
)
