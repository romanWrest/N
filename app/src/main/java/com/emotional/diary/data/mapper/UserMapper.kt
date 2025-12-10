package com.emotional.diary.data.mapper

import com.emotional.diary.data.local.entity.UserEntity
import com.emotional.diary.data.remote.model.UserDto

fun UserEntity.toDto(): UserDto {
    return UserDto(
        id = id,
        email = email,
        name = name,
        avatarUri = avatarUri,
        theme = theme
    )
}

fun UserDto.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        email = email,
        name = name,
        avatarUri = avatarUri,
        theme = theme
    )
}
