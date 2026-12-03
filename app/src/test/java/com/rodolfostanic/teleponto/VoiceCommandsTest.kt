package com.rodolfostanic.teleponto.session

import com.rodolfostanic.teleponto.overlay.KeyAction
import com.rodolfostanic.teleponto.script.SpeechLang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceCommandsTest {
    @Test
    fun parseAndFormatRoundTrip() {
        val map = mapOf(
            KeyAction.PAUSE to "pausar leitura",
            KeyAction.RESTART to "voltar ao início",
        )
        val parsed = VoiceCommands.parse(VoiceCommands.format(map))
        assertEquals(map, parsed)
        assertEquals(emptyMap<KeyAction, String>(), VoiceCommands.parse(""))
    }

    @Test
    fun matchesPhraseAtTailIgnoringAccentsAndCase() {
        val compiled = VoiceCommands.compile(
            mapOf(
                KeyAction.RESTART to "Voltar ao início!",
                KeyAction.PAUSE to "Pausar",
            ),
            SpeechLang.PT,
        )
        val heard = SpeechLang.PT.words("agora vamos voltar ao inicio")
        assertEquals(KeyAction.RESTART, VoiceCommands.match(heard, compiled, SpeechLang.PT))

        val unrelated = SpeechLang.PT.words("hoje o dia está ótimo")
        assertNull(VoiceCommands.match(unrelated, compiled, SpeechLang.PT))
    }

    @Test
    fun prefersLongestMatchingCommand() {
        val compiled = VoiceCommands.compile(
            mapOf(
                KeyAction.BACK to "voltar",
                KeyAction.RESTART to "agora voltar",
            ),
            SpeechLang.PT,
        )
        val heard = SpeechLang.PT.words("por favor agora voltar")
        assertEquals(KeyAction.RESTART, VoiceCommands.match(heard, compiled, SpeechLang.PT))
    }
}
