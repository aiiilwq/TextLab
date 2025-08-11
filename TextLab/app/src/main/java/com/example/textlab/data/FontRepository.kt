// FontRepository.kt
package com.example.textlab.data

import okhttp3.ResponseBody
import retrofit2.Response
import java.io.IOException

class FontRepository {
    private val api = RetrofitClient.api

    suspend fun getFontsList(): List<String> {
        try {
            val response: Response<FontsResponse> = api.getFonts()
            if (response.isSuccessful) {
                return response.body()?.fonts ?: throw IOException("Empty response body")
            } else {
                throw IOException("Server error: ${response.code()}")
            }
        } catch (e: IOException) {
            throw IOException("Network error: ${e.message}")
        } catch (e: Exception) {
            throw Exception("Failed to load fonts: ${e.message}")
        }
    }

    suspend fun downloadFontFile(name: String): ByteArray {
        try {
            val response: Response<ResponseBody> = api.downloadFont(name)
            if (response.isSuccessful) {
                return response.body()?.bytes() ?: throw IOException("Empty response body")
            } else {
                throw IOException("Server error: ${response.code()}")
            }
        } catch (e: IOException) {
            throw IOException("Download failed: ${e.message}")
        }
    }
}