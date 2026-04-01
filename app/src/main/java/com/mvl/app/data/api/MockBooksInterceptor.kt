package com.mvl.app.data.api

import com.google.gson.Gson
import com.mvl.app.data.model.BookLocationPayload
import com.mvl.app.data.model.BookRequest
import com.mvl.app.data.model.BookResponse
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.util.UUID
import javax.inject.Inject

/**
 * Intercepts calls to /books and returns mocked responses.
 * This keeps business logic clean — the Repository just calls the API,
 * and this interceptor decides what to return since there's no real server.
 */
class MockBooksInterceptor @Inject constructor(private val gson: Gson) : Interceptor {

    // In-memory store to simulate persisted bookings
    private val bookings = mutableListOf<BookResponse>()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.toString()

        if (!url.contains("/books")) return chain.proceed(request)

        val json = when (request.method) {
            "POST" -> handlePost(request)
            "GET" -> handleGet(url)
            else -> "[]"
        }

        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(json.toResponseBody("application/json".toMediaType()))
            .build()
    }

    private fun handlePost(request: okhttp3.Request): String {
        val body = request.body
            ?.let {
                val buffer = okio.Buffer()
                it.writeTo(buffer)
                buffer.readUtf8()
            } ?: "{}"

        val bookRequest = try {
            gson.fromJson(body, BookRequest::class.java)
        } catch (e: Exception) {
            return "{\"error\":\"bad request\"}"
        }

        // Generate arbitrary price (e.g. based on AQI sum * 100)
        val price = ((bookRequest.a.aqi + bookRequest.b.aqi) * 100).toDouble()
            .coerceAtLeast(10000.0)

        val response = BookResponse(
            a = bookRequest.a,
            b = bookRequest.b,
            price = price,
            id = UUID.randomUUID().toString()
        )
        bookings.add(response)
        return gson.toJson(response)
    }

    private fun handleGet(url: String): String {
        // Parse year/month from query params if needed (for filtering)
        val uri = android.net.Uri.parse(url)
        val year = uri.getQueryParameter("year")?.toIntOrNull()
        val month = uri.getQueryParameter("month")?.toIntOrNull()

        // Return all stored bookings (mock doesn't actually filter by date)
        val result = if (bookings.isEmpty()) {
            generateSampleBookings()
        } else {
            bookings.toList()
        }
        return gson.toJson(result)
    }

    private fun generateSampleBookings(): List<BookResponse> {
        return listOf(
            BookResponse(
                a = BookLocationPayload(36.564, 127.001, 30, "Seoul A location"),
                b = BookLocationPayload(36.567, 127.0, 40, "Seoul B location"),
                price = 10000.0,
                id = UUID.randomUUID().toString()
            ),
            BookResponse(
                a = BookLocationPayload(36.577, 127.033, 50, "Seoul C location"),
                b = BookLocationPayload(36.567, 127.0, 60, "Seoul D location"),
                price = 20000.0,
                id = UUID.randomUUID().toString()
            )
        )
    }
}
