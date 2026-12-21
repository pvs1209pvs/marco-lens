package com.example.learningjetpack

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.learningjetpack.repo.MealRepo
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object LogMealRoute

@Serializable
data object SettingRoute

@Serializable
data object HistoryRoute

@Serializable
data object LoginRoute