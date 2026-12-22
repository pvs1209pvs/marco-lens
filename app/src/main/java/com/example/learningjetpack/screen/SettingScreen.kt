@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.learningjetpack.screen

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.learningjetpack.data.GoalResponse
import com.example.learningjetpack.data.NutritionGoal
import com.example.learningjetpack.data.Target


@Composable
fun SettingScreen(
    selectedGoal: GoalResponse,
    goals: List<NutritionGoal>,
    calorieValues: List<Int>,
    proteinValues: List<Int>,
    onGoalSelected: (Target) -> Unit,
    onCaloriesIncremented: () -> Unit,
    onCaloriesDecremented: () -> Unit,
    onProteinIncremented: () -> Unit,
    onProteinDecremented: () -> Unit,
    onCaloriesQuickSelected: (Int) -> Unit,
    onProteinQuickSelected: (Int) -> Unit,
    onGoalSaved: () -> Unit,
    onSignOut: () -> Unit,
) {


    Scaffold(
        topBar = { TopAppBar(title = { Text("Profile") }) },
        bottomBar = {
            BottomAppBar {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        modifier = Modifier.fillMaxWidth(0.75f),
                        onClick = onGoalSaved
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize)
                        )
                        Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                        Text("Save & Apply")
                    }
                }
            }
        }

    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {

            ListItem(
                leadingContent = { Text("PS") },
                headlineContent = { Text("Paramvir Singh") },
                supportingContent = { Text("paramsingh9999@proton.me") },
                trailingContent = {

                    IconButton(onClick = onSignOut) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ExitToApp,
                            contentDescription = null
                        )
                    }
                }
            )

            Text(text = "Nutrition Goal")
            goals.forEach { goal ->
                ListItem(
                    modifier = Modifier.clickable(
                        onClick = { onGoalSelected.invoke(goal.target) }
                    ),
                    headlineContent = { Text(text = goal.title) },
                    supportingContent = { Text(text = goal.ratio) },
                    trailingContent = {
                        RadioButton(
                            selected = goal.target == selectedGoal.target,
                            onClick = { onGoalSelected(goal.target) }
                        )
                    }
                )
            }

            Text(text = "Metric Targets")
            MetricTarget(
                modifier = Modifier.fillMaxWidth(),
                currentValue = selectedGoal.calories,
                preDefinedValue = calorieValues,
                valueUnit = "kcal",
                onDecrementPressed = onCaloriesDecremented,
                onIncrementedPressed = onCaloriesIncremented,
                onPredefinedSelected = { onCaloriesQuickSelected(it) }
            )
            MetricTarget(
                modifier = Modifier.fillMaxWidth(),
                currentValue = selectedGoal.protein,
                preDefinedValue = proteinValues,
                valueUnit = "g",
                onDecrementPressed = onProteinDecremented,
                onIncrementedPressed = onProteinIncremented,
                onPredefinedSelected = { onProteinQuickSelected(it) }
            )

        }
    }
}


@Composable
fun MetricTarget(
    modifier: Modifier = Modifier,
    currentValue: Int,
    preDefinedValue: List<Int>,
    valueUnit: String,
    onIncrementedPressed: () -> Unit,
    onDecrementPressed: () -> Unit,
    onPredefinedSelected: (Int) -> Unit
) {

    Column(
        modifier = modifier.border(
            width = 1.dp,
            color = Color.Green,
            shape = RoundedCornerShape(8.dp)
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDecrementPressed) {
                Icon(Icons.Rounded.Clear, contentDescription = null)
            }

            Text(text = currentValue.toString())
            Text(text = valueUnit)

            IconButton(onClick = onIncrementedPressed) {
                Icon(Icons.Rounded.Add, contentDescription = null)
            }

        }
        Row {
            preDefinedValue.forEach { preDefined ->
                TextButton(onClick = { onPredefinedSelected.invoke(preDefined) }) {
                    Text(preDefined.toString())
                }
            }
        }
    }

}