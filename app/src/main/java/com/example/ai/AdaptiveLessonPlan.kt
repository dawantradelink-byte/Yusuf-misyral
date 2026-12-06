package com.example.ai

import kotlinx.serialization.Serializable

@Serializable
data class AdaptiveLessonPlan(
    val lessonId: String,
    val stepIndex: Int = -1,
    val language: String,
    val targetItem: String,
    val explanation: String,
    val phonicsTip: String,
    val quizQuestion: String,
    val quizOptions: List<String>,
    val correctIndex: Int,
    val rewardMedal: String
)

@Serializable
data class ProgressState(
    val completedTopics: List<String> = emptyList(),
    val struggledTopics: List<String> = emptyList(),
    val medals: Int = 0,
    val trophies: List<String> = emptyList(),
    val unlockedSkins: List<String> = listOf("hero_default"),
    val activeSkin: String = "hero_default",
    val heroCareMeter: Float = 0.8f,
    val streakDays: Int = 1,
    val lastPlayDate: String = "",
    val totalLessons: Int = 0,
    val totalQuizCorrect: Int = 0,
    val bestRaceScore: Int = 0,
    val bestBlasterScore: Int = 0,
    val pathProgress: Int = 0
)
