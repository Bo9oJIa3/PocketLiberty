package com.armsx3

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GtaIvMobileProfileTest {
    @Test fun recognizesOnlyTheSupportedGtaIvSerials() {
        assertTrue(GtaIvMobileProfile.matchesPath("/games/BLUS30682/PS3_GAME/USRDIR/EBOOT.BIN"))
        assertTrue(GtaIvMobileProfile.matchesPath("content://storage/NPUB30702"))
        assertTrue(GtaIvMobileProfile.matchesPath("/mnt/usb/BLUS30127.iso"))
        assertFalse(GtaIvMobileProfile.matchesPath("/games/BLES01128/"))
        assertFalse(GtaIvMobileProfile.matchesPath("/games/GTA_IV_unverified/"))
        assertTrue(GtaIvMobileProfile.matchesSerial("BLUS30682"))
        assertTrue(GtaIvMobileProfile.matchesSerial("npub30702"))
        assertFalse(GtaIvMobileProfile.matchesSerial("BLES01128"))
    }

    @Test fun profileWritesThirtySettingsAndClearsSecondaryCap() {
        lateinit var result: GtaIvMobileProfile.Result
        val writes = Rpcs3Settings.recordWrites { result = GtaIvMobileProfile.apply() }
        assertEquals(31, writes.size)
        assertEquals(31, result.accepted)
        assertEquals(0, result.rejected)
        assertEquals("\"Vulkan\"", writes["Video@@Renderer"])
        assertEquals("50", writes["Video@@Resolution Scale"])
        assertEquals("\"30\"", writes["Video@@Frame limit"])
        assertEquals("0.0", writes["Video@@Second Frame Limit"])
    }

    @Test fun compatibilityPresetUsesConservativeVerifiedNodes() {
        lateinit var result: GtaIvMobileProfile.Result
        val writes = Rpcs3Settings.recordWrites { result = GtaIvMobileProfile.applyCompatibility() }
        assertEquals(17, writes.size)
        assertEquals(17, result.accepted)
        assertEquals(0, result.rejected)
        assertEquals("35", writes["Video@@Resolution Scale"])
        assertEquals("true", writes["Core@@Accurate SPU DMA"])
        assertEquals("true", writes["Video@@Strict Rendering Mode"])
        assertEquals("\"Off\"", writes["Video@@Frame Generation"])
        assertEquals("\"Off\"", writes["Video@@ZeroFG Frame Generation"])
    }
}
