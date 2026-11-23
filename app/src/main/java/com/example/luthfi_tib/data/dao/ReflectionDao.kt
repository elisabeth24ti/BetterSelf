package com.example.luthfi_tib.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.luthfi_tib.data.entity.ReflectionEntity

@Dao
interface ReflectionDao {
    @Query("SELECT * FROM reflections ORDER BY createdAt DESC")
    suspend fun getAll(): List<ReflectionEntity>

    @Insert
    suspend fun insert(reflection: ReflectionEntity)

    @Delete
    suspend fun delete(reflection: ReflectionEntity)
}