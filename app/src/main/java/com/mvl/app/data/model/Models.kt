package com.mvl.app.data.model

import com.google.gson.annotations.SerializedName

// ── Location ──────────────────────────────────────────────────────────────────

data class LocationInfo(
    val latitude: Double,
    val longitude: Double,
    val name: String,
    val aqi: Int,
    val nickname: String = ""
)

// ── AQI API ───────────────────────────────────────────────────────────────────

data class AqiResponse(
    @SerializedName("data") val data: AqiData?
)

data class AqiData(
    @SerializedName("aqi") val aqi: Int,
    @SerializedName("city") val city: AqiCity?
)

data class AqiCity(
    @SerializedName("name") val name: String
)

// ── Geocoding (BigDataCloud) ──────────────────────────────────────────────────

data class GeocodingResponse(
    @SerializedName("localityInfo") val localityInfo: LocalityInfo?
)

data class LocalityInfo(
    @SerializedName("administrative") val administrative: List<AdministrativeEntry>?
)

data class AdministrativeEntry(
    @SerializedName("order") val order: Int,
    @SerializedName("name") val name: String
)

// ── Books API (mocked) ────────────────────────────────────────────────────────

data class BookLocationPayload(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("aqi") val aqi: Int,
    @SerializedName("name") val name: String
)

data class BookRequest(
    @SerializedName("a") val a: BookLocationPayload,
    @SerializedName("b") val b: BookLocationPayload
)

data class BookResponse(
    @SerializedName("a") val a: BookLocationPayload,
    @SerializedName("b") val b: BookLocationPayload,
    @SerializedName("price") val price: Double,
    @SerializedName("id") val id: String = ""
)

data class BookHistoryResponse(
    val items: List<BookResponse>
)
