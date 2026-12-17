package com.scivera.com.domain.template

import com.scivera.com.data.model.ExperimentSubject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DefaultTemplateProviderTest {

    private lateinit var provider: DefaultTemplateProvider

    @Before
    fun setUp() {
        provider = DefaultTemplateProvider()
    }

    @Test
    fun getAvailableTemplates_returnsAllSixExperiments_whenNoFilter() {
        val templates = provider.getAvailableTemplates()
        assertEquals(6, templates.size)
    }

    @Test
    fun getAvailableTemplates_filtersBySubjectCorrectly() {
        val physicsTemplates = provider.getAvailableTemplates(ExperimentSubject.PHYSICS)
        assertEquals(2, physicsTemplates.size)
        assertTrue(physicsTemplates.all { it.subject == ExperimentSubject.PHYSICS })

        val chemistryTemplates = provider.getAvailableTemplates(ExperimentSubject.CHEMISTRY)
        assertEquals(2, chemistryTemplates.size)
        assertTrue(chemistryTemplates.all { it.subject == ExperimentSubject.CHEMISTRY })

        val biologyTemplates = provider.getAvailableTemplates(ExperimentSubject.BIOLOGY)
        assertEquals(2, biologyTemplates.size)
        assertTrue(biologyTemplates.all { it.subject == ExperimentSubject.BIOLOGY })
    }

    @Test
    fun getTemplateById_returnsCorrectTemplate() {
        val template = provider.getTemplateById("phys_pendulum")
        assertNotNull(template)
        assertEquals("Simple Pendulum Period Measurement", template?.title)
        assertEquals(ExperimentSubject.PHYSICS, template?.subject)
    }

    @Test
    fun createInitialSession_createsSessionWithCorrectNameAndSubject() {
        val template = provider.getTemplateById("chem_titration")
        assertNotNull(template)

        val session = template!!.createInitialSession()
        assertEquals("Acid-Base Titration Variance Check", session.name)
        assertEquals(ExperimentSubject.CHEMISTRY, session.subject)
        assertTrue(session.manualMeasurements.isEmpty())
        assertTrue(session.setupImages.isEmpty())
    }
}
