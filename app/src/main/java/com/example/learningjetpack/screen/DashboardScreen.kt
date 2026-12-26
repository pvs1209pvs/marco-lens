package com.example.learningjetpack.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.learningjetpack.data.DashboardScreenState
import com.example.learningjetpack.data.GoalResponse
import com.example.learningjetpack.data.LoggedMeal
import com.example.learningjetpack.data.Meal
import com.example.learningjetpack.data.Target
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlin.math.log
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.time.toJavaInstant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    goal: GoalResponse,
    loggedMeals: List<LoggedMeal>,
    selectedDate: LocalDate,
    onTappedSelectedDate: (LocalDate) -> Unit,
    onPreviousDateSelected: () -> Unit,
    onNextDateSelected: () -> Unit,
    onSearchBarClick: () -> Unit,
    onHistoryPressed: () -> Unit,
) {

    var showDatePicker by remember { mutableStateOf(false) }

    val today = remember { Clock.System.todayIn(TimeZone.UTC) }

    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate.toEpochDays().days.inWholeMilliseconds,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val date = Instant.fromEpochMilliseconds(utcTimeMillis)
                    .toLocalDateTime(TimeZone.UTC).date
                return date <= today
            }
        }
    )


    val rating =
        loggedMeals.sumOf { it.meal.rating(goal.target) * it.servingSize * it.meal.calories } / loggedMeals.sumOf { it.meal.calories * it.servingSize }

    val displayDateFormatter = LocalDate.Format {
        day(padding = Padding.NONE)
        char(' ')
        monthName(MonthNames.ENGLISH_ABBREVIATED)
        char(' ')
        year()
    }


    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val newDate = Instant
                            .fromEpochMilliseconds(millis)
                            .toLocalDateTime(TimeZone.UTC)
                            .date
                        onTappedSelectedDate(newDate)
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }

            }
        ) { DatePicker(state = pickerState) }
    }


    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                title = {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onPreviousDateSelected) {
                            Icon(
                                Icons.Rounded.ChevronLeft,
                                contentDescription = "previous date"
                            )
                        }

                        TextButton(onClick = { showDatePicker = true }) {
                            Text(
                                text = selectedDate.format(displayDateFormatter),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        IconButton(onClick = onNextDateSelected) {
                            Icon(
                                Icons.Rounded.ChevronRight,
                                contentDescription = "next date"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar(modifier = Modifier.imePadding()) {
                Box(modifier = Modifier.padding(8.dp)) {
                    TextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = "",
                        onValueChange = {},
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
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(onClick = onSearchBarClick)
                    )
                }


            }
        }) { innerPadding ->

        if (loggedMeals.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "You don't have any logged meals",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(top = 8.dp, start = 12.dp, end = 12.dp),
        ) {


            item(key = "daily-summary") {
                DailySummary(rating, goal)
            }

            item(key = "logged-meals-header") {
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    headlineContent = { Text("${loggedMeals.size} items logged") },
                    trailingContent = {
                        TextButton(onClick = onHistoryPressed) {
                            Text("History")
                            Spacer(modifier = Modifier.size(8.dp))
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null
                            )
                        }
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.size(8.dp))
            }



            items(
                items = loggedMeals,
                key = { loggedMeal -> loggedMeal.id }
            ) { loggedMeal ->
                val formattedSingleMealRating =
                    String.format(
                        Locale.getDefault(),
                        "%.1f",
                        loggedMeal.meal.rating(goal.target)
                    )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Spacer(modifier = Modifier.size(4.dp))
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            leadingContent = {
                                Text(text = formattedSingleMealRating)
                            },
                            headlineContent = { Text(loggedMeal.meal.title) },
                            supportingContent = {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Protein: ${loggedMeal.meal.protein} g")
                                    Text("Calories: ${loggedMeal.meal.calories} kcal")
                                    Text("${loggedMeal.servingSize} Serving")
                                }
                            },
                            trailingContent = {
                                Text(text = loggedMeal.createdAt.toDisplayTime())
                            }
                        )
                    }

                }


            }

        }


    }

}

fun Instant.toDisplayTime(zoneId: ZoneId = ZoneId.systemDefault()): String =
    this.toJavaInstant()
        .atZone(zoneId)
        .format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
//        .lowercase(Locale.ENGLISH)


@Composable
fun DailySummary(rating: Double, goal: GoalResponse) {

    val formattedRating = String.format(Locale.getDefault(), "%.1f", rating)

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DailyMetric("Today's Rating", formattedRating, goal.target.name)
            Spacer(modifier = Modifier.size(24.dp))
            Column {
                Macro(
                    label = "Protein",
                    labelUnit = "g",
                    currentValue = 120,
                    targetValue = goal.protein
                )
                Spacer(modifier = Modifier.size(16.dp))
                Macro(
                    label = "Calories",
                    labelUnit = "kal",
                    currentValue = 800,
                    targetValue = goal.calories
                )
            }
        }
    }
}

@Composable
fun DailyMetric(label: String, value: String, goal: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = goal,
            style = MaterialTheme.typography.titleSmall
        )
    }
}

@Composable
fun Macro(label: String, labelUnit: String, currentValue: Int, targetValue: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.titleSmall)
            Text(
                text = "${currentValue}${labelUnit} / ${targetValue}${labelUnit}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            progress = { (currentValue * 1f) / targetValue },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "${targetValue - currentValue}${labelUnit} left",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }

}

@Preview(name = "Happy")
@Composable
fun DashboardScreenPreview() {

    val state = DashboardScreenState(
        goal = GoalResponse(
            id = UUID.randomUUID(),
            userId = UUID.randomUUID(),
            target = Target.BULK,
            calories = 3000,
            protein = 150,
            createdAt = Clock.System.now(),
            updatedAt = Clock.System.now(),
        ),
        loggedMeals = listOf(
            LoggedMeal(
                id = UUID.randomUUID(),
                meal = Meal(
                    id = UUID.randomUUID(),
                    title = "Pizza",
                    description = "Pizza",
                    protein = 34,
                    calories = 200,
                    createdAt = Clock.System.now()
                ),
                servingSize = 2.0,
                goal = Target.BULK.name,
                createdAt = Clock.System.now()
            ),
            LoggedMeal(
                id = UUID.randomUUID(),
                meal = Meal(
                    id = UUID.randomUUID(),
                    title = "Pizza",
                    description = "Pizza",
                    protein = 34,
                    calories = 200,
                    createdAt = Clock.System.now()
                ),
                servingSize = 2.0,
                goal = Target.BULK.name,
                createdAt = Clock.System.now()
            )

        ),
        selectedDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    )

    DashboardScreen(
        goal = state.goal,
        loggedMeals = state.loggedMeals,
        selectedDate = state.selectedDate,
        onTappedSelectedDate = {},
        onPreviousDateSelected = {},
        onNextDateSelected = {},
        onSearchBarClick = {},
        onHistoryPressed = {},
    )
}

@Preview(name = "No logged meals")
@Composable
fun DashboardScreenEmptyLoggedMealsPreview() {

    val state = DashboardScreenState(
        goal = GoalResponse(
            id = UUID.randomUUID(),
            userId = UUID.randomUUID(),
            target = Target.BULK,
            calories = 3000,
            protein = 150,
            createdAt = Clock.System.now(),
            updatedAt = Clock.System.now(),
        ),
        loggedMeals = listOf(),
        selectedDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    )

    DashboardScreen(
        goal = state.goal,
        loggedMeals = state.loggedMeals,
        selectedDate = state.selectedDate,
        onTappedSelectedDate = {},
        onPreviousDateSelected = {},
        onNextDateSelected = {},
        onSearchBarClick = {},
        onHistoryPressed = {},
    )
}
