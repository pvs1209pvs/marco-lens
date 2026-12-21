package com.example.learningjetpack

import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.learningjetpack.data.LoggedMeal
import com.example.learningjetpack.data.LoggedMealRequest
import com.example.learningjetpack.data.NutritionGoal
import com.example.learningjetpack.data.SearchMeal
import com.example.learningjetpack.repo.MealRepo
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.IDToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.util.UUID
import kotlin.math.log

class MainViewModel(private val mealRepo: MealRepo) : ViewModel() {


    private val _loggedMeals = MutableStateFlow<UiState<List<LoggedMeal>>>(UiState.Initial)
    val loggedMeals = _loggedMeals.asStateFlow()

    private val _nutritionGoals = MutableStateFlow(
        listOf(
            NutritionGoal(
                title = "Cut",
                description = "Cut",
                ratio = "9.5 kcal per 1 g of protein",
                isSelected = false
            ),
            NutritionGoal(
                title = "Maintain",
                description = "Maintain",
                ratio = "12 kcal per 1 g of protein",
                isSelected = true
            ),
            NutritionGoal(
                title = "Bulk",
                description = "Bulk",
                ratio = "15 kcal per 1 g of protein",
                isSelected = false
            )

        )
    )
    val nutritionGoals = _nutritionGoals.asStateFlow()

    private val _calorieValues = MutableStateFlow(listOf(1800, 2000, 2200, 2400))
    private val _proteinValues = MutableStateFlow(listOf(120, 140, 160, 180))

    val calorieValues = _calorieValues.asStateFlow()
    val proteinValues = _proteinValues.asStateFlow()

    private val _selectedCalories = MutableStateFlow(_calorieValues.value.first())
    private val _selectedProtein = MutableStateFlow(_proteinValues.value.first())

    val selectedCalories = _selectedCalories.asStateFlow()
    val selectedProtein = _selectedProtein.asStateFlow()

    private val _selectedGoal =
        MutableStateFlow(UIState(value = _nutritionGoals.value.first()))
    val selectedGoal = _selectedGoal.asStateFlow()

    private val _googleAuthState =
        MutableStateFlow(UIState(value = AuthState.LOGGED_OUT, isLoading = true))
    val googleAuthState = _googleAuthState.asStateFlow()

    fun selectGoal(goal: NutritionGoal) {
        _selectedGoal.update {
            it.copy(value = goal, isLoading = false)
        }
    }

    private var _defaultMeals =
        MutableStateFlow<UiState<List<SearchMeal>>>(UiState.Initial)
    val defaultMeals = _defaultMeals.asStateFlow()

    init {
        fetchDefaultMeals()
        fetchLoggedMeals()
    }

    fun fetchLoggedMeals() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _loggedMeals.value = UiState.Loading
                val response = mealRepo.getLoggedMeal()
                _loggedMeals.value = UiState.Success(response)
            } catch (e: Exception) {
                Log.e("Main View Model -> fetchLoggedMeals", e.message.toString())
//                _loggedMeals.value = UiState.Error(e.message ?: "Something went wrong")
                _loggedMeals.value = UiState.Success(data = emptyList())
            }
        }
    }

    fun logMeals(meals: List<SearchMeal>) {

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val logMeals = meals.map {
                    LoggedMealRequest(
                        userId = UUID.fromString(SupabaseClient.client.auth.currentUserOrNull()?.id),
                        mealId = it.meal.id,
                        servingSize = it.servingSize,
                        goal = selectedGoal.value.value?.title ?: "MAINTAIN"
                    )
                }
                mealRepo.logMeals(logMeals)
            } catch (e: Exception) {
                Log.e("Main View Model -> insertMeals", e.message.toString())
            }
        }
    }

    fun fetchDefaultMeals() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _defaultMeals.value = UiState.Loading
                val meals = mealRepo.getMeals().map { meal -> SearchMeal(meal = meal.copy()) }
                _defaultMeals.value = UiState.Success(meals)

            } catch (e: Exception) {
                _defaultMeals.value = UiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun toggleSelectMeal(id: UUID) {

        _defaultMeals.update { searchMealStatus ->
            val current = searchMealStatus as? UiState.Success ?: return@update searchMealStatus
            val updated = current.data.map { meal ->
                if (meal.meal.id != id) meal
                else meal.copy(isSelected = !meal.isSelected)
            }
            UiState.Success(updated)
        }

    }

    fun incrementServingSize(id: UUID) {
        _defaultMeals.update { searchMealState ->
            val current = searchMealState as? UiState.Success ?: return@update searchMealState
            val updated = current.data.map { meal ->
                if (meal.meal.id != id) meal
                else meal.copy(servingSize = meal.servingSize + 1)
            }
            UiState.Success(updated)

        }
    }

    fun decrementServingSize(id: UUID) {
        _defaultMeals.update { mealState ->
            val current = mealState as? UiState.Success ?: return@update mealState
            val updated = current.data.map { meal ->
                if (meal.meal.id != id) meal
                else meal.copy(
                    servingSize = meal.servingSize - 1,
                    isSelected = meal.servingSize - 1 > 0
                )
            }
            UiState.Success(updated)

        }
    }

    fun incrementCalorieGoal() {
        _selectedCalories.update { it + 100 }
    }

    fun decrementCalorieGoal() {
        _selectedCalories.update { it - 100 }
    }

    fun incrementProteinGoal() {
        _selectedProtein.update { it + 10 }
    }

    fun decrementProteinGoal() {
        _selectedProtein.update { it - 10 }
    }

    fun caloriesQuickSelected(calories: Int) {
        _selectedCalories.update { calories }
    }

    fun proteinQuickSelected(protein: Int) {
        _selectedProtein.update { protein }
    }


    fun signInWithGoogle(idToken: String, rawNonce: String) {
        viewModelScope.launch {
            _googleAuthState.update {
                it.copy(isLoading = true, errorMessage = null)
            }
            runCatching {
                SupabaseClient.client.auth.signInWith(IDToken) {
                    this.idToken = idToken
                    this.provider = Google
                    this.nonce = rawNonce
                }
            }.onSuccess {
                _googleAuthState.update { it.copy(isLoading = false) }
            }.onFailure { err ->
                _googleAuthState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Supabase Google sign-in failed"
                    )
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            runCatching { SupabaseClient.client.auth.signOut() }
        }
    }


}