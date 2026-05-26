package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "colleagues")
data class Colleague(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val companyId: Int, // Refers to Company.id
    val name: String,
    val role: String,
    val department: String,
    val phoneNumber: String,
    val email: String,
    val initials: String = "",
    val avatarColorIndex: Int = 0,
    val lastSeenStatus: String = "Online"
)
