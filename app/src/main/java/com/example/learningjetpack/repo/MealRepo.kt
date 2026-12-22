package com.example.learningjetpack.repo

import com.example.learningjetpack.SupabaseClient
import com.example.learningjetpack.data.GoalResponse
import com.example.learningjetpack.data.LoggedMeal
import com.example.learningjetpack.data.LoggedMealRequest
import com.example.learningjetpack.data.Meal
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import java.util.UUID

class MealRepo {

    private val supabase = SupabaseClient.client

    suspend fun getMeals(): List<Meal> {
        return supabase
            .from("meals")
            .select()
            .decodeList<Meal>()
    }

    suspend fun getLoggedMeal(): List<LoggedMeal> {
        return supabase
            .from("meal_logs")
            .select(columns = Columns.raw("*, meals(*)"))
            .decodeList<LoggedMeal>()
    }

    suspend fun logMeals(meals: List<LoggedMealRequest>) {
        supabase.from("meal_logs").insert(meals)
    }

    suspend fun fetchGoal(authUserId: UUID): GoalResponse {
        return supabase
            .from("goal")
            .select {
                filter {
                    eq("user_id", authUserId)
                }
                limit(count = 1)
            }
            .decodeSingle()
    }

    suspend fun updateGoal(payload: GoalResponse) : GoalResponse{
        return supabase
            .from("goal")
            .update(payload) {
                filter {
                    eq("id", payload.id)
                }
                select()
            }
            .decodeSingle()

    }
}