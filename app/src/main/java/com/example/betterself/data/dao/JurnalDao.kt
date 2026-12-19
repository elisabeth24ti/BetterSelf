package com.example.betterself.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.betterself.data.entity.JurnalEntity

@Dao
interface JurnalDao {
    // Nama tabel tetap "reflections" (nama lama) agar tidak perlu ganti nama tabel
    // Hanya jurnal milik akun yang sedang login
    @Query("SELECT * FROM reflections WHERE username = :username ORDER BY createdAt DESC")
    suspend fun getByUsername(username: String): List<JurnalEntity>

    // Jurnal lama (sebelum versi 2) belum punya pemilik -> diberikan ke akun yang login
    @Query("UPDATE reflections SET username = :username WHERE username = ''")
    suspend fun klaimJurnalTanpaPemilik(username: String)

    @Insert
    suspend fun insert(jurnal: JurnalEntity)

    // Pengayaan P12: Update (edit jurnal)
    @Update
    suspend fun update(jurnal: JurnalEntity)

    @Delete
    suspend fun delete(jurnal: JurnalEntity)
}
