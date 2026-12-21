package com.example.learningjetpack.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID
import kotlin.time.Instant

@Serializable
data class LoggedMealRequest(

    @SerialName("user_id")
    @Serializable(with = UUIDSerializer::class)
    val userId: UUID,

    @Serializable(with = UUIDSerializer::class)
    @SerialName("meal_id")
    val mealId: UUID,

    @SerialName("serving_size")
    val servingSize: Double = 1.0,

    val goal:String = "MAINTAIN"

)

@Serializable
data class LoggedMeal(

    @Serializable(with = UUIDSerializer::class)
    val id: UUID,

    @SerialName("meals")
    val meal: Meal,

    @SerialName("serving_size")
    val servingSize: Double,

    val goal: String,

    @SerialName("created_at")
    val createdAt: Instant

)
