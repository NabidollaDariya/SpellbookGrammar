package com.owlquill.spellbookgrammar

import com.owlquill.spellbookgrammar.data.GameRepository
import org.junit.Assert.*
import org.junit.Test

class GameRepositoryTest {
    @Test fun uniqueLevels() {
        assertEquals(5, GameRepository.levels.map { it.id }.toSet().size)
        assertEquals(350, GameRepository.levels.sumOf { it.reward })
    }
    @Test fun memoryPairs() {
        val deck = GameRepository.memoryDeck()
        assertEquals(12, deck.size)
        assertEquals(12, deck.map { it.id }.toSet().size)
        assertTrue(deck.groupBy { it.pair }.values.all { it.size == 2 })
    }
    @Test fun mazeHasExitAndRequiresGates() {
        val maze = GameRepository.maze
        fun reachable(block: Pair<Int, Int>?): Boolean {
            val queue = ArrayDeque<Pair<Int, Int>>()
            val visited = mutableSetOf(0 to 0)
            queue.add(0 to 0)
            while (queue.isNotEmpty()) {
                val (r, c) = queue.removeFirst()
                if (maze[r][c] == 'E') return true
                for ((dr, dc) in listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)) {
                    val nr = r + dr; val nc = c + dc; val next = nr to nc
                    if (nr in maze.indices && nc in maze[nr].indices && maze[nr][nc] != '#' && next != block && visited.add(next)) queue.add(next)
                }
            }
            return false
        }
        assertTrue(reachable(null))
        maze.forEachIndexed { r, line -> line.forEachIndexed { c, tile -> if (tile == 'G') assertFalse(reachable(r to c)) } }
    }
    @Test fun grammarQuestionsValid() {
        val questions = GameRepository.questions()
        assertTrue(questions.isNotEmpty())
        assertTrue(questions.all { it.correctIndex in it.options.indices })
    }
}
