package com.owlquill.spellbookgrammar

import com.owlquill.spellbookgrammar.data.GrammarContentRepository
import com.owlquill.spellbookgrammar.model.House
import com.owlquill.spellbookgrammar.model.WizardRank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpellbookLogicTest {

    @Test
    fun allLecturesAndQuizzesArePresent() {
        assertEquals(6, GrammarContentRepository.lectures.size)
        assertEquals(19, GrammarContentRepository.quizzes.size)
        GrammarContentRepository.quizzes.forEach { quiz ->
            assertTrue(quiz.questions.isNotEmpty())
            quiz.questions.forEach { q ->
                assertTrue(q.correctIndex in q.options.indices)
            }
        }
    }

    @Test
    fun rankProgressionWorksCorrectly() {
        assertEquals(WizardRank.FIRST_YEAR, WizardRank.fromXp(0))
        assertEquals(WizardRank.APPRENTICE, WizardRank.fromXp(60))
        assertEquals(WizardRank.OWL_SCHOLAR, WizardRank.fromXp(150))
        assertEquals(WizardRank.NEWT_ADEPT, WizardRank.fromXp(250))
        assertEquals(WizardRank.GRAMMAR_MASTER, WizardRank.fromXp(400))
    }

    @Test
    fun houseLookupWorks() {
        assertEquals(House.SAPPHIRE_EAGLES, House.fromId("sapphire_eagles"))
        assertEquals(House.CRIMSON_LIONS, House.fromId("unknown_house"))
    }
}
