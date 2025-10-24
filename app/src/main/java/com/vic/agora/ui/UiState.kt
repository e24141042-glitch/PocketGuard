package com.vic.agora.ui

/**
 * Represents different states of UI operations
 */
sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
    data object Idle : UiState<Nothing>()
}

/**
 * Represents a message to be shown to the user
 */
data class UserMessage(
    val message: String,
    val type: MessageType = MessageType.INFO,
    val id: Long = System.currentTimeMillis()
)

/**
 * Types of messages that can be shown to the user
 */
enum class MessageType {
    SUCCESS,
    ERROR,
    INFO,
    WARNING
}