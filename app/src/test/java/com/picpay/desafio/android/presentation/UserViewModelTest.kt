package com.picpay.desafio.android.presentation

import app.cash.turbine.test
import com.picpay.desafio.android.MainCoroutineRule
import com.picpay.desafio.android.domain.model.User
import com.picpay.desafio.android.domain.usecase.GetUsersUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class UserViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private val getUsersUseCase: GetUsersUseCase = mockk()
    private lateinit var viewModel: UserViewModel

    @Test
    fun `quando o use case retorna com sucesso, deve emitir os estados Loading e depois Success`() = runTest {
        // Arrange
        val users = listOf(User(1, "img.png", "Nome Teste", "username.teste"))
        coEvery { getUsersUseCase.getCachedUsers() } returns flowOf(users)
        coEvery { getUsersUseCase.refreshUsers() } returns Unit

        // Act
        viewModel = UserViewModel(getUsersUseCase)

        // Assert
        viewModel.uiState.test {
            assertEquals(UserListUiState.Loading, awaitItem())

            val successState = awaitItem()
            assert(successState is UserListUiState.Success)
            assertEquals(users, (successState as UserListUiState.Success).users)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `quando o use case retorna uma excecao, deve emitir o estado de Erro`() = runTest {
        // Arrange
        val errorMessage = "Erro de rede"
        coEvery { getUsersUseCase.getCachedUsers() } returns flow { throw IllegalStateException(errorMessage) }
        coEvery { getUsersUseCase.refreshUsers() } returns Unit

        // Act
        viewModel = UserViewModel(getUsersUseCase)

        // Assert
        viewModel.uiState.test {
            assertEquals(UserListUiState.Loading, awaitItem())

            val errorState = awaitItem()
            assert(errorState is UserListUiState.Error)
            assertEquals(errorMessage, (errorState as UserListUiState.Error).message)

            cancelAndIgnoreRemainingEvents()
        }
    }
}