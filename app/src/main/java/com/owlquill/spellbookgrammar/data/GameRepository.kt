package com.owlquill.spellbookgrammar.data

data class GameLevel(val id: String, val icon: String, val title: String, val description: String, val reward: Int)
data class PotionRecipe(val words: List<String>, val translation: String)
data class MemoryCard(val id: Int, val pair: Int, val text: String)

object GameRepository {
    val levels = listOf(
        GameLevel("duel", "⚔️", "Magic Duel", "Арена: победи тёмного мага", 50),
        GameLevel("potion", "⚗️", "Potion Master", "Лаборатория: собери три зелья", 60),
        GameLevel("memory", "🃏", "Memory Spells", "Библиотека: найди шесть пар", 60),
        GameLevel("maze", "🗝️", "Forbidden Maze", "Подземелье: найди сундук", 80),
        GameLevel("boss", "🐉", "Boss Battle", "Логово: победи дракона", 100)
    )
    val recipes = listOf(
        PotionRecipe(listOf("She", "studies", "English", "every", "day"), "Она изучает английский каждый день."),
        PotionRecipe(listOf("They", "are", "making", "a", "potion"), "Они готовят зелье."),
        PotionRecipe(listOf("We", "visited", "the", "castle", "yesterday"), "Мы посетили замок вчера."),
        PotionRecipe(listOf("He", "can", "cast", "a", "spell"), "Он умеет произносить заклинание."),
        PotionRecipe(listOf("I", "will", "help", "you", "tomorrow"), "Я помогу тебе завтра.")
    )
    val pairs = listOf("go" to "went", "see" to "saw", "write" to "wrote", "take" to "took", "make" to "made", "find" to "found")
    fun memoryDeck() = pairs.flatMapIndexed { i, pair ->
        listOf(MemoryCard(i * 2, i, pair.first), MemoryCard(i * 2 + 1, i, pair.second))
    }.shuffled()
    val maze = listOf("S..#...", "##G#.#.", "...#.#.", ".###G#.", "....G#.", "######.", "......E")
    // S = start, E = exit, # = wall, G = grammar gate.
    fun questions() = GrammarContentRepository.quizzes.flatMap { it.questions }.shuffled()
}
