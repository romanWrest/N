package com.emotional.diary.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,              // Firebase UID
    val email: String,
    val name: String,
    val avatarUri: String? = null,
    val theme: String = "light"  // "light" или "dark"
)
