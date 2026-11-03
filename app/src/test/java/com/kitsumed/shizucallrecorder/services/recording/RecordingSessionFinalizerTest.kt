package com.kitsumed.shizucallrecorder.services.recording

import org.junit.Assert.assertEquals
import org.junit.Test

class RecordingSessionFinalizerTest {

    @Test
    fun localEncoderIsFinalizedWhenRemoteStopFails() {
        val events = mutableListOf<String>()
        val finalizer = RecordingSessionFinalizer(
            stopRemote = {
                events += "remote-stop"
                error("binder died")
            },
            finishLocal = { events += "local-finish" },
            releaseLocal = { events += "local-release" }
        )

        finalizer.release()

        assertEquals(listOf("remote-stop", "local-finish", "local-release"), events)
    }
}
