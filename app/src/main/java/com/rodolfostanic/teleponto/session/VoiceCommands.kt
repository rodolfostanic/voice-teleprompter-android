package com.rodolfostanic.teleponto.session

import com.rodolfostanic.teleponto.overlay.KeyAction
import com.rodolfostanic.teleponto.script.SpeechLang
import com.rodolfostanic.teleponto.script.WordNorm

/**
 * Maps spoken phrases (e.g. "voltar ao início") to [KeyAction]s and matches them against the recognizer's tail.
 */
object VoiceCommands {
    fun parse(raw: String?): Map<KeyAction, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        val out = LinkedHashMap<KeyAction, String>()
        for (line in raw.lineSequence()) {
            val idx = line.indexOf('\t')
            if (idx <= 0) continue
            val action = KeyAction.entries.firstOrNull { it.name == line.substring(0, idx) } ?: continue
            val phrase = line.substring(idx + 1).trim()
            if (phrase.isNotEmpty()) out[action] = phrase
        }
        return out
    }

    fun format(map: Map<KeyAction, String>): String =
        map.entries
            .filter { it.value.isNotBlank() }
            .joinToString("\n") { (action, phrase) ->
                val clean = phrase.replace('\n', ' ').replace('\t', ' ').trim()
                "${action.name}\t$clean"
            }

    fun compile(map: Map<KeyAction, String>, lang: SpeechLang): Map<KeyAction, List<String>> =
        map.mapNotNull { (action, phrase) ->
            val words = lang.words(phrase).map { foldWord(it, lang) }.filter { it.isNotEmpty() }
            if (words.isEmpty()) null else action to words
        }.toMap()

    /**
     * Returns the longest matching [KeyAction] whose normalized words appear at the end of [heardWords].
     */
    fun match(heardWords: List<String>, compiled: Map<KeyAction, List<String>>, lang: SpeechLang): KeyAction? {
        if (heardWords.isEmpty() || compiled.isEmpty()) return null
        val folded = heardWords.map { foldWord(it, lang) }
        var bestAction: KeyAction? = null
        var bestLen = 0
        for ((action, target) in compiled) {
            if (target.size <= bestLen || folded.size < target.size) continue
            val offset = folded.size - target.size
            var allMatch = true
            for (i in target.indices) {
                val h = folded[offset + i]
                val t = target[i]
                if (h != t && lang.similarity(h, t) < 0.9f) {
                    allMatch = false
                    break
                }
            }
            if (allMatch) {
                bestAction = action
                bestLen = target.size
            }
        }
        return bestAction
    }

    private fun foldWord(word: String, lang: SpeechLang): String =
        (lang.rules as? WordNorm)?.fold(word) ?: word
}
