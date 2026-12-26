package com.example.learningjetpack.data

import kotlinx.datetime.LocalDate

data class DashboardScreenState(
    val goal: GoalResponse,
    val loggedMeals: List<LoggedMeal>,
    val selectedDate: LocalDate
)
