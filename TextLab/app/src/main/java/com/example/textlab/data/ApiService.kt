// ApiService.kt
package com.example.textlab.data

import retrofit2.Response
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {
    @GET("fonts")
    suspend fun getFonts(): Response<FontsResponse>  // Теперь оборачиваем в Response

    @GET("fonts/{filename}")
    suspend fun downloadFont(@Path("filename") filename: String): Response<ResponseBody>
}

data class FontsResponse(val fonts: List<String>)