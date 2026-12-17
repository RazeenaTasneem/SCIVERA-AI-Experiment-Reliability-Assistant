package com.scivera.com.domain.template

import com.scivera.com.data.model.ExperimentDataSource
import com.scivera.com.data.model.ExperimentItem
import com.scivera.com.data.model.ExperimentSession
import com.scivera.com.data.model.ExperimentSubject

/**
 * Concrete implementation of [ExperimentTemplate] backed by an [ExperimentItem].
 */
class DefaultExperimentTemplate(
    val item: ExperimentItem
) : ExperimentTemplate {

    override val templateId: String
        get() = item.id

    override val title: String
        get() = item.title

    override val subject: ExperimentSubject
        get() = item.subject

    override val description: String
        get() = item.description

    override val requiredParameters: List<String>
        get() = item.equipmentList

    override val requiresSensorStability: Boolean
        get() = item.subject == ExperimentSubject.PHYSICS

    override fun createInitialSession(): ExperimentSession {
        return ExperimentSession(
            name = item.title,
            subject = item.subject
        )
    }
}

/**
 * Concrete implementation of [TemplateProvider] reusing [ExperimentDataSource].
 */
class DefaultTemplateProvider(
    private val dataSource: ExperimentDataSource = ExperimentDataSource
) : TemplateProvider {

    override fun getAvailableTemplates(subject: ExperimentSubject?): List<ExperimentTemplate> {
        val subjects = if (subject != null) listOf(subject) else ExperimentSubject.entries
        return subjects.flatMap { sub ->
            dataSource.getExperimentsForSubject(sub).map { DefaultExperimentTemplate(it) }
        }
    }

    override fun getTemplateById(id: String): ExperimentTemplate? {
        return getAvailableTemplates().find { it.templateId == id }
    }
}
