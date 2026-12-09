package com.example.myapplication.model

import com.google.gson.annotations.SerializedName

data class AuthRequest(
    val username: String? = null,
    val email: String,
    val password: String
)

data class AuthResponse(
    val message: String? = null,
    val token: String? = null,
    val data: UserData? = null
)

data class UserData(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null
)

data class Hewan(
    val id: Int,
    @SerializedName(value = "nama_hewan", alternate = ["namaHewan", "nama"])
    val namaHewan: String,
    @SerializedName(value = "jenis_hewan", alternate = ["jenisHewan", "jenis"])
    val jenisHewan: String,
    @SerializedName(value = "tanggal_lahir", alternate = ["tanggalLahir", "tgl_lahir"])
    val tanggalLahir: String? = null,
    val harga: Long,
    val status: String
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val tanggalLahirAlt: String? = tanggalLahir,
    val harga: Long,
    val status: String
)

data class HewanListResponse(
    val message: String? = null,
    val data: List<Hewan>? = null
)

data class HewanSingleResponse(
    val message: String? = null,
    val data: Hewan? = null
)