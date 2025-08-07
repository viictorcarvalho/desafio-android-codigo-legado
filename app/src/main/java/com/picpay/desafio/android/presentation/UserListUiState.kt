package com.picpay.desafio.android.presentation

import com.picpay.desafio.android.domain.model.User

sealed class UserListUiState {
    data object Loading : UserListUiState()
    data class Success(val users: List<User>) : UserListUiState()
    data class Error(val message: String) : UserListUiState()
}