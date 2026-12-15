package com.example.studyplanner.data.holidays

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Which country's holidays the app shows.
 *
 * The project first planned Lebanon, but date.nager.at does not cover Lebanon:
 * it answers "204 No Content" for LB in every year (checked 15 Dec 2026), and
 * the other free, keyless service does not cover it either. Ahmad chose
 * France. Changing these two lines to "LB" / "Lebanon" is how the Empty state
 * can be shown in a demo.
 */
const val HOLIDAY_COUNTRY_CODE = "FR"
const val HOLIDAY_COUNTRY_NAME = "France"

/**
 * Makes the downloaded holidays usable by the rest of the app.
 *
 * Network data with Retrofit deck, slide "Repository: map and classify
 * results": the repository asks the data source, then maps every DTO into
 * the UI model. The ViewModel never sees a DTO, and the screen never sees
 * Retrofit.
 */
class HolidaysRepository(private val remote: HolidaysRemoteDataSource) {

    /**
     * This year's holidays, ready to show, in the server's order (by date).
     *
     * An empty list stays empty: "nothing found" is not an error (deck, slide
     * "Visible network states": "Empty content and an error mean different
     * things"). Network failures are not caught here; they travel up to the
     * ViewModel, which decides what the user sees.
     */
    suspend fun getHolidays(year: Int): List<Holiday> {
        val dtos = remote.getPublicHolidays(year, HOLIDAY_COUNTRY_CODE)

        // filterNotNull: Gson turns a `null` inside the JSON list into a null
        // item, even though the list's type says it holds HolidayDto. Such an
        // item is dropped instead of crashing the app on dto.name.
        return dtos.filterNotNull().map { dto ->
            Holiday(
                dateLabel = formatHolidayDate(dto.date),
                name = dto.name ?: "Unnamed holiday",
                // Only show the local name when it adds something.
                localName = if (dto.localName == dto.name) null else dto.localName
            )
        }
    }
}

/**
 * "2026-12-25" (the server's format) becomes "Fri 25 Dec" (the same style as
 * the task deadlines in DueDate.kt).
 *
 * Formatting lives here, not in the screen (deck, slide "Why map?":
 * "Formatting stays out of the composable"). If the server ever sends a date
 * we cannot read, we show its raw text instead of crashing.
 */
private fun formatHolidayDate(serverDate: String?): String {
    if (serverDate == null) return "Date unknown"

    val serverFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    // Strict: "2026-13-45" is refused instead of being rolled over into a
    // real date in 2027.
    serverFormat.isLenient = false
    val screenFormat = SimpleDateFormat("EEE d MMM", Locale.getDefault())

    return try {
        val parsed = serverFormat.parse(serverDate)
        if (parsed == null) serverDate else screenFormat.format(parsed)
    } catch (e: ParseException) {
        serverDate
    }
}
