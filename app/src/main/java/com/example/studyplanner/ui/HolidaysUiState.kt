package com.example.studyplanner.ui

import com.example.studyplanner.data.holidays.Holiday

/**
 * Everything the Holidays screen can be showing.
 *
 * Network data with Retrofit deck, slide "Visible network states": a slow or
 * failed request must produce an intentional screen, not a frozen one.
 *
 *   Loading  request started             -> spinner
 *   Content  valid reply with holidays   -> the list
 *   Empty    valid reply with none       -> a clear "nothing found" message
 *   Error    no connection, server error,
 *            unreadable reply            -> plain message + Retry
 *
 * Unlike TasksUiState, Error really happens here: the network can fail.
 * Sealed, so the screen's `when` must handle all four cases.
 */
sealed interface HolidaysUiState {

    data object Loading : HolidaysUiState

    data class Content(val holidays: List<Holiday>) : HolidaysUiState

    data object Empty : HolidaysUiState

    data class Error(val message: String) : HolidaysUiState
}
