package com.example.betterself.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reflections")
data class JurnalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val mood: String,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    // Versi 2: pemilik jurnal, supaya tiap akun hanya melihat jurnalnya sendiri.
    // defaultValue harus sama dengan DEFAULT di MIGRATION_1_2
    @ColumnInfo(defaultValue = "''")
    val username: String = ""
)
