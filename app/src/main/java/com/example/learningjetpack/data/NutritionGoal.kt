package com.example.learningjetpack.data

import kotlinx.serialization.Serializable
import java.util.UUID
import kotlin.time.Instant

enum class TARGET { CUT, BULK, MAINTAIN }

@Serializable
data class GoalResponse(

    @Serializable(with = UUIDSerializer::class)
    val id: UUID,

    @Serializable(with = UUIDSerializer::class)
    val userId: UUID,

    val target: TARGET,
    val calories: Int,
    val protein: Int,
    val createdAt: Instant,
    val updatedAt: Instant
)


data class NutritionGoal(
    val title: String,
    val description: String,
    val ratio: String,
    val isSelected: Boolean
)

