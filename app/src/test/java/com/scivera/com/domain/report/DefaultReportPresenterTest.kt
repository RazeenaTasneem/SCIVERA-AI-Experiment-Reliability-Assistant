package com.scivera.com.domain.report

import com.scivera.com.data.model.ExperimentSession
import com.scivera.com.data.model.ExperimentSubject
import com.scivera.com.data.model.ImageReference
import com.scivera.com.data.model.ManualMeasurement
import com.scivera.com.data.model.ReliabilityVerdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DefaultReportPresenterTest {

    private lateinit var presenter: DefaultReportPresenter

    @Before
    fun setUp() {
        presenter = DefaultReportPresenter()
    }

    @Test
    fun buildReportData_convertsValidSessionToReportData() {
        val session = ExperimentSession(
            name = "Valid Physics Test",
            subject = ExperimentSubject.PHYSICS,
            setupImages = listOf(ImageReference(uriString = "content://test/setup.jpg", label = "Setup")),
            manualMeasurements = listOf(ManualMeasurement(parameterName = "Time", value = 2.0, unit = "s"))
        )

        val reportData = presenter.buildReportData(session)

        assertNotNull(reportData.session.assessment)
        assertEquals(ReliabilityVerdict.VALID, reportData.session.assessment?.verdict)
        assertTrue(reportData.headlineVerdict.contains("VALID"))
        assertEquals("#4CAF50", reportData.colorHex)
        assertTrue(reportData.detailedFindings.isNotEmpty())
    }

    @Test
    fun buildReportData_convertsInconclusiveSessionToReportData() {
        val emptySession = ExperimentSession(
            name = "Empty Session",
            subject = ExperimentSubject.CHEMISTRY
        )

        val reportData = presenter.buildReportData(emptySession)

        assertEquals(ReliabilityVerdict.INCONCLUSIVE, reportData.session.assessment?.verdict)
        assertTrue(reportData.headlineVerdict.contains("INCONCLUSIVE"))
        assertEquals("#F44336", reportData.colorHex)
        assertTrue(reportData.actionItems.isNotEmpty())
    }

    @Test
    fun buildReportData_convertsRepeatSessionToReportData() {
        val highVarianceSession = ExperimentSession(
            name = "High Variance Titration",
            subject = ExperimentSubject.CHEMISTRY,
            setupImages = listOf(ImageReference(uriString = "content://test/chem.jpg", label = "Setup")),
            manualMeasurements = listOf(
                ManualMeasurement(parameterName = "Volume", value = 10.0, unit = "mL"),
                ManualMeasurement(parameterName = "Volume", value = 30.0, unit = "mL")
            )
        )

        val reportData = presenter.buildReportData(highVarianceSession)

        assertEquals(ReliabilityVerdict.REPEAT, reportData.session.assessment?.verdict)
        assertTrue(reportData.headlineVerdict.contains("REPEAT"))
        assertEquals("#FF9800", reportData.colorHex)
        assertTrue(reportData.actionItems.isNotEmpty())
    }

    @Test
    fun buildReportData_attachesAssessment_whenInitialSessionAssessmentIsNull() {
        val unassessedSession = ExperimentSession(
            name = "Unassessed Physics Session",
            subject = ExperimentSubject.PHYSICS,
            setupImages = listOf(ImageReference(uriString = "content://test/setup.jpg", label = "Setup")),
            manualMeasurements = listOf(ManualMeasurement(parameterName = "Time", value = 2.0, unit = "s"))
        )

        assertNull(unassessedSession.assessment)

        val reportData = presenter.buildReportData(unassessedSession)

        assertNotNull(reportData.session.assessment)
        assertEquals(ReliabilityVerdict.VALID, reportData.session.assessment?.verdict)
        assertEquals(100, reportData.session.assessment?.scorePercentage)
        assertTrue(reportData.headlineVerdict.contains("VALID"))
    }
}
