package com.scivera.com.domain.validation

import com.scivera.com.data.model.ExperimentSession
import com.scivera.com.data.model.ReliabilityAssessment

/**
 * Interface contract for the rule-based scientific reliability validation engine.
 */
interface ValidationEngine {
    fun validateSession(session: ExperimentSession): ReliabilityAssessment
}
