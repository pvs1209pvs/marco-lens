package com.example.learningjetpack

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.learningjetpack.data.GoalResponse
import com.example.learningjetpack.data.LoggedMeal
import com.example.learningjetpack.data.LoggedMealRequest
import com.example.learningjetpack.data.NutritionGoal
import com.example.learningjetpack.data.SearchMeal
import com.example.learningjetpack.data.Target
import com.example.learningjetpack.repo.MealRepo
import com.example.learningjetpack.screen.FilterPeriod
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.IDToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import java.time.ZoneId
import java.util.UUID
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

class MainViewModel(private val mealRepo: MealRepo) : ViewModel() {

    private val _loggedMeals = MutableStateFlow<UiState<List<LoggedMeal>>>(UiState.Initial)
    val loggedMeals = _loggedMeals.asStateFlow()

    private val _nutritionGoals = MutableStateFlow(
        listOf(
            NutritionGoal(
                target = Target.CUT,
                title = "Cut",
                description = "Cut",
                ratio = "9.5 kcal per 1 g of protein",
                isSelected = false
            ),
            NutritionGoal(
                target = Target.MAINTAIN,
                title = "Maintain",
                description = "Maintain",
                ratio = "12 kcal per 1 g of protein",
                isSelected = true
            ),
            NutritionGoal(
                target = Target.BULK,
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


    private val _selectedGoal = MutableStateFlow<UiState<GoalResponse>>(UiState.Initial)
    val selectedGoal = _selectedGoal.asStateFlow()

    private val _googleAuthState =
        MutableStateFlow(UIState(value = AuthState.LOGGED_OUT, isLoading = true))
    val googleAuthState = _googleAuthState.asStateFlow()

    private val _selectedPeriod = MutableStateFlow(FilterPeriod.WEEK_AGO)
    val selectedPeriod = _selectedPeriod.asStateFlow()

    private var _defaultMeals =
        MutableStateFlow<UiState<List<SearchMeal>>>(UiState.Initial)
    val defaultMeals = _defaultMeals.asStateFlow()


    init {
        fetchDefaultMeals()
        fetchLoggedMeals()
    }


    fun fetchSelectedGoal() {
        viewModelScope.launch(Dispatchers.IO) {
            _selectedGoal.value = UiState.Loading
            val authUserId = UUID.fromString(SupabaseClient.client.auth.currentUserOrNull()?.id)
            val response = mealRepo.fetchGoal(authUserId)
            _selectedGoal.value = UiState.Success(data = response)
        }
    }

    fun fetchLoggedMeals() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _loggedMeals.value = UiState.Loading
                val response = mealRepo.getLoggedMeal()
                _loggedMeals.value = UiState.Success(response)
            } catch (e: Exception) {
                Log.e("Main View Model -> fetchLoggedMeals", e.message.toString())
                _loggedMeals.value = UiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    private val _selectedDate = MutableStateFlow(Clock.System.todayIn(TimeZone.UTC))
    val selectedDate = _selectedDate.asStateFlow()

    private val zoneId = ZoneId.systemDefault()
    private val timeZone = TimeZone.of(zoneId.toString())


    val range = _selectedPeriod.map {

        val now = LocalDateTime(
            year = 2026,
            month = 2,
            day = 28,
            hour = 20,
            minute = 10,
            second = 10
        )

        val to = now
            .date
            .plus(DatePeriod(days = 1))
            .atStartOfDayIn(timeZone)

        val from = to
            .toLocalDateTime(timeZone)
            .date
            .minus((DatePeriod(days = it.daysAgo)))
            .atStartOfDayIn(timeZone)

        from..to

    }

    val historyFromTo = range.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val mealsHistory = range
        .flatMapLatest {
            flow {
                // val start = Clock.System.now()
                val response = mealRepo.mealsLogsAgo(it.start, it.endInclusive)
                emit(UiState.Success(response))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val dailyLogs = _selectedDate
        .map {
            val from = it.atStartOfDayIn(TimeZone.UTC)
            val to = from.plus(1.days)
            from..to
        }.flatMapLatest {
            flow {
                val response = mealRepo.mealsLogsAgo(it.start, it.endInclusive)
                emit(UiState.Success(response))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading
        )


    fun updateFilterPeriod(period: FilterPeriod) {
        _selectedPeriod.update { period }
    }

    fun updateSelectedDate(localDate: kotlinx.datetime.LocalDate) {
        _selectedDate.update { localDate }
    }

    fun updateToPreviousDate() {
        _selectedDate.update { it.minus(DatePeriod(days = 1)) }
    }

    fun updateToNextDate() {
        _selectedDate.update { it.plus(DatePeriod(days = 1)) }

    }


    fun selectGoal(target: Target) {
        _selectedGoal.update {
            val current = it as? UiState.Success ?: return@update it
            val updated = current.data.copy(target = target)
            UiState.Success(updated)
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
                        goal = (selectedGoal.value as UiState.Success).data.target.name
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
                val meals = mealRepo.getMeals().map { meal -> SearchMeal(meal = meal) }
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
            val updated = current.data.map { searchMeal ->
                if (searchMeal.meal.id != id) searchMeal
                else searchMeal.copy(servingSize = searchMeal.servingSize + 1)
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
        _selectedGoal.update {
            val current = it as? UiState.Success ?: return@update it
            val updated = current.data.copy(calories = current.data.calories + 100)
            UiState.Success(updated)

        }
    }

    fun decrementCalorieGoal() {
        _selectedGoal.update {
            val current = it as? UiState.Success ?: return@update it
            val updated = current.data.copy(calories = current.data.calories - 100)
            UiState.Success(updated)
        }
    }

    fun incrementProteinGoal() {
        _selectedGoal.update {
            val current = it as? UiState.Success ?: return@update it
            val updated = current.data.copy(protein = current.data.protein + 10)
            UiState.Success(updated)
        }
    }

    fun decrementProteinGoal() {
        _selectedGoal.update {
            val current = it as? UiState.Success ?: return@update it
            val updated = current.data.copy(protein = current.data.protein - 10)
            UiState.Success(updated)
        }
    }

    fun caloriesQuickSelected(calories: Int) {
        _selectedGoal.update {
            val current = it as? UiState.Success ?: return@update it
            val updated = current.data.copy(calories = calories)
            UiState.Success(updated)
        }
    }

    fun proteinQuickSelected(protein: Int) {
        _selectedGoal.update {
            val current = it as? UiState.Success ?: return@update it
            val updated = current.data.copy(protein = protein)
            UiState.Success(updated)
        }
    }


    fun signInWithGoogle(idToken: String, rawNonce: String) {
        viewModelScope.launch(Dispatchers.IO) {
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
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                SupabaseClient.client.auth.signOut()
            }
        }
    }

    fun saveGoal() {
        viewModelScope.launch(Dispatchers.IO) {
            val current = _selectedGoal.value as? UiState.Success ?: return@launch
            _selectedGoal.value = UiState.Loading
            val response = mealRepo.updateGoal(current.data)
            _selectedGoal.value = UiState.Success(response)
        }
    }


}