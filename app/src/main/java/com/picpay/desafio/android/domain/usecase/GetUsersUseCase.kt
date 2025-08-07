package com.picpay.desafio.android.domain.usecase

import com.picpay.desafio.android.data.repository.UserRepository

class GetUsersUseCase(private val repository: UserRepository) {
    fun getCachedUsers() = repository.getUsers()
    suspend fun refreshUsers() = repository.refreshUsers()
}