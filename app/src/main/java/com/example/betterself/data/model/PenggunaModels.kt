package com.example.betterself.data.model

// Data akun dari tabel betterself.pengguna (password tidak ikut diambil)
data class Pengguna(
    val id: Long,
    val username: String,
    val nama: String
)

// Body post saat daftar akun baru
data class PenggunaRequest(
    val username: String,
    val password: String,
    val nama: String
)
