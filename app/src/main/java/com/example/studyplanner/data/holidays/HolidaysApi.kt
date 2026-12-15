package com.example.studyplanner.data.holidays

import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * The web API, described as a Kotlin interface.
 *
 * Network data with Retrofit deck, slide "A Retrofit service uses suspend
 * functions": we only write the shape of the request; Retrofit writes the
 * code that sends it. `suspend` means the call waits for the reply without
 * blocking the screen (like `async Task<T>` in C#).
 *
 * The full address becomes, for example:
 *   https://date.nager.at/api/v3/PublicHolidays/2026/FR
 * {year} and {countryCode} are filled in from the @Path parameters.
 *
 * Why it returns Response<...> and not the list directly, as the deck does:
 * for a country the service does not cover (Lebanon, for example), the
 * server answers "204 No Content", a success with no body at all. Asked for a
 * plain list, Retrofit crashes the app on such a reply ("response was null
 * but response body type was declared as non-null"). We saw this on the
 * emulator. Response<...> is Retrofit's wrapper around a reply: it gives us
 * the status code and a body that may be null, and we decide what to do
 * (see HolidaysRemoteDataSource below).
 */
interface HolidaysApi {

    @GET("api/v3/PublicHolidays/{year}/{countryCode}")
    suspend fun getPublicHolidays(
        @Path("year") year: Int,
        @Path("countryCode") countryCode: String
    ): Response<List<HolidayDto>>

    companion object {
        /**
         * Build the real service once (MainActivity calls this).
         *
         * baseUrl is the part of the address shared by every request; it must
         * end with "/". HTTPS, as the deck's security slide asks. The Gson
         * converter turns the JSON reply into HolidayDto objects.
         */
        fun create(): HolidaysApi =
            Retrofit.Builder()
                .baseUrl("https://date.nager.at/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(HolidaysApi::class.java)
    }
}

/**
 * The remote data source: the one class that talks to the API.
 *
 * Same deck and slide as above (EventsRemoteDataSource). It unwraps the
 * Response, so nothing above this class deals with HTTP details:
 *   - an error code (4xx, 5xx)     -> throw HttpException, exactly what
 *                                     Retrofit itself throws for a plain list,
 *                                     so the ViewModel's handling is the same
 *   - a success with no body (204) -> an empty list ("nothing found")
 *   - a success with a body        -> the list
 *   - a reply that is not a list   -> JsonParseException ("could not be read")
 */
class HolidaysRemoteDataSource(private val api: HolidaysApi) {

    suspend fun getPublicHolidays(year: Int, countryCode: String): List<HolidayDto> {
        val response = try {
            api.getPublicHolidays(year, countryCode)
        } catch (e: IllegalStateException) {
            // When the reply is JSON but not a list (for example an object
            // like {"error": ...}), Gson stops with IllegalStateException
            // ("Expected BEGIN_ARRAY"). We turn it into the exception that
            // means "unreadable data", so the ViewModel shows the right
            // message instead of the app crashing.
            //
            // A coroutine being cancelled (the user left the screen) is also
            // an IllegalStateException underneath. That one must go through
            // untouched, so it is re-thrown as it is.
            if (e is CancellationException) throw e
            throw JsonParseException("The reply was not a list of holidays", e)
        }

        if (!response.isSuccessful) {
            throw HttpException(response)
        }

        // body() is null for "204 No Content".
        return response.body() ?: emptyList()
    }
}
