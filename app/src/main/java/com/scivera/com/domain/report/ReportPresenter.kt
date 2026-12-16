package com.scivera.com.domain.report

import com.scivera.com.data.model.ExperimentSession

data class ReportData(
    val session: ExperimentSession,
    val headlineVerdict: String,
    val colorHex: String,
    val detailedFindings: List<String>,
    val actionItems: List<String>
)

/**
 * Interface contract for Member 3 (Reports & Verdict Explanations).
 * Teammate 3 will build report views and verdict details.
 */
interface ReportPresenter {
    fun buildReportData(session: ExperimentSession): ReportData
}
