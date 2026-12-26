package com.example.learningjetpack.screen

import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.learningjetpack.data.LoggedMeal


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    loggedMeals: List<LoggedMeal>,
    onSearchBarClick: () -> Unit,
    onHistoryPressed: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Dashboardxx")
                        Text("12th Sept 2026")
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            item(key = "daily-summary") {
                DailySummary()
            }
            item(key = "logged-meals-header") {
                ListItem(
                    headlineContent = { Text("Logged Meals 12th Sept") },
                    supportingContent = { Text("${loggedMeals.size} items logged") },
                    trailingContent = {
                        TextButton(onClick = onHistoryPressed) {
                            Text("History")
                            Spacer(modifier = Modifier.size(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null
                            )
                        }
                    }
                )
            }

            if (loggedMeals.isEmpty()) {
                item {
                    Text(text = "You haven't logged any meals yet.")
                }
            } else {
                items(
                    items = loggedMeals,
                    key = { meal -> meal.id }
                ) { loggedMeal ->
                    ListItem(
                        headlineContent = { Text(loggedMeal.meal.title) },
                        supportingContent = {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("${loggedMeal.meal.protein}g")
                                Text("${loggedMeal.meal.calories} kcal")
                                Text("${loggedMeal.servingSize} Serving")
                            }
                        },
                        trailingContent = {
                            Row {
                                IconButton(onClick = {}) {
                                    Icon(
                                        imageVector = Icons.Rounded.Create,
                                        contentDescription = "Edit ${loggedMeal.meal.title}"
                                    )
                                }
                                IconButton(onClick = {}) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Delete ${loggedMeal.meal.title}"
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

@Composable
fun DailySummary() {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = Color.Green,
                    shape = RoundedCornerShape(size = 1.dp)
                )
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DailyMetric("Current Ratio", "9.6 kcal/g")
            DailyMetric("Protein Intake", "112 g")
            DailyMetric("Calories Consumed", "2000 kcal")
        }
        Row(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Protein Target")
            Text("112g / 140g")
        }
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            progress = { 0.5f },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Efficiency Target < 10 kcal/g")
            Text("28 g remaining")
        }
    }
}

@Composable
fun DailyMetric(label: String, value: String) {
    Column {
        Text(label)
        Text(value)
    }
}