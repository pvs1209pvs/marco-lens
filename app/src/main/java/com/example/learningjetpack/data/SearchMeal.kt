package com.example.learningjetpack.data

data class SearchMeal(
    val meal: Meal,
    val servingSize: Double = 1.0,
    val isSelected: Boolean = false
)

