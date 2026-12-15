package com.example.studyplanner.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studyplanner.data.holidays.HOLIDAY_COUNTRY_NAME
import com.example.studyplanner.data.holidays.Holiday

/**
 * The Holidays screen: this year's public holidays, downloaded from the web.
 *
 * Like the other screens it only renders the state it is given and reports
 * taps through callbacks. It never sees Retrofit, the repository or the
 * NavController (Retrofit deck exit question: "why should EventsScreen
 * receive state rather than a Retrofit service?").
 *
 * @param uiState which of the four states to draw
 * @param year    shown in the heading, e.g. "France, 2026"
 * @param onRetry the Retry button on the error state
 * @param onBack  the ← arrow (the phone's Back gesture does the same)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolidaysScreen(
    uiState: HolidaysUiState,
    year: Int,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            // Same visible Back arrow as the Edit screen (Navigation Compose
            // deck, slide "Events can provide an explicit Back action").
            TopAppBar(
                title = { Text("Public holidays") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "$HOLIDAY_COUNTRY_NAME, $year",
                style = MaterialTheme.typography.titleMedium
            )

            // Exactly one of the four states is drawn.
            when (uiState) {

                HolidaysUiState.Loading -> {
                    CircularProgressIndicator()
                    Text(
                        text = "Loading holidays...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                HolidaysUiState.Empty -> Text(
                    text = "No public holidays found for $HOLIDAY_COUNTRY_NAME in $year.",
                    style = MaterialTheme.typography.bodyMedium
                )

                is HolidaysUiState.Error -> {
                    Text(
                        text = uiState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(onClick = onRetry) {
                        Text("Retry")
                    }
                }

                is HolidaysUiState.Content -> LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.holidays) { holiday ->
                        HolidayRow(holiday)
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

/** One holiday: the date, the name, and the local name when it differs. */
@Composable
private fun HolidayRow(holiday: Holiday) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = holiday.dateLabel,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = holiday.name,
            style = MaterialTheme.typography.bodyLarge
        )
        if (holiday.localName != null) {
            Text(
                text = holiday.localName,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/** Previews of two states, checked without the emulator or the network. */
@Preview(showBackground = true)
@Composable
private fun HolidaysContentPreview() {
    HolidaysScreen(
        uiState = HolidaysUiState.Content(
            listOf(
                Holiday("Thu 1 Jan", "New Year's Day", "Jour de l'an"),
                Holiday("Fri 25 Dec", "Christmas Day", "Noël")
            )
        ),
        year = 2026,
        onRetry = { },
        onBack = { }
    )
}

@Preview(showBackground = true)
@Composable
private fun HolidaysErrorPreview() {
    HolidaysScreen(
        uiState = HolidaysUiState.Error("No internet connection. Check it and try again."),
        year = 2026,
        onRetry = { },
        onBack = { }
    )
}
