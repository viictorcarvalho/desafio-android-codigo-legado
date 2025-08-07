package com.picpay.desafio.android.data.repository

import com.picpay.desafio.android.data.local.UserDao
import com.picpay.desafio.android.data.mapper.toDomain
import com.picpay.desafio.android.data.mapper.toEntity
import com.picpay.desafio.android.data.remote.PicPayService
import com.picpay.desafio.android.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepositoryImpl(
    private val userDao: UserDao,
    private val picPayService: PicPayService
) : UserRepository {

    override fun getUsers(): Flow<List<User>> {
        return userDao.getAll().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun refreshUsers() {
        try {
            val remoteUsers = picPayService.getUsers()
            userDao.insertAll(remoteUsers.map { it.toEntity() })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}