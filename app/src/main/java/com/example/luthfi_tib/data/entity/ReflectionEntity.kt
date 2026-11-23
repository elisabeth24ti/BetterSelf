package com.example.luthfi_tib.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reflections")
data class ReflectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val mood: String,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)