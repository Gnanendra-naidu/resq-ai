package com.resqai

import com.resqai.domain.assistant.OfflineSafetyEngine
import com.resqai.domain.model.AssistantLanguage
import org.junit.Assert.*
import org.junit.Test

class OfflineSafetyEngineTest {
    @Test
    fun `offline engine answers fire and flood in English, Telugu, and Hindi with 112`() {
        val en = OfflineSafetyEngine.answer("There is a fire in the hostel", AssistantLanguage.ENGLISH, emptyList())
        assertTrue(en.answer.contains("112"))

        val te = OfflineSafetyEngine.answer("వరద నీరు వస్తోంది", AssistantLanguage.TELUGU, emptyList())
        assertTrue(te.answer.contains("112"))

        val hi = OfflineSafetyEngine.answer("आग लग गई है", AssistantLanguage.HINDI, emptyList())
        assertTrue(hi.answer.contains("112"))
    }
}
