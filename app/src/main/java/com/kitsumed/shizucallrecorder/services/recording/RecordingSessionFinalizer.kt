package com.kitsumed.shizucallrecorder.services.recording

/**
 * Finalizes the app-owned encoder even when the remote Shizuku stop call fails.
 */
internal class RecordingSessionFinalizer(
    private val stopRemote: () -> Unit,
    private val finishLocal: () -> Unit,
    private val releaseLocal: () -> Unit,
) {

    fun release() {
        runCatching { stopRemote() }
        runCatching { finishLocal() }
        runCatching { releaseLocal() }
    }
}
