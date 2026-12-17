package com.scivera.com.domain.report

import com.scivera.com.data.model.ExperimentSession
import com.scivera.com.data.model.ReliabilityVerdict
import com.scivera.com.domain.validation.RuleBasedValidationEngine
import com.scivera.com.domain.validation.ValidationEngine

/**
 * Concrete implementation of [ReportPresenter] converting an [ExperimentSession]'s assessment into [ReportData].
 */
class DefaultReportPresenter(
    private val validationEngine: ValidationEngine = RuleBasedValidationEngine()
) : ReportPresenter {

    override fun buildReportData(session: ExperimentSession): ReportData {
        val assessment = session.assessment ?: validationEngine.validateSession(session)
        val assessedSession = session.copy(assessment = assessment)

        val headline = "Verdict: ${assessment.verdict.displayName} (${assessment.scorePercentage}%)"

        val colorHex = when (assessment.verdict) {
            ReliabilityVerdict.VALID -> "#4CAF50"      // Green
            ReliabilityVerdict.REPEAT -> "#FF9800"     // Orange
            ReliabilityVerdict.INCONCLUSIVE -> "#F44336"// Red
        }

        val detailedFindings = mutableListOf<String>()
        detailedFindings.add(assessment.summaryExplanation)
        if (assessment.issues.isEmpty()) {
            detailedFindings.add("No experimental issues detected. Measurement reliability is high.")
        } else {
            assessment.issues.forEach { issue ->
                detailedFindings.add("[${issue.severity.name}] ${issue.description}")
            }
        }

        val actionItems = if (assessment.recommendations.isEmpty()) {
            listOf("Follow standard laboratory safety procedures and maintain apparatus stability.")
        } else {
            assessment.recommendations
        }

        return ReportData(
            session = assessedSession,
            headlineVerdict = headline,
            colorHex = colorHex,
            detailedFindings = detailedFindings,
            actionItems = actionItems
        )
    }
}
