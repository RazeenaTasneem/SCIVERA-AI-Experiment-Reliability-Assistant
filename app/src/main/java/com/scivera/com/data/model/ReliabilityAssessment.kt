package com.scivera.com.data.model

enum class ReliabilityVerdict(val displayName: String) {
    VALID("VALID"),
    REPEAT("REPEAT"),
    INCONCLUSIVE("INCONCLUSIVE")
}

enum class IssueSeverity {
    WARNING,
    ERROR
}

data class ReliabilityIssue(
    val code: String,
    val description: String,
    val severity: IssueSeverity
)

/**
 * Output of SciVera rule-based validation engine.
 */
data class ReliabilityAssessment(
    val verdict: ReliabilityVerdict,
    val scorePercentage: Int, // 0 - 100 confidence rating
    val issues: List<ReliabilityIssue> = emptyList(),
    val recommendations: List<String> = emptyList(),
    val summaryExplanation: String = ""
)
