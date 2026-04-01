package com.mvl.app.data.api

import com.mvl.app.data.model.AqiResponse
import com.mvl.app.data.model.BookRequest
import com.mvl.app.data.model.BookResponse
import com.mvl.app.data.model.GeocodingResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AqiApiService {
    /**
     * https://aqicn.org/json-api/doc/#api-Geolocalized_Feed-GetGeolocFeed
     * GET /feed/geo:{lat};{lng}/?token=TOKEN
     */
    @GET("feed/geo:{lat};{lng}/")
    suspend fun getAqiByLocation(
        @retrofit2.http.Path("lat") lat: Double,
        @retrofit2.http.Path("lng") lng: Double,
        @Query("token") token: String
    ): AqiResponse
}

interface GeocodingApiService {
    /**
     * https://www.bigdatacloud.com/geocoding-apis/free-reverse-geocode-to-city-api
     */
    @GET("v1/reverse-geocode-client")
    suspend fun reverseGeocode(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("localityLanguage") language: String = "en",
        @Query("key") key: String
    ): GeocodingResponse
}

interface BookApiService {
    @POST("books")
    suspend fun postBook(@Body request: BookRequest): BookResponse

    @GET("books")
    suspend fun getBooks(
        @Query("year") year: Int,
        @Query("month") month: Int
    ): List<BookResponse>
}
