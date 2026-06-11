package com.example.mob_kv.data

import retrofit2.http.GET
import retrofit2.http.Query

interface ApodApiService {
    @GET("planetary/apod")
    suspend fun getApod(
        @Query("api_key") apiKey: String = "YaPxGBjuthTpy2RgAI9PotrVkhUwCWyYyt78nsFS"
    ): ApodResponse
}