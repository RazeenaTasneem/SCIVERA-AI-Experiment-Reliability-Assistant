package com.scivera.com.domain.camera

import com.scivera.com.data.model.ImageReference

/**
 * Interface contract for Member 2 (Camera & UI Module).
 * Teammate 2 will implement camera capture using CameraX.
 */
interface CameraCaptureManager {
    suspend fun capturePhoto(label: String): Result<ImageReference>
}
