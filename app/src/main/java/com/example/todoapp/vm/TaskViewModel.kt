package com.example.todoapp.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.local.entity.TaskEntity
import com.example.todoapp.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

enum class SortType { CREATED_AT, PRIORITY, DUE_DATE }

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val repo: TaskRepository
) : ViewModel() {

    private val _sortType = MutableStateFlow(SortType.CREATED_AT)
    private val _uiQuery = MutableStateFlow("")
    private val _filterDone = MutableStateFlow<Boolean?>(null)

    private val tasksFlow = repo.getAll()

    // ESPONIAMO l’ordinamento per l’UI
    val sortType: StateFlow<SortType> = _sortType.asStateFlow()

    val filtered: StateFlow<List<TaskEntity>> = combine(
        tasksFlow, _uiQuery, _filterDone, _sortType
    ) { tasks, query, filterDone, sort ->
        var list = tasks.filter { t ->
            val matchesQuery = query.isBlank() || t.title.contains(query, ignoreCase = true)
            val matchesDone = filterDone == null || t.isDone == filterDone
            matchesQuery && matchesDone
        }

        // ORA l’ordine HIGH → MEDIUM → LOW
        list = when (sort) {
            SortType.CREATED_AT -> list.sortedByDescending { it.createdAt }
            SortType.PRIORITY -> list.sortedBy { priorityValue(it.priority) }
            SortType.DUE_DATE -> list.sortedWith(
                compareBy<TaskEntity> { it.dueDate ?: Long.MAX_VALUE }
                    .thenByDescending { it.createdAt }
            )
        }

        list
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private fun priorityValue(priority: String): Int = when (priority.uppercase()) {
        "HIGH" -> 0
        "MEDIUM" -> 1
        "LOW" -> 2
        else -> 3
    }

    fun setQuery(q: String) { _uiQuery.value = q }
    fun setFilterDone(done: Boolean?) { _filterDone.value = done }


    fun setSort(sort: SortType) { _sortType.value = sort }

    fun addTask(title: String, description: String?, category: String, priority: String, dueDate: Long?) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val entity = TaskEntity(
                id = UUID.randomUUID().toString(),
                title = title,
                description = description,
                category = category,
                priority = priority,
                isDone = false,
                createdAt = System.currentTimeMillis(),
                dueDate = dueDate
            )
            repo.insert(entity)
        }
    }

    fun updateTask(task: TaskEntity) = viewModelScope.launch { repo.update(task) }
    fun deleteTask(task: TaskEntity) = viewModelScope.launch { repo.delete(task) }

    fun toggleDone(task: TaskEntity) = viewModelScope.launch {
        repo.update(task.copy(isDone = !task.isDone))
    }


    val sortState = _sortType

    suspend fun getById(id: String) = repo.getById(id)
}
