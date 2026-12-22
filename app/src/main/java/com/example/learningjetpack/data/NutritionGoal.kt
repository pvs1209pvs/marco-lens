package com.example.learningjetpack.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID
import kotlin.time.Instant

enum class Target { CUT, BULK, MAINTAIN }

@Serializable
data class GoalResponse(

    @Serializable(with = UUIDSerializer::class)
    val id: UUID,

    @Serializable(with = UUIDSerializer::class)
    @SerialName("user_id")
    val userId: UUID,

    val target: Target,
    val calories: Int,
    val protein: Int,

    @SerialName("created_at")
    val createdAt: Instant,

    @SerialName("updated_at")
    val updatedAt: Instant
)


data class NutritionGoal(
    val target: Target,
    val title: String,
    val description: String,
    val ratio: String,
    val isSelected: Boolean
)

