package com.maasaathi.app

import com.maasaathi.app.data.SessionLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Unit tests for contraction session logic (pure JVM, timestamps passed in). */
class SessionLogicTest {

    private fun contraction(startSec: Long, durationSec: Long?) =
        SessionLogic.Contraction(
            startEpochMs = startSec * 1000,
            endEpochMs = durationSec?.let { (startSec + it) * 1000 }
        )

    @Test fun durationSec_completed() {
        assertEquals(45L, contraction(0, 45).durationSec)
    }

    @Test fun durationSec_ongoing_isZero() {
        assertEquals(0L, contraction(100, null).durationSec)
    }

    @Test fun lastIntervalSec_needsTwo() {
        assertNull(SessionLogic.lastIntervalSec(emptyList()))
        assertNull(SessionLogic.lastIntervalSec(listOf(contraction(0, 30))))
    }

    @Test fun lastIntervalSec_betweenLastTwoStarts() {
        val list = listOf(contraction(0, 30), contraction(300, 40), contraction(540, 50))
        assertEquals(240L, SessionLogic.lastIntervalSec(list))
    }

    @Test fun lastIntervalSec_unsortedInput() {
        val list = listOf(contraction(540, 50), contraction(0, 30), contraction(300, 40))
        assertEquals(240L, SessionLogic.lastIntervalSec(list))
    }

    @Test fun averageDurationSec_ignoresOngoing() {
        val list = listOf(contraction(0, 30), contraction(300, 60), contraction(600, null))
        assertEquals(45L, SessionLogic.averageDurationSec(list))
    }

    @Test fun averageDurationSec_noneCompleted_isNull() {
        assertNull(SessionLogic.averageDurationSec(emptyList()))
        assertNull(SessionLogic.averageDurationSec(listOf(contraction(0, null))))
    }

    @Test fun averageIntervalSec_meanOfGaps() {
        val list = listOf(contraction(0, 30), contraction(300, 30), contraction(660, 30))
        assertEquals(330L, SessionLogic.averageIntervalSec(list))
    }

    @Test fun averageIntervalSec_needsTwo() {
        assertNull(SessionLogic.averageIntervalSec(emptyList()))
        assertNull(SessionLogic.averageIntervalSec(listOf(contraction(0, 30))))
    }
}
