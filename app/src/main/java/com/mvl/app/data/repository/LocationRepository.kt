package com.mvl.app.data.repository

import com.mvl.app.BuildConfig
import com.mvl.app.data.api.AqiApiService
import com.mvl.app.data.api.BookApiService
import com.mvl.app.data.api.GeocodingApiService
import com.mvl.app.data.model.BookLocationPayload
import com.mvl.app.data.model.BookRequest
import com.mvl.app.data.model.BookResponse
import com.mvl.app.data.model.LocationInfo
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class LocationRepository @Inject constructor(
    private val aqiApiService: AqiApiService,
    private val geocodingApiService: GeocodingApiService,
    private val bookApiService: BookApiService
) {

    // ── Cache: key = rounded lat/lng to 3 decimal places ─────────────────────
    private val locationCache = mutableMapOf<String, LocationInfo>()

    // ── Fetch AQI for a coordinate ────────────────────────────────────────────
    suspend fun getAqi(lat: Double, lng: Double): Result<Int> = runCatching {
        val response = aqiApiService.getAqiByLocation(lat, lng, BuildConfig.AQI_API_KEY)
        response.data?.aqi ?: 0
    }

    // ── Reverse geocode a coordinate to an address name ───────────────────────
    suspend fun getAddressName(lat: Double, lng: Double): Result<String> = runCatching {
        val cached = getCached(lat, lng)
        if (cached != null) return@runCatching cached.name

        val response = geocodingApiService.reverseGeocode(lat, lng, key = BuildConfig.GEOCODING_API_KEY)
        val adminList = response.localityInfo?.administrative ?: emptyList()

        // Take the two entries with highest order values and concatenate
        val topTwo = adminList
            .sortedByDescending { it.order }
            .take(2)
            .sortedByDescending { it.order }  // keep highest order first
        topTwo.joinToString(", ") { it.name }.ifBlank { "Unknown Location" }
    }

    // ── Fetch full LocationInfo (name + AQI) with caching ────────────────────
    suspend fun getLocationInfo(lat: Double, lng: Double): Result<LocationInfo> = runCatching {
        val key = cacheKey(lat, lng)
        locationCache[key]?.let { return@runCatching it }

        val name = getAddressName(lat, lng).getOrDefault("Unknown")
        val aqi = getAqi(lat, lng).getOrDefault(0)

        val info = LocationInfo(
            latitude = lat,
            longitude = lng,
            name = name,
            aqi = aqi
        )
        locationCache[key] = info
        info
    }

    // ── Cache helpers ─────────────────────────────────────────────────────────
    private fun cacheKey(lat: Double, lng: Double): String {
        val rLat = (lat * 1000).roundToInt() / 1000.0
        val rLng = (lng * 1000).roundToInt() / 1000.0
        return "$rLat,$rLng"
    }

    private fun getCached(lat: Double, lng: Double): LocationInfo? {
        return locationCache[cacheKey(lat, lng)]
    }

    fun getCachedLocations(): List<LocationInfo> = locationCache.values.toList()

    // ── Book API ──────────────────────────────────────────────────────────────
    suspend fun postBook(a: LocationInfo, b: LocationInfo): Result<BookResponse> = runCatching {
        bookApiService.postBook(
            BookRequest(
                a = BookLocationPayload(a.latitude, a.longitude, a.aqi, a.name),
                b = BookLocationPayload(b.latitude, b.longitude, b.aqi, b.name)
            )
        )
    }

    suspend fun getBookHistory(year: Int, month: Int): Result<List<BookResponse>> = runCatching {
        bookApiService.getBooks(year, month)
    }
}
