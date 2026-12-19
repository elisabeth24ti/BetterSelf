package com.example.betterself.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.betterself.data.entity.JurnalEntity

@Dao
interface JurnalDao {
    @Query("SELECT * FROM reflections ORDER BY createdAt DESC")
    suspend fun getAll(): List<JurnalEntity>

    @Insert
    suspend fun insert(jurnal: JurnalEntity)

    @Delete
    suspend fun delete(jurnal: JurnalEntity)
}