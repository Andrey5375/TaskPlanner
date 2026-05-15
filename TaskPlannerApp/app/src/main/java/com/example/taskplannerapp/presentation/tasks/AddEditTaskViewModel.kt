package com.example.taskplannerapp.presentation.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.taskplannerapp.domain.model.Task
import com.example.taskplannerapp.domain.usecase.CreateTaskUseCase
import com.example.taskplannerapp.domain.usecase.UpdateTaskUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddEditUiState(
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

class AddEditTaskViewModel(
    private val createTaskUseCase: CreateTaskUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    fun saveTask(task: Task, isEdit: Boolean) {
        viewModelScope.launch {
            _uiState.value = AddEditUiState(isLoading = true)
            val result = if (isEdit) updateTaskUseCase(task) else createTaskUseCase(task)
            result.fold(
                onSuccess = { _uiState.value = AddEditUiState(isSaved = true) },
                onFailure = { _uiState.value = AddEditUiState(error = it.message) }
            )
        }
    }
}

class AddEditTaskViewModelFactory(
    private val createTaskUseCase: CreateTaskUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        AddEditTaskViewModel(createTaskUseCase, updateTaskUseCase) as T
}
