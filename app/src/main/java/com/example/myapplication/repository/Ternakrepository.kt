package com.example.myapplication.repository

import com.example.myapplication.model.*
import com.example.myapplication.network.ApiService
import org.json.JSONObject
import retrofit2.Response

class TernakRepository(private val apiService: ApiService, private val tokenProvider: () -> String?) {

    private val authHeader get() = "Bearer ${tokenProvider() ?: ""}"

    // Helper untuk mengekstrak field "message" dari response error JSON backend
    private fun <T> parseErrorMessage(response: Response<T>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            if (!errorBody.isNullOrEmpty()) {
                val jsonObject = JSONObject(errorBody)
                val directMsg = jsonObject.optString("message", "")
                if (directMsg.isNotBlank()) {
                    directMsg
                } else {
                    val errorsArr = jsonObject.optJSONArray("errors")
                    val firstErr = errorsArr?.optJSONObject(0)?.optString("msg", "")
                    if (!firstErr.isNullOrBlank()) firstErr else "Terjadi kesalahan (Kode: ${response.code()})"
                }
            } else {
                "Terjadi kesalahan (Kode: ${response.code()})"
            }
        } catch (e: Exception) {
            "Terjadi kesalahan pada server (Kode: ${response.code()})"
        }
    }

    // 1. Login
    suspend fun login(request: AuthRequest): Result<AuthResponse> {
        return try {
            val response = apiService.login(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 2. Register
    suspend fun register(request: AuthRequest): Result<AuthResponse> {
        return try {
            val response = apiService.register(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 3. Read All Hewan
    suspend fun getAllHewan(search: String? = null): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan(authHeader, search?.takeIf { it.isNotBlank() })
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data ?: emptyList())
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 4. Read Detail Hewan
    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(authHeader, id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 5. Create Hewan
    suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.createHewan(authHeader, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 6. Update Hewan
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(authHeader, id, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 7. Delete Hewan
    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(authHeader, id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Berhasil dihapus")
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}