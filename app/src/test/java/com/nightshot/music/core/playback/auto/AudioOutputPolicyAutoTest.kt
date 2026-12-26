package com.nightshot.music.core.playback.auto

import com.nightshot.music.core.audio.AudioOutputPolicy
import com.nightshot.music.core.audio.AudioRouting
import com.nightshot.music.core.audio.OutputPcmMode
import com.nightshot.music.core.audio.PcmEncoding
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioOutputPolicyAutoTest {

    @Test
    fun `android auto forces safe 16-bit PCM and disables float output`() {
        assertTrue(
            AudioOutputPolicy.shouldUseFloatOutput(
                requestedMode = OutputPcmMode.FLOAT_32,
                routeKind = AudioRouting.Kind.USB,
                advertisesPcmFloat = true,
                isAndroidAutoActive = false,
            )
        )
        assertFalse(
            AudioOutputPolicy.shouldUseFloatOutput(
                requestedMode = OutputPcmMode.FLOAT_32,
                routeKind = AudioRouting.Kind.USB,
                advertisesPcmFloat = true,
                isAndroidAutoActive = true,
            )
        )
        assertFalse(
            AudioOutputPolicy.shouldUseFloatOutput(
                requestedMode = OutputPcmMode.FLOAT_32,
                routeKind = AudioRouting.Kind.BLUETOOTH,
                advertisesPcmFloat = true,
                isAndroidAutoActive = true,
            )
        )

        assertEquals(
            PcmEncoding.PCM_16BIT,
            AudioOutputPolicy.resolveBitPerfectEncoding(
                inputEncoding = PcmEncoding.PCM_24BIT_PACKED,
                routeKind = AudioRouting.Kind.USB,
                routeSupports24Bit = true,
                routeSupportsFloat = true,
                isAndroidAutoActive = true,
            )
        )
        assertEquals(
            PcmEncoding.PCM_24BIT_PACKED,
            AudioOutputPolicy.resolveBitPerfectEncoding(
                inputEncoding = PcmEncoding.PCM_24BIT_PACKED,
                routeKind = AudioRouting.Kind.USB,
                routeSupports24Bit = true,
                routeSupportsFloat = true,
                isAndroidAutoActive = false,
            )
        )
    }
}
