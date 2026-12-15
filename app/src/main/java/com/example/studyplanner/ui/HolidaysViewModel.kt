package com.example.studyplanner.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.studyplanner.data.holidays.HolidaysRepository
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.util.Calendar

/**
 * Owns the Holidays screen's state and starts the download.
 *
 * Network data with Retrofit deck: "The ViewModel starts the work in
 * viewModelScope. Retrofit suspends until the response or failure arrives."
 * The screen only reads uiState and calls retry().
 *
 * This ViewModel belongs to the Holidays screen alone (it is created inside
 * the "holidays" route in AppNavHost.kt). It survives rotation, so the list
 * is not downloaded again when the phone turns. When the user leaves the
 * screen it is cleared, and viewModelScope cancels a download still running.
 */
class HolidaysViewModel(private val repository: HolidaysRepository) : ViewModel() {

    // The same pattern as the deck's examples: a private MutableStateFlow that
    // only this class can change, exposed as a read-only StateFlow.
    private val _uiState = MutableStateFlow<HolidaysUiState>(HolidaysUiState.Loading)
    val uiState: StateFlow<HolidaysUiState> = _uiState.asStateFlow()

    // The download in progress, if any. Kept so that a second load (two very
    // fast taps on Retry) can stop the first one: otherwise the older reply
    // could arrive last and overwrite the newer one.
    private var loadJob: Job? = null

    /** This year, on the phone's clock (java.util.Calendar: minSdk is 24). */
    val year: Int = Calendar.getInstance().get(Calendar.YEAR)

    // Start downloading as soon as the screen opens.
    init {
        load()
    }

    /** Called by the Retry button. Exactly the same as the first load. */
    fun retry() {
        load()
    }

    /**
     * Download, then turn the result into one of the four states.
     *
     * Retrofit deck, slide "Failures are not all the same": each kind of
     * failure gets its own message. Only these kinds are caught. Anything
     * else is a programming mistake and should not be hidden. It also means a
     * cancelled download (the user left the screen) is never shown as an
     * error. (Gson problems that would otherwise escape are turned into
     * JsonParseException by HolidaysRemoteDataSource.)
     */
    private fun load() {
        loadJob?.cancel()
        _uiState.value = HolidaysUiState.Loading

        loadJob = viewModelScope.launch {
            try {
                val holidays = repository.getHolidays(year)
                _uiState.value = if (holidays.isEmpty()) {
                    HolidaysUiState.Empty
                } else {
                    HolidaysUiState.Content(holidays)
                }
            } catch (e: MalformedJsonException) {
                // A reply arrived but is not JSON at all, for example a Wi-Fi
                // login page. Gson reports this as a kind of IOException, so
                // it must be caught before IOException below, or it would be
                // shown as "no internet".
                _uiState.value = HolidaysUiState.Error(
                    "The holiday data could not be read."
                )
            } catch (e: IOException) {
                // No connection, airplane mode, timeout.
                _uiState.value = HolidaysUiState.Error(
                    "No internet connection. Check it and try again."
                )
            } catch (e: HttpException) {
                // The server answered, but with an error code (4xx or 5xx).
                _uiState.value = HolidaysUiState.Error(
                    "The holiday service answered with an error (code ${e.code()}). " +
                        "Try again later."
                )
            } catch (e: JsonParseException) {
                // The reply arrived but was not the JSON we expected.
                _uiState.value = HolidaysUiState.Error(
                    "The holiday data could not be read."
                )
            }
        }
    }

    companion object {
        /** Same reason as TasksViewModel.provideFactory: no DI library. */
        fun provideFactory(repository: HolidaysRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { HolidaysViewModel(repository) }
            }
    }
}
