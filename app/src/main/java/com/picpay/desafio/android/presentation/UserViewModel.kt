package com.picpay.desafio.android.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picpay.desafio.android.domain.usecase.GetUsersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class UserViewModel(private val getUsersUseCase: GetUsersUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow<UserListUiState>(UserListUiState.Loading)
    val uiState: StateFlow<UserListUiState> = _uiState

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    init {
        observeCachedUsers()
        fetchUsers()
    }

    private fun observeCachedUsers() {
        viewModelScope.launch {
            getUsersUseCase.getCachedUsers()
                .catch { exception ->
                    _uiState.value =
                        UserListUiState.Error(exception.message ?: "Erro ao ler o cache")
                }
                .collect { users ->
                    if (users.isEmpty() && _uiState.value is UserListUiState.Loading) {
                        _uiState.value = UserListUiState.Loading
                    } else {
                        _uiState.value = UserListUiState.Success(users)
                    }
                }
        }
    }

    fun fetchUsers() {
        viewModelScope.launch {
            if ((_uiState.value as? UserListUiState.Success)?.users.isNullOrEmpty()) {
                _uiState.value = UserListUiState.Loading
            }

            _isRefreshing.value = true

            try {
                getUsersUseCase.refreshUsers()
            } catch (e: Exception) {
                if ((_uiState.value as? UserListUiState.Success)?.users.isNullOrEmpty()) {
                    _uiState.value = UserListUiState.Error(e.message ?: "Falha ao buscar dados")
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}