package com.emotional.diary.data.repository

import com.emotional.diary.data.local.dao.UserDao
import com.emotional.diary.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

class UserRepository(
    private val userDao: UserDao
) {

    fun getUser(userId: String): Flow<UserEntity?> {
        return userDao.getUserByIdFlow(userId)
    }

    suspend fun getUserOnce(userId: String): UserEntity? {
        return userDao.getUserById(userId)
    }

    suspend fun insertUser(user: UserEntity) {
        userDao.insertUser(user)
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
    }

    suspend fun deleteUser(userId: String) {
        userDao.deleteUser(userId)
    }

    suspend fun deleteAllUsers() {
        userDao.deleteAllUsers()
    }
}
