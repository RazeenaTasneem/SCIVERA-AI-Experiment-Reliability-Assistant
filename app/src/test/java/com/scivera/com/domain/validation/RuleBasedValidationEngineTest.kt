package com.scivera.com.domain.validation

import com.scivera.com.data.model.ExperimentSession
import com.scivera.com.data.model.ExperimentSubject
import com.scivera.com.data.model.ImageReference
import com.scivera.com.data.model.ManualMeasurement
import com.scivera.com.data.model.ReliabilityVerdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RuleBasedValidationEngineTest {

    private lateinit var validationEngine: RuleBasedValidationEngine

    @Before
    fun setUp() {
        validationEngine = RuleBasedValidationEngine()
    }

    @Test
    fun validateSession_returnsInconclusive_whenNoMeasurementsRecorded() {
        val session = ExperimentSession(
            name = "Empty Physics Test",
            subject = ExperimentSubject.PHYSICS
        )

        val result = validationEngine.validateSession(session)

        assertEquals(ReliabilityVerdict.INCONCLUSIVE, result.verdict)
        assertTrue(result.issues.any { it.code == "MISSING_DATA" })
    }

    @Test
    fun validateSession_returnsValid_whenPhysicsSessionHasSetupImageAndData() {
        val session = ExperimentSession(
            name = "Complete Physics Trial",
            subject = ExperimentSubject.PHYSICS,
            setupImages = listOf(ImageReference(uriString = "content://test/setup.jpg", label = "Setup")),
            manualMeasurements = listOf(
                ManualMeasurement(parameterName = "Period", value = 2.01, unit = "s"),
                ManualMeasurement(parameterName = "Period", value = 2.03, unit = "s")
            )
        )

        val result = validationEngine.validateSession(session)

        assertEquals(ReliabilityVerdict.VALID, result.verdict)
        assertEquals(100, result.scorePercentage)
        assertTrue(result.issues.isEmpty())
    }

    @Test
    fun validateSession_detectsChemistryHighVariance() {
        val session = ExperimentSession(
            name = "Titration Trial",
            subject = ExperimentSubject.CHEMISTRY,
            setupImages = listOf(ImageReference(uriString = "content://test/chem.jpg", label = "Setup")),
            manualMeasurements = listOf(
                ManualMeasurement(parameterName = "Volume", value = 10.0, unit = "mL"),
                ManualMeasurement(parameterName = "Volume", value = 25.0, unit = "mL") // >30% variance
            )
        )

        val result = validationEngine.validateSession(session)

        assertTrue(result.issues.any { it.code == "CHEMISTRY_HIGH_VARIANCE" })
    }

    @Test
    fun validateSession_flagsBiologyQualitativeNotesOnly() {
        val session = ExperimentSession(
            name = "Plant Observation",
            subject = ExperimentSubject.BIOLOGY,
            observations = listOf("Leaves appear green and vibrant.")
        )

        val result = validationEngine.validateSession(session)

        assertTrue(result.issues.any { it.code == "BIOLOGY_QUALITATIVE_ONLY" })
    }
}
