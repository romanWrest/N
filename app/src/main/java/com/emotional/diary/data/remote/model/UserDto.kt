package com.emotional.diary.data.remote.model

/**
 * DTO для пользователя в Firestore
 */
data class UserDto(
    val id: String = "",
    val email: String = "",
    val name: String = "",
    val avatarUri: String? = null,
    val theme: String = "light"
) {
    // Пустой конструктор для Firestore
    constructor() : this(
        id = "",
        email = "",
        name = "",
        avatarUri = null,
        theme = "light"
    )
}
