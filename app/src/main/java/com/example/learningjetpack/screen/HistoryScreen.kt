package com.example.learningjetpack.screen


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.learningjetpack.data.LoggedMeal
import com.example.learningjetpack.data.Target
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.time.Instant
import kotlin.time.toJavaInstant

enum class FilterPeriod(val shortLabel: String, val daysAgo: Int) {
    WEEK_AGO("1W", 7),
    MONTH_AGO("1M", 30),
    MONTH_AGO_THREE("3M", 90),
    MONTH_AGO_SIX("6M", 180),
    YEAR_AGO("1Y", 365)
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    history: List<LoggedMeal>,
    selectedPeriod: FilterPeriod,
    onFilterSelected: (FilterPeriod) -> Unit,
    fromTo: ClosedRange<Instant>?
) {

    val listState = rememberLazyListState()

    // todo: pass selected goal
    val avgRating =
        history.sumOf { it.meal.rating(Target.BULK) * it.servingSize * it.meal.calories } / history.sumOf { it.meal.calories * it.servingSize }

    val kcalToGFormatted = String.format(
        Locale.getDefault(),
        "%.1f",
        avgRating
    )

    LaunchedEffect(selectedPeriod) {
        if (listState.firstVisibleItemIndex > 5) {
            listState.scrollToItem(5)       // instant jump close to the top
        }
        listState.animateScrollToItem(0)    // short, smooth finish
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Column {
                    Text(text = "History & Trends")
                    if (fromTo != null)
                        Text(formatRange(fromTo.start, fromTo.endInclusive))
                }
            })
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            LazyColumn(state = listState) {

                stickyHeader(key = "period_filters") {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            items(FilterPeriod.entries) { period ->
                                FilterChip(
                                    selected = period == selectedPeriod,
                                    onClick = { onFilterSelected(period) },
                                    label = { Text(period.shortLabel) }
                                )
                            }
                        }
                    }
                }

                item(key = "kpi_summary") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Avg Efficiency",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = kcalToGFormatted,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Logged Meals",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "${history.size} meals",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                items(items = history) { item ->

                    val formattedItemRating = String.format(
                        Locale.getDefault(),
                        "%.1f",
                        item.meal.rating(Target.BULK) // todo pass selected goal
                    )

                    ListItem(
                        headlineContent = { Text(item.meal.title) },
                        supportingContent = {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("${item.meal.calories} kcal")
                                Text("${item.meal.protein} g")
                                Text(formattedItemRating)
                            }
                        },
                        trailingContent = { Text(item.createdAt.toLocalText()) }
                    )
                }
            }

        }
    }
}

private val shortMonths = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

fun LocalDate.toDisplayDate(): String {
    val monthLabel = shortMonths[monthNumber - 1]
    return "$dayOfMonth $monthLabel $year"
}

fun formatRange(
    start: Instant,
    end: Instant,
    timeZone: TimeZone = TimeZone.currentSystemDefault()
): String {
    val startDate = start.toLocalDateTime(timeZone).date
    val endDate = end.toLocalDateTime(timeZone).date
    return "${startDate.toDisplayDate()} - ${endDate.toDisplayDate()}"
}

fun Instant.toLocalText(zone: ZoneId = ZoneId.systemDefault()): String = DateTimeFormatter
    .ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
    .withZone(zone)
    .format(this.toJavaInstant())