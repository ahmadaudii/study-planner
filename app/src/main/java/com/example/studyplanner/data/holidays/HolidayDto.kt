package com.example.studyplanner.data.holidays

import com.google.gson.annotations.SerializedName

/**
 * One holiday exactly as the server sends it.
 *
 * Network data with Retrofit deck, slide "DTOs describe the wire format":
 * a DTO (Data Transfer Object) mirrors the JSON we receive, not what we
 * show. One item of the reply looks like this:
 *
 *   {"date":"2026-12-25","localName":"Noël","name":"Christmas Day",
 *    "countryCode":"FR","fixed":false,"global":true, ...}
 *
 * We only keep the three fields the screen needs; Gson ignores the others.
 * @SerializedName names the JSON key each property is read from (Network
 * Requests deck, slide "Gson: pros"). Every field is nullable with a default,
 * because server data is untrusted (Retrofit deck, slide "Security and
 * project scope"): if a key is missing, we get null instead of a crash.
 */
data class HolidayDto(
    @SerializedName("date") val date: String? = null,
    @SerializedName("localName") val localName: String? = null,
    @SerializedName("name") val name: String? = null
)

/**
 * One holiday as the screen shows it: already formatted, nothing nullable
 * except the optional second line.
 *
 * Retrofit deck, same slide: the UI model is separate from the DTO, so
 * server names do not leak into the UI and the screen never formats dates.
 *
 * @property dateLabel for example "Fri 25 Dec"
 * @property name      the English name, for example "Christmas Day"
 * @property localName the name in the country's language ("Noël"), or null
 *                     when it is the same as the English name
 */
data class Holiday(
    val dateLabel: String,
    val name: String,
    val localName: String?
)
