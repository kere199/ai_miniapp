package com.example.ai

data class MainState(
    val topic: String = "",
    val questions: List<QA> = emptyList(),
    val isLoading: Boolean = false
)

data class QA(
    val question: String,
    val answer: String,
    val isExpanded: Boolean = false
)