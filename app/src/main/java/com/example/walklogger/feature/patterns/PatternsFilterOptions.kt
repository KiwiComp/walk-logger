package com.example.walklogger.feature.patterns

import com.example.walklogger.core.model.BehaviourIssue
import com.example.walklogger.core.model.MedicalConcern

/** The filter choices that depend on what the user has logged or added. */
data class PatternsFilterOptions(
    val handlers: List<String> = emptyList(),
    val behaviourIssues: List<BehaviourIssue> = emptyList(),
    val medicalConcerns: List<MedicalConcern> = emptyList(),
)
