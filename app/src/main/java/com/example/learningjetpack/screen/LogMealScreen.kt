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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.BottomAppBar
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.learningjetpack.data.SearchMeal
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogMealScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onMealsLogged: () -> Unit,
    searchedMeals: List<SearchMeal>,
    onMealAdded: (UUID) -> Unit,
    onServingSizeIncremented: (UUID) -> Unit,
    onServingSizeDecremented: (UUID) -> Unit,
    onBack: () -> Unit
) {

    val selectedMeals = searchedMeals.filter { it.isSelected }
    val totalCalories = selectedMeals.sumOf { it.meal.calories * it.servingSize }
    val totalProtein = selectedMeals.sumOf { it.meal.protein * it.servingSize }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("12th Sept 2026") },
                actions = {
                    TextButton(onClick = onMealsLogged) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (selectedMeals.isNotEmpty()) {
                                Text("Log Meal")
                                Text("${totalCalories / totalProtein} kcal/g")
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
                            imageVector = Icons.Rounded.Star,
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
                                        IconButton(onClick = {
                                            onServingSizeDecremented.invoke(
                                                searchMeal.meal.id
                                            )
                                        }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Edit ${searchMeal.meal.title}"
                                            )
                                        }
                                        Text(
                                            text = "${searchMeal.servingSize}",
                                            fontSize = 24.sp
                                        )
                                        IconButton(onClick = {
                                            onServingSizeIncremented.invoke(
                                                searchMeal.meal.id
                                            )
                                        }) {

                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = "Edit ${searchMeal.meal.title}"
                                            )
                                        }
                                    }
                                } else {
                                    IconButton(onClick = { onMealAdded.invoke(searchMeal.meal.id) }) {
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


//@Preview(
//    name = "Empty List",
//    showBackground = true
//)
//@Composable
//private fun LogMealScreenEmptyListPreview() {
//    LearningjetpackTheme {
//        LogMealScreen(
//            "gun",
//            {},
//            listOf(),
//            onMealAdded = {},
//            onServingSizeDecremented = {},
//            onServingSizeIncremented = {})
//    }
//}
//
//@Preview(
//    name = "Populated List",
//    showBackground = true
//)
//@Composable
//private fun LogMealScreenPopulatedListPreview() {
//    LearningjetpackTheme {
//        LogMealScreen(
//            "salmon", { }, listOf(
//                LoggedMeal(
//                    id = 0,
//                    title = "Salmon",
//                    protein = 34,
//                    calories = 56,
//                    timestamp = Instant.now()
//                ),
//                LoggedMeal(
//                    id = 1,
//                    title = "gun",
//                    protein = 34,
//                    calories = 56,
//                    timestamp = Instant.now()
//                ),
//            )
//        )
//    }
//}