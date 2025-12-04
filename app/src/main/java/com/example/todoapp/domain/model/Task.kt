package com.example.todoapp.domain.model

import java.util.UUID

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    val category: Category = Category.OTHER,
    val priority: Priority = Priority.MEDIUM,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

enum class Priority { HIGH, MEDIUM, LOW }
enum class Category { WORK, PERSONAL, STUDY, OTHER }

