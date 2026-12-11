package com.owlquill.spellbookgrammar
import com.owlquill.spellbookgrammar.data.StoryRepository
import org.junit.Assert.*
import org.junit.Test
class StoryRepositoryTest {
    @Test fun contentAndUnlocking() {
        val chapters = StoryRepository.chapters
        assertEquals(15, chapters.size)
        assertEquals(75, chapters.sumOf { it.questions.size })
        assertEquals(15, chapters.map { it.id }.toSet().size)
        chapters.forEachIndexed { i, chapter ->
            assertTrue(StoryRepository.isUnlocked(i, chapters.take(i).map { it.id }.toSet()))
            if (i > 0) assertFalse(StoryRepository.isUnlocked(i, emptySet()))
            chapter.questions.forEach { q ->
                assertEquals(3, (q.distractors + q.answer).toSet().size)
                assertTrue(q.prompt.contains("___"))
            }
        }
    }
}
