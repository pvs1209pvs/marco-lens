package com.example.learningjetpack.data

import kotlinx.datetime.LocalDate

data class LoggedMealScreenState(
    val defaultMeal: List<SearchMeal>,
    val goal: GoalResponse,
    val selectedDate: LocalDate
)
