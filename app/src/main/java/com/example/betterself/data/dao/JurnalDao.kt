package com.example.betterself.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.betterself.data.entity.JurnalEntity

@Dao
interface JurnalDao {
    // Nama tabel tetap "reflections" agar tidak perlu migrasi Room
    @Query("SELECT * FROM reflections ORDER BY createdAt DESC")
    suspend fun getAll(): List<JurnalEntity>

    @Insert
    suspend fun insert(jurnal: JurnalEntity)

    // Pengayaan P12: Update (edit jurnal)
    @Update
    suspend fun update(jurnal: JurnalEntity)

    @Delete
    suspend fun delete(jurnal: JurnalEntity)
}
