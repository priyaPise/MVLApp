package com.mvl.app.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.mvl.app.data.api.AqiApiService
import com.mvl.app.data.api.BookApiService
import com.mvl.app.data.api.GeocodingApiService
import com.mvl.app.data.api.MockBooksInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder().create()

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }

    @Provides
    @Singleton
    @Named("aqi")
    fun provideAqiOkHttp(logging: HttpLoggingInterceptor): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

    @Provides
    @Singleton
    @Named("geocoding")
    fun provideGeocodingOkHttp(logging: HttpLoggingInterceptor): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

    @Provides
    @Singleton
    @Named("books")
    fun provideBooksOkHttp(
        logging: HttpLoggingInterceptor,
        mockInterceptor: MockBooksInterceptor
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(mockInterceptor)   // mock BEFORE logging so we see mock responses
            .addInterceptor(logging)
            .build()

    @Provides
    @Singleton
    fun provideAqiApiService(@Named("aqi") client: OkHttpClient, gson: Gson): AqiApiService =
        Retrofit.Builder()
            .baseUrl("https://api.waqi.info/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(AqiApiService::class.java)

    @Provides
    @Singleton
    fun provideGeocodingApiService(
        @Named("geocoding") client: OkHttpClient,
        gson: Gson
    ): GeocodingApiService =
        Retrofit.Builder()
            .baseUrl("https://api.bigdatacloud.net/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(GeocodingApiService::class.java)

    @Provides
    @Singleton
    fun provideBookApiService(@Named("books") client: OkHttpClient, gson: Gson): BookApiService =
        Retrofit.Builder()
            .baseUrl("https://mock.mvl.app/")   // URL doesn't matter – intercepted
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(BookApiService::class.java)
}
