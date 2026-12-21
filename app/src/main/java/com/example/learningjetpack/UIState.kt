package com.example.learningjetpack

data class UIState<T>(
    val value: T?,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface UiState<out T> {
    data object Initial : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}