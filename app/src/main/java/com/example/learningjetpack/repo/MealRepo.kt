package com.example.learningjetpack.repo

import com.example.learningjetpack.SupabaseClient
import com.example.learningjetpack.data.LoggedMeal
import com.example.learningjetpack.data.LoggedMealRequest
import com.example.learningjetpack.data.Meal
import com.example.learningjetpack.data.SearchMeal
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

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
}