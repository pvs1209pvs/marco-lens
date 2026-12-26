@file:OptIn(ExperimentalMaterial3Api::class)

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.learningjetpack.data.GoalResponse
import com.example.learningjetpack.data.NutritionGoal
import com.example.learningjetpack.data.Target
import java.util.UUID
import kotlin.time.Clock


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


    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,

        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                title = { Text("Profile") })
        },

    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
                .verticalScroll(scrollState),
        ) {

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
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
            }

            Spacer(modifier = Modifier.fillMaxWidth().size(16.dp))

            Text(
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                text = "Nutrition Goal"
            )

            Spacer(modifier = Modifier.size(4.dp))

            goals.forEach { goal ->
                Surface(
                    modifier = Modifier.padding(bottom = 4.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                ) {
                    ListItem(
                        modifier = Modifier.clickable(
                            onClick = { onGoalSelected.invoke(goal.target) }
                        ),
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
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
            }

            Spacer(modifier = Modifier.fillMaxWidth().size(16.dp))

            Text(
                style = MaterialTheme.typography.titleLarge,
                text = "Metric Targets"
            )

            Spacer(modifier = Modifier.size(4.dp))

            MetricTarget(
                title = "Daily Calorie Target",
                currentValue = selectedGoal.calories,
                preDefinedValue = calorieValues,
                valueUnit = "kcal/day",
                onDecrementPressed = onCaloriesDecremented,
                onIncrementedPressed = onCaloriesIncremented,
                onPredefinedSelected = { onCaloriesQuickSelected(it) }
            )

            Spacer(modifier = Modifier.size(4.dp))

            MetricTarget(
                title = "Daily Protein Target",
                currentValue = selectedGoal.protein,
                preDefinedValue = proteinValues,
                valueUnit = "g/day",
                onDecrementPressed = onProteinDecremented,
                onIncrementedPressed = onProteinIncremented,
                onPredefinedSelected = { onProteinQuickSelected(it) }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    modifier = Modifier.fillMaxWidth(),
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
}


@Composable
fun MetricTarget(
    title: String,
    currentValue: Int,
    preDefinedValue: List<Int>,
    valueUnit: String,
    onIncrementedPressed: () -> Unit,
    onDecrementPressed: () -> Unit,
    onPredefinedSelected: (Int) -> Unit
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                style = MaterialTheme.typography.titleMedium,
                text = title
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                FilledTonalIconButton(
                    shape = CircleShape,
                    onClick = onDecrementPressed
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = null)
                }

                Spacer(modifier = Modifier.size(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        style = MaterialTheme.typography.displaySmall,
                        text = currentValue.toString()
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(text = valueUnit)
                }
                Spacer(modifier = Modifier.size(8.dp))

                FilledTonalIconButton(
                    shape = CircleShape,
                    onClick = onIncrementedPressed
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                }

            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                preDefinedValue.forEach { preDefined ->
                    TextButton(onClick = { onPredefinedSelected.invoke(preDefined) }) {
                        Text(preDefined.toString())
                    }
                }
            }
        }
    }

}

@Preview
@Composable
fun SettingScreenPreview() {
    SettingScreen(
        selectedGoal = GoalResponse(
            id = UUID.randomUUID(),
            userId = UUID.randomUUID(),
            target = Target.MAINTAIN,
            calories = 2000,
            protein = 150,
            createdAt = Clock.System.now(),
            updatedAt = Clock.System.now()
        ),
        goals = listOf(
            NutritionGoal(
                target = Target.MAINTAIN,
                title = Target.MAINTAIN.name,
                description = Target.MAINTAIN.name,
                ratio = "maintain ratio",
                isSelected = false
            ),
            NutritionGoal(
                target = Target.CUT,
                title = Target.CUT.name,
                description = Target.CUT.name,
                ratio = "cut ratio",
                isSelected = false
            )

        ),
        calorieValues = listOf(1800, 2000, 2200, 2400, 2600),
        proteinValues = listOf(140, 150, 160, 180, 200),
        onGoalSelected = {},
        onCaloriesIncremented = {},
        onCaloriesDecremented = {},
        onProteinIncremented = {},
        onProteinDecremented = { },
        onCaloriesQuickSelected = {},
        onProteinQuickSelected = {},
        onGoalSaved = {},
        onSignOut = {}
    )

}