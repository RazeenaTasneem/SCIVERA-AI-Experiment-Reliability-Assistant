package com.scivera.com.data.model

import java.util.UUID

/**
 * Represents an image captured during setup or measurement verification.
 */
data class ImageReference(
    val id: String = UUID.randomUUID().toString(),
    val uriString: String,
    val label: String,
    val timestampMs: Long = System.currentTimeMillis()
)

/**
 * Represents a manual scientific measurement entered by the experimenter.
 */
data class ManualMeasurement(
    val id: String = UUID.randomUUID().toString(),
    val parameterName: String,
    val value: Double,
    val unit: String,
    val timestampMs: Long = System.currentTimeMillis()
)
