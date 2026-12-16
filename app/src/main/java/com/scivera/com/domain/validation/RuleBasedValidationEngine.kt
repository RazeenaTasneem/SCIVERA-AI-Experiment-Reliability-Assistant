package com.scivera.com.domain.validation

import com.scivera.com.data.model.ExperimentSession
import com.scivera.com.data.model.ExperimentSubject
import com.scivera.com.data.model.IssueSeverity
import com.scivera.com.data.model.ReliabilityAssessment
import com.scivera.com.data.model.ReliabilityIssue
import com.scivera.com.data.model.ReliabilityVerdict
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Transparent rule-based scientific reliability engine.
 *
 * Evaluates session completeness, setup documentation, motion stability (when relevant to the discipline),
 * and measurement consistency.
 *
 * NOTE: This engine provides relative measurement reliability checks for educational laboratory practice.
 * It does not claim laboratory-grade calibration or absolute sensor accuracy.
 */
class RuleBasedValidationEngine : ValidationEngine {

    override fun validateSession(session: ExperimentSession): ReliabilityAssessment {
        val issues = mutableListOf<ReliabilityIssue>()
        val recommendations = mutableListOf<String>()

        var totalRulesEvaluated = 0
        var passedRules = 0

        // Check 1: Mandatory Manual Measurements Check
        totalRulesEvaluated++
        if (session.manualMeasurements.isEmpty()) {
            issues.add(
                ReliabilityIssue(
                    code = "MISSING_DATA",
                    description = "No manual measurements or data points were recorded for this session.",
                    severity = IssueSeverity.ERROR
                )
            )
            recommendations.add("Record at least one numerical measurement before submitting the experiment session.")
        } else {
            passedRules++
        }

        // Check 2: Setup Image Verification
        totalRulesEvaluated++
        if (session.setupImages.isEmpty()) {
            issues.add(
                ReliabilityIssue(
                    code = "MISSING_SETUP_DOCUMENTATION",
                    description = "No setup image was recorded to verify experimental apparatus arrangement.",
                    severity = IssueSeverity.WARNING
                )
            )
            recommendations.add("Capture a photo of the experimental setup to enable visual verification.")
        } else {
            passedRules++
        }

        // Check 3: Discipline-Specific Scientific Validation
        totalRulesEvaluated++
        val disciplinePassed = when (session.subject) {
            ExperimentSubject.PHYSICS -> validatePhysics(session, issues, recommendations)
            ExperimentSubject.CHEMISTRY -> validateChemistry(session, issues, recommendations)
            ExperimentSubject.BIOLOGY -> validateBiology(session, issues, recommendations)
        }
        if (disciplinePassed) passedRules++

        // Verdict & Score Calculation
        // Score is transparently defined as: (passedRules / totalRulesEvaluated) * 100
        val errorCount = issues.count { it.severity == IssueSeverity.ERROR }
        val warningCount = issues.count { it.severity == IssueSeverity.WARNING }

        val verdict = when {
            errorCount > 0 -> ReliabilityVerdict.INCONCLUSIVE
            warningCount >= 2 -> ReliabilityVerdict.REPEAT
            else -> ReliabilityVerdict.VALID
        }

        val calculatedScore = if (totalRulesEvaluated > 0) {
            (passedRules.toDouble() / totalRulesEvaluated.toDouble() * 100.0).toInt().coerceIn(0, 100)
        } else 0

        val summary = when (verdict) {
            ReliabilityVerdict.VALID -> "Session passed $passedRules of $totalRulesEvaluated discipline-specific reliability criteria."
            ReliabilityVerdict.REPEAT -> "Session completed $passedRules of $totalRulesEvaluated checks. High measurement variance or motion instability detected; repeating the trial is recommended."
            ReliabilityVerdict.INCONCLUSIVE -> "Session incomplete ($passedRules of $totalRulesEvaluated checks passed). Critical data or setup documentation is missing."
        }

        return ReliabilityAssessment(
            verdict = verdict,
            scorePercentage = calculatedScore,
            issues = issues,
            recommendations = recommendations.distinct(),
            summaryExplanation = summary
        )
    }

    /**
     * Physics Validation Rules:
     * - Requires sensor motion stability if phone is used as static reference / pendulum pivot.
     * - Checks for extreme acceleration spikes indicating physical impacts or drops.
     */
    private fun validatePhysics(
        session: ExperimentSession,
        issues: MutableList<ReliabilityIssue>,
        recommendations: MutableList<String>
    ): Boolean {
        var isSubValid = true
        val accelReadings = session.sensorData.accelerometerReadings
        val gyroReadings = session.sensorData.gyroscopeReadings

        if (accelReadings.isNotEmpty()) {
            val magnitudes = accelReadings.map { r ->
                sqrt((r.x * r.x + r.y * r.y + r.z * r.z).toDouble())
            }
            val minAcc = magnitudes.minOrNull() ?: 0.0
            val maxAcc = magnitudes.maxOrNull() ?: 0.0
            val range = maxAcc - minAcc
            if (range > 8.0) {
                issues.add(
                    ReliabilityIssue(
                        code = "PHYSICS_ACCEL_SPIKE",
                        description = "Significant acceleration shock/vibration detected (range: %.2f m/s²).".format(range),
                        severity = IssueSeverity.WARNING
                    )
                )
                recommendations.add("Mount device firmly or use a padded surface to prevent physical disturbance during physics trials.")
                isSubValid = false
            }
        }

        if (gyroReadings.isNotEmpty()) {
            val maxAngularVel = gyroReadings.maxOf { r ->
                sqrt((r.x * r.x + r.y * r.y + r.z * r.z).toDouble()).toFloat()
            }
            if (maxAngularVel > 2.0f) {
                issues.add(
                    ReliabilityIssue(
                        code = "PHYSICS_ROTATION_INSTABILITY",
                        description = "Device rotation instability detected during static physics observation (max rotational velocity: %.2f rad/s).".format(maxAngularVel),
                        severity = IssueSeverity.WARNING
                    )
                )
                recommendations.add("Ensure device orientation remains fixed when taking static physics measurements.")
                isSubValid = false
            }
        }

        return isSubValid
    }

    /**
     * Chemistry Validation Rules:
     * - Checks consistency across repeated chemical titrations / temperature readings when multiple measurements are recorded.
     */
    private fun validateChemistry(
        session: ExperimentSession,
        issues: MutableList<ReliabilityIssue>,
        recommendations: MutableList<String>
    ): Boolean {
        var isSubValid = true
        val values = session.manualMeasurements.map { it.value }

        if (values.size >= 2) {
            val mean = values.average()
            val maxDev = values.maxOf { abs(it - mean) }
            if (mean != 0.0 && (maxDev / abs(mean)) > 0.30) {
                issues.add(
                    ReliabilityIssue(
                        code = "CHEMISTRY_HIGH_VARIANCE",
                        description = "High relative variation (>30%) detected across recorded chemical measurements.",
                        severity = IssueSeverity.WARNING
                    )
                )
                recommendations.add("Check apparatus calibration, solution concentration, or temperature stabilization time.")
                isSubValid = false
            }
        }
        return isSubValid
    }

    /**
     * Biology Validation Rules:
     * - Qualitative notes alone do NOT guarantee validity without structured specimen data/photographs.
     */
    private fun validateBiology(
        session: ExperimentSession,
        issues: MutableList<ReliabilityIssue>,
        recommendations: MutableList<String>
    ): Boolean {
        var isSubValid = true

        val hasQuantitativeData = session.manualMeasurements.isNotEmpty()
        val hasSpecimenPhoto = session.instrumentImages.isNotEmpty() || session.setupImages.isNotEmpty()
        val hasNotes = session.observations.isNotEmpty()

        if (hasNotes && !hasQuantitativeData && !hasSpecimenPhoto) {
            issues.add(
                ReliabilityIssue(
                    code = "BIOLOGY_QUALITATIVE_ONLY",
                    description = "Biology session contains qualitative notes only. Qualitative notes alone do not verify experimental validity.",
                    severity = IssueSeverity.WARNING
                )
            )
            recommendations.add("Include numerical specimen measurements (e.g., length, cell count) or microscopic images to support qualitative notes.")
            isSubValid = false
        }

        return isSubValid
    }
}
