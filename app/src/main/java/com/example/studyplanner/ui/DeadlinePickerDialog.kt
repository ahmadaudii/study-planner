package com.example.studyplanner.ui

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable

/**
 * The "pick a deadline" pop-up, used by both the Add form and the Edit screen.
 *
 * It used to live inside AddTaskForm. The Edit screen needs exactly the same
 * pop-up, so it moved here to exist once instead of twice.
 *
 * Like every composable in this app it only reports events
 * (Compose fundamentals deck): it does not save anything itself. It tells its
 * caller which day was picked, or that the user cancelled.
 *
 * initialDate is the deadline already chosen, on this phone's clock, or null.
 * The picker opens on that day; with null it opens on the current month with
 * nothing selected.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeadlinePickerDialog(
    initialDate: Long?,
    onPicked: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis =
            if (initialDate == null) null else localMidnightToPickerMillis(initialDate)
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val picked = datePickerState.selectedDateMillis
                    onPicked(if (picked == null) null else pickedDateToLocalMidnight(picked))
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}
