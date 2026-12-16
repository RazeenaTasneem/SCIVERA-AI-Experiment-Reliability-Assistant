package com.scivera.com.domain.template

import com.scivera.com.data.model.ExperimentSession
import com.scivera.com.data.model.ExperimentSubject

/**
 * Interface contract for Member 3 (Experiment Templates & Reports Module).
 * Teammate 3 will define physics, chemistry, and biology templates.
 */
interface ExperimentTemplate {
    val templateId: String
    val title: String
    val subject: ExperimentSubject
    val description: String
    val requiredParameters: List<String>
    val requiresSensorStability: Boolean

    fun createInitialSession(): ExperimentSession
}

interface TemplateProvider {
    fun getAvailableTemplates(subject: ExperimentSubject? = null): List<ExperimentTemplate>
    fun getTemplateById(id: String): ExperimentTemplate?
}
