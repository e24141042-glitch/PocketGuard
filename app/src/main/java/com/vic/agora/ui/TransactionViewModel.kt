package com.vic.agora.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vic.agora.data.TransactionEntity
import com.vic.agora.data.TransactionRepository
import com.vic.agora.data.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TransactionViewModel(private val repository: TransactionRepository) : ViewModel() {

    private val _transactions = MutableStateFlow<List<TransactionEntity>>(emptyList())
    val transactions: StateFlow<List<TransactionEntity>> = _transactions.asStateFlow()

    private val _operationState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val operationState: StateFlow<UiState<Unit>> = _operationState.asStateFlow()

    private val _userMessages = MutableStateFlow<List<UserMessage>>(emptyList())
    val userMessages: StateFlow<List<UserMessage>> = _userMessages.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.allTransactions.collectLatest { list ->
                    _transactions.value = list
                }
            } catch (e: Exception) {
                addErrorMessage("Failed to load transactions: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun computeBalance(): Double {
        return _transactions.value.fold(0.0) { acc, t ->
            if (t.type == TransactionType.INCOME) acc + t.amount else acc - t.amount
        }
    }

    fun addTransaction(amount: Double, type: TransactionType, category: String, note: String?) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            try {
                repository.addTransaction(amount, type, category, note)
                _operationState.value = UiState.Success(Unit)
                addSuccessMessage("Transaction added successfully")
            } catch (e: Exception) {
                _operationState.value = UiState.Error(e.localizedMessage ?: "Unknown error")
                addErrorMessage("Failed to add transaction: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            try {
                repository.deleteTransaction(transaction)
                _operationState.value = UiState.Success(Unit)
                addSuccessMessage("Transaction deleted successfully")
            } catch (e: Exception) {
                _operationState.value = UiState.Error(e.localizedMessage ?: "Unknown error")
                addErrorMessage("Failed to delete transaction: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun dismissMessage(id: Long) {
        _userMessages.value = _userMessages.value.filterNot { it.id == id }
    }

    private fun addSuccessMessage(message: String) {
        _userMessages.value = _userMessages.value + UserMessage(
            message = message,
            type = MessageType.SUCCESS
        )
    }

    private fun addErrorMessage(message: String) {
        _userMessages.value = _userMessages.value + UserMessage(
            message = message,
            type = MessageType.ERROR
        )
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val repo = TransactionRepository.getInstance(context)
            @Suppress("UNCHECKED_CAST")
            return TransactionViewModel(repo) as T
        }
    }
}