package com.example.learningjetpack.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.learningjetpack.UiState
import com.example.learningjetpack.data.GoalResponse
import com.example.learningjetpack.data.Meal
import com.example.learningjetpack.data.SearchMeal
import com.example.learningjetpack.data.Target
import com.example.learningjetpack.ui.theme.LearningjetpackTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import java.util.Locale
import java.util.UUID
import kotlin.time.Clock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogMealScreen(
    goal: GoalResponse,
    query: String,
    onQueryChange: (String) -> Unit,
    onMealsLogged: () -> Unit,
    searchedMeals: List<SearchMeal>,
    onMealAdded: (UUID) -> Unit,
    onServingSizeIncremented: (UUID) -> Unit,
    onServingSizeDecremented: (UUID) -> Unit,
    onBack: () -> Unit,
    selectedDate: LocalDate,
    logMealsMutation: UiState<Unit>,
    onLogMealsMutationComplete: () -> Unit
) {

    val selectedMeals = searchedMeals.filter { it.isSelected }


    val avgRating =
        selectedMeals.sumOf { it.meal.rating(goal.target) * it.servingSize * it.meal.calories } / selectedMeals.sumOf { it.meal.calories * it.servingSize }

    val avgRatingFormatted = String.format(Locale.getDefault(), "%.1f", avgRating)

    val displayDateFormatter = LocalDate.Format {
        day(padding = Padding.NONE)
        char(' ')
        monthName(MonthNames.ENGLISH_ABBREVIATED)
        char(' ')
        year()
    }

    LaunchedEffect(logMealsMutation) {
        if (logMealsMutation is UiState.Success) {
            onLogMealsMutationComplete()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(selectedDate.format(displayDateFormatter)) },
                actions = {
                    if (selectedMeals.isNotEmpty()) {
                        when (logMealsMutation) {
                            is UiState.Loading -> CircularProgressIndicator()
                            is UiState.Initial,
                            is UiState.Error,
                            is UiState.Success -> TextButton(onClick = onMealsLogged) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Log Meal")
                                    Text(avgRatingFormatted)
                                }
                            }
                        }

                    }
                }, navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                })
        },
        bottomBar = {
            BottomAppBar(modifier = Modifier.imePadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextField(
                        modifier = Modifier.weight(1f),
                        value = query,
                        onValueChange = onQueryChange,
                        shape = CircleShape,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null
                            )
                        },
                        placeholder = { Text("Search...") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            errorIndicatorColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                    )
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {

            if (searchedMeals.isEmpty()) Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(text = "Nothing matches your search result.")
            }
            else
                LazyColumn {
                    items(
                        items = searchedMeals,
                        key = { searchMeal -> searchMeal.meal.id }
                    ) { searchMeal ->
                        ListItem(
                            headlineContent = { Text(searchMeal.meal.title) },
                            supportingContent = {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("${searchMeal.meal.protein}g")
                                    Text("${searchMeal.meal.calories} kcal")
                                }
                            },
                            trailingContent = {

                                if (searchMeal.isSelected) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onServingSizeDecremented(searchMeal.meal.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Remove,
                                                contentDescription = "Edit ${searchMeal.meal.title}"
                                            )
                                        }
                                        Text(
                                            text = "${searchMeal.servingSize}",
                                            fontSize = 24.sp
                                        )
                                        IconButton(onClick = {
                                            onServingSizeIncremented(searchMeal.meal.id)
                                        }) {

                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = "Edit ${searchMeal.meal.title}"
                                            )
                                        }
                                    }
                                } else {
                                    IconButton(onClick = { onMealAdded(searchMeal.meal.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.AddCircle,
                                            contentDescription = "Edit ${searchMeal.meal.title}"
                                        )
                                    }
                                }


                            }
                        )
                    }

                }
        }
    }
}


@Preview(
    name = "Populated List",
    showBackground = true
)
@Composable
private fun LogMealScreenPopulatedListPreview() {
    LearningjetpackTheme {
        LogMealScreen(
            goal = GoalResponse(
                id = UUID.randomUUID(),
                userId = UUID.randomUUID(),
                target = Target.BULK,
                calories = 3000,
                protein = 150,
                createdAt = Clock.System.now(),
                updatedAt = Clock.System.now(),
            ),
            query = "salmon",
            onQueryChange = {},
            onMealsLogged = { },
            searchedMeals = listOf(
                SearchMeal(
                    meal = Meal(
                        id = UUID.randomUUID(),
                        title = "salmon",
                        description = "salmon",
                        protein = 34,
                        calories = 45,
                        createdAt = Clock.System.now()
                    ),
                    servingSize = 2.0,
                    isSelected = false
                ),
                SearchMeal(
                    meal = Meal(
                        id = UUID.randomUUID(),
                        title = "chips",
                        description = "chips",
                        protein = 34,
                        calories = 45,
                        createdAt = Clock.System.now()
                    ),
                    servingSize = 2.0,
                    isSelected = true
                ),
                SearchMeal(
                    meal = Meal(
                        id = UUID.randomUUID(),
                        title = "pizza",
                        description = "pizza",
                        protein = 34,
                        calories = 45,
                        createdAt = Clock.System.now()
                    ),
                    servingSize = 2.0,
                    isSelected = false
                )

            ),
            onMealAdded = {},
            onServingSizeIncremented = { TODO() },
            onServingSizeDecremented = {},
            onBack = {},
            selectedDate = Clock.System.now()
                .toLocalDateTime(TimeZone.currentSystemDefault()).date,
            logMealsMutation = UiState.Loading,
            onLogMealsMutationComplete = {}
        )
    }
}