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

    val goal: String = "MAINTAIN"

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


) {
//    fun rating(): Double {
//
//        if (meal.calories <= 0.0 || meal.protein <= 0.0) return 1.0
//
//        val proteinSharePct = (meal.protein * 4.0 / meal.calories) * 100.0
//        val targetRange = when (Target.valueOf(goal)) {
//            Target.CUT -> 40.0..60.0
//            Target.MAINTAIN -> 30.0..40.0
//            Target.BULK -> 20.0..30.0
//        }
//
//        val score = when {
//            proteinSharePct in targetRange -> 10.0
//            proteinSharePct < targetRange.start -> 10.0 - (targetRange.start - proteinSharePct) * 0.375
//            else -> 10.0 - (proteinSharePct - targetRange.endInclusive) * 0.375
//        }
//
//        return score.coerceIn(1.0, 10.0)
//    }
}

