package com.example.learningjetpack.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

val periodOptions = listOf("Daily", "Weekly", "Monthly", "Yearly")
val filterOptions = listOf("High Protein", "Under 500 kcal", "Dairy-Free", "Spicy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen() {

    var selectedPeriod by remember { mutableIntStateOf(0) }
    var selectedFilter by remember { mutableStateOf(setOf<String>()) }

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "History & Trends") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SingleChoiceSegmentedButtonRow {
                periodOptions.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = index == selectedPeriod,
                        onClick = { selectedPeriod = index },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = periodOptions.size
                        )
                    ) {
                        Text(label)
                    }
                }
            }

            Text(text = "History")

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                filterOptions.forEach { label ->
                    val isSelected = label in selectedFilter
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedFilter =
                                if (isSelected) selectedFilter - label
                                else selectedFilter + label
                        },
                        label = { Text(label) },
                        leadingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Done,
                                    contentDescription = null,
                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                )
                            }
                        } else {
                            null
                        }
                    )
                }
            }

        }
    }
}