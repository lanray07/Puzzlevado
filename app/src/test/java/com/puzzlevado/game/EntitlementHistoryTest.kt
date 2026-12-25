package com.puzzlevado.game

import org.junit.Assert.*
import org.junit.Test

class EntitlementHistoryTest {
    private val history = EntitlementHistory()

    @Test fun unknownOrMalformedReceiptsDoNotUnlock() {
        history.record("a", "other", true, false)
        history.record("b", SKU, false, false)
        history.record(null, SKU, true, false)
        history.record("", SKU, true, false)
        assertFalse(history.active)
    }

    @Test fun duplicatePagesAndLateReversal() {
        repeat(2) { history.record("one", SKU, true, false) }
        assertTrue(history.active)
        history.record("one", SKU, true, true)
        history.record("one", SKU, true, false)
        assertFalse(history.active)
    }

    @Test fun repurchaseSurvivesOldRefund() {
        history.record("old", SKU, true, true)
        history.record("new", SKU, true, false)
        assertTrue(history.active)
    }

    @Test fun restoreStartsWithNoPriorAccountState() {
        history.record("one", SKU, true, false)
        history.reset()
        assertFalse(history.active)
    }
}
