package com.example.learningjetpack.repo

import android.util.Log
import com.example.learningjetpack.SupabaseClient
import com.example.learningjetpack.data.GoalResponse
import com.example.learningjetpack.data.LoggedMeal
import com.example.learningjetpack.data.LoggedMealRequest
import com.example.learningjetpack.data.Meal
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import java.util.UUID
import kotlin.time.Instant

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

    suspend fun updateGoal(payload: GoalResponse): GoalResponse {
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

    suspend fun mealsLogsAgo(from: Instant, to: Instant): List<LoggedMeal> {

        Log.i("Meal Repo", "$from --> $to")

        return supabase
            .from("meal_logs")
            .select(columns = Columns.raw("*, meals(*)")) {
                filter {
                    gte("created_at", from)
                    lte("created_at", to)
                }
                order(column = "created_at", order = Order.DESCENDING)
            }
            .decodeList<LoggedMeal>()
    }
//
//    suspend fun dayWiseLoggedMeal(){
//        supabase
//            .from("meal_logs")
//            .select (columns = Columns.raw("*, meals(*)")){
//                filter {
//                    eq()
//                }
//            }
//    }
//
}