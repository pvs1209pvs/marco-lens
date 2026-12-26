package com.example.learningjetpack

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.learningjetpack.screen.DashboardScreen
import com.example.learningjetpack.screen.LogMealScreen
import com.example.learningjetpack.repo.MealRepo
import com.example.learningjetpack.screen.HistoryScreen
import com.example.learningjetpack.screen.LoginScreen
import com.example.learningjetpack.screen.SettingScreen
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlin.collections.filter

data class TopLevelRoute<T : Any>(val route: T, val label: String, val icon: ImageVector)

val topLevelRoutes = listOf(
    TopLevelRoute(DashboardRoute, "Home", Icons.Rounded.Home),
    TopLevelRoute(LogMealRoute, "Log", Icons.Rounded.Create),
    TopLevelRoute(SettingRoute, "Settings", Icons.Rounded.Settings)
)

fun NavController.navigateTopLevel(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}


enum class AuthState {
    LOGGED_IN, LOGGED_OUT
}

@Composable
fun AppRoot() {

    val vm: MainViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                MainViewModel(mealRepo = MealRepo())
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val sessionStatus by SupabaseClient
        .client
        .auth
        .sessionStatus
        .collectAsStateWithLifecycle(initialValue = SessionStatus.Initializing)

    val isLoggedIn = sessionStatus is SessionStatus.Authenticated

    val start = when (sessionStatus) {
        is SessionStatus.Authenticated -> DashboardRoute
        is SessionStatus.NotAuthenticated,
        is SessionStatus.RefreshFailure,
        is SessionStatus.Initializing -> LoginRoute
    }


    Scaffold(

        bottomBar = {
            if (isLoggedIn)
                NavigationBar {
                    topLevelRoutes.forEach { top ->
                        NavigationBarItem(
                            selected = currentDestination?.hierarchy
                                ?.any { it.hasRoute(top.route::class) } == true,
                            onClick = {
                                navController.navigate(top.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(top.icon, contentDescription = top.label) },
                            label = { Text(top.label) }
                        )
                    }
                }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = start,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {

            composable<DashboardRoute> {

                val state by vm.dashboardScreenState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    vm.fetchSelectedGoal()
                }

                when (val current = state) {
                    is UiState.Success -> {
                        DashboardScreen(
                            goal = current.data.goal,
                            loggedMeals = current.data.loggedMeals,
                            onSearchBarClick = { navController.navigateTopLevel(LogMealRoute) },
                            onHistoryPressed = { navController.navigate(HistoryRoute) },
                            selectedDate = current.data.selectedDate,
                            onTappedSelectedDate = { vm.updateSelectedDate(it) },
                            onPreviousDateSelected = { vm.updateToPreviousDate() },
                            onNextDateSelected = { vm.updateToNextDate() }
                        )
                    }

                    is UiState.Initial,
                    is UiState.Loading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }

                    is UiState.Error -> Text(text = current.message)

                }


            }

            composable<LogMealRoute> {

                val loggedMealsScreenState by vm.loggedMealsScreenState.collectAsStateWithLifecycle()
                val logMealsMutation by vm.logMealsMutation.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    vm.fetchDefaultMeals()
                }

                when (val current = loggedMealsScreenState) {
                    is UiState.Success -> {

                        var query by rememberSaveable { mutableStateOf("") }

                        val meals = current.data.defaultMeal

                        val filteredMeals = remember(query, meals) {
                            meals.filter { it.meal.title.contains(query, ignoreCase = true) }
                        }

                        LogMealScreen(
                            goal = current.data.goal,
                            selectedDate = current.data.selectedDate,
                            query = query,
                            searchedMeals = filteredMeals,
                            onQueryChange = { newValue -> query = newValue },
                            onMealsLogged = {
                                val selectedMeals = filteredMeals.filter { it.isSelected }
                                vm.logMeals(selectedMeals)
                            },
                            onMealAdded = { id -> vm.toggleSelectMeal(id) },
                            onServingSizeIncremented = { id -> vm.incrementServingSize(id) },
                            onServingSizeDecremented = { id -> vm.decrementServingSize(id) },
                            onBack = { navController.popBackStack() },
                            logMealsMutation = logMealsMutation,
                            onLogMealsMutationComplete = {
                                navController.popBackStack()
                                vm.resetLogMealMutation()
                            }
                        )

                    }

                    UiState.Initial,
                    UiState.Loading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }

                    is UiState.Error -> Text(text = current.message)

                }

            }

            composable<SettingRoute> {

                val nutritionGoals by vm.nutritionGoals.collectAsStateWithLifecycle()
                val caloriesValues by vm.calorieValues.collectAsStateWithLifecycle()
                val proteinValues by vm.proteinValues.collectAsStateWithLifecycle()
                val selectedGoal by vm.selectedGoal.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    vm.fetchSelectedGoal()
                }

                when (val current = selectedGoal) {
                    is UiState.Success -> {
                        SettingScreen(
                            goals = nutritionGoals,
                            selectedGoal = current.data,
                            calorieValues = caloriesValues,
                            proteinValues = proteinValues,
                            onGoalSelected = { vm.selectGoal(it) },
                            onCaloriesIncremented = { vm.incrementCalorieGoal() },
                            onCaloriesDecremented = { vm.decrementCalorieGoal() },
                            onProteinIncremented = { vm.incrementProteinGoal() },
                            onProteinDecremented = { vm.decrementProteinGoal() },
                            onProteinQuickSelected = { vm.proteinQuickSelected(it) },
                            onCaloriesQuickSelected = { vm.caloriesQuickSelected(it) },
                            onGoalSaved = { vm.saveGoal() },
                            onSignOut = { vm.signOut() }
                        )

                    }

                    UiState.Initial,
                    UiState.Loading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }

                    is UiState.Error -> Text(text = current.message)

                }


            }

            composable<HistoryRoute> {

                val history by vm.mealsHistory.collectAsStateWithLifecycle()
                val selectedPeriod by vm.selectedPeriod.collectAsStateWithLifecycle()
                val fromTo by vm.historyFromTo.collectAsStateWithLifecycle()

                when (val current = history) {
                    is UiState.Success -> {
                        HistoryScreen(
                            history = current.data,
                            selectedPeriod = selectedPeriod,
                            onFilterSelected = { vm.updateFilterPeriod(it) },
                            fromTo = fromTo
                        )
                    }

                    UiState.Initial,
                    UiState.Loading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }

                    is UiState.Error -> Text(text = current.message)

                }


            }

            composable<LoginRoute> {

                val googlAuth by vm.googleAuthState.collectAsStateWithLifecycle()

                LoginScreen(
                    webClientId = "86695531765-a79996mt9epe40jg8b297jc4duaiptpi.apps.googleusercontent.com",
                    isLoading = googlAuth.isLoading,
                    onTokenReady = { idToken, rawNonce ->
                        vm.signInWithGoogle(idToken, rawNonce)
                    },
                    onError = { message -> Log.e("Login Screen", message) }
                )

            }


        }

        LaunchedEffect(isLoggedIn) {
            if (isLoggedIn) {
                navController.navigate(DashboardRoute) {
                    popUpTo<LoginRoute> { inclusive = true }
                    launchSingleTop = true
                }
            } else {
                navController.navigate(LoginRoute) {
                    popUpTo<LoginRoute> { inclusive = true }
                    launchSingleTop = true
                }
            }
        }

    }
}