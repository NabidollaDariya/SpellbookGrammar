package com.owlquill.spellbookgrammar.model

import androidx.compose.ui.graphics.Color
import com.owlquill.spellbookgrammar.ui.theme.AmberGold
import com.owlquill.spellbookgrammar.ui.theme.BadgerBlack
import com.owlquill.spellbookgrammar.ui.theme.CrimsonRed
import com.owlquill.spellbookgrammar.ui.theme.EagleBronze
import com.owlquill.spellbookgrammar.ui.theme.EmeraldGreen
import com.owlquill.spellbookgrammar.ui.theme.GryffindorGold
import com.owlquill.spellbookgrammar.ui.theme.SapphireBlue
import com.owlquill.spellbookgrammar.ui.theme.SerpentSilver

enum class House(
    val id: String,
    val title: String,
    val russianSubtitle: String,
    val mascot: String,
    val traits: String,
    val description: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val grammarFocus: String
) {
    CRIMSON_LIONS(
        id = "crimson_lions",
        title = "Crimson Lions",
        russianSubtitle = "Гриффиндор",
        mascot = "🦁",
        traits = "Храбрость • Смелость • Решительность",
        description = "Для тех, кто не боится сложных времён, условных предложений и смелых приключений.",
        primaryColor = CrimsonRed,
        secondaryColor = GryffindorGold,
        grammarFocus = "Conditionals & Past Adventures"
    ),
    EMERALD_SERPENTS(
        id = "emerald_serpents",
        title = "Emerald Serpents",
        russianSubtitle = "Слизерин",
        mascot = "🐍",
        traits = "Амбиции • Стратегия • Лидерство",
        description = "Для тех, кто мыслит стратегически и безупречно владеет модальными глаголами и правилами.",
        primaryColor = EmeraldGreen,
        secondaryColor = SerpentSilver,
        grammarFocus = "Modals & Power Structures"
    ),
    SAPPHIRE_EAGLES(
        id = "sapphire_eagles",
        title = "Sapphire Eagles",
        russianSubtitle = "Когтевран",
        mascot = "🦅",
        traits = "Интеллект • Мудрость • Точность",
        description = "Для исследователей логики языка: артикли, предлоги и тонкие различия времён.",
        primaryColor = SapphireBlue,
        secondaryColor = EagleBronze,
        grammarFocus = "Articles, Prepositions & Precision"
    ),
    AMBER_BADGERS(
        id = "amber_badgers",
        title = "Amber Badgers",
        russianSubtitle = "Пуффендуй",
        mascot = "🦡",
        traits = "Трудолюбие • Верность • Терпение",
        description = "Для тех, кто шаг за шагом строит прочный фундамент в Present Simple и регулярной практике.",
        primaryColor = AmberGold,
        secondaryColor = BadgerBlack,
        grammarFocus = "Present Simple & Continuous"
    );

    companion object {
        fun fromId(id: String): House = entries.find { it.id == id } ?: CRIMSON_LIONS
    }
}

enum class WizardRank(val title: String, val minXp: Int) {
    FIRST_YEAR("First-Year Student", 0),
    APPRENTICE("Apprentice Caster", 50),
    OWL_SCHOLAR("O.W.L. Candidate", 120),
    NEWT_ADEPT("N.E.W.T. Scholar", 220),
    GRAMMAR_MASTER("Grammar Master", 350);

    companion object {
        fun fromXp(xp: Int): WizardRank =
            entries.lastOrNull { xp >= it.minXp } ?: FIRST_YEAR

        fun nextRank(xp: Int): WizardRank? =
            entries.firstOrNull { xp < it.minXp }
    }
}

data class TextSegment(
    val text: String,
    val isHighlighted: Boolean = false
)

data class HighlightedExample(
    val segments: List<TextSegment>,
    val translation: String
)

data class GrammarLecture(
    val id: String,
    val moduleNumber: Int,
    val title: String,
    val spellName: String,
    val houseAffinity: House,
    val levelTag: String,
    val formula: String,
    val shortSummary: String,
    val explanation: String,
    val examples: List<HighlightedExample>,
    val commonMistake: String
)

enum class QuestionType(val label: String) {
    VERB_FORM("Выбор формы глагола"),
    ARTICLE_PREPOSITION("Вставка артикля / предлога"),
    FIND_MISTAKE("Поиск ошибки в предложении")
}

data class QuizQuestion(
    val id: String,
    val type: QuestionType,
    val houseSpeaker: House,
    val scenario: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class GrammarQuiz(
    val id: String,
    val lectureId: String,
    val title: String,
    val houseAffinity: House,
    val pointsPerQuestion: Int,
    val questions: List<QuizQuestion>
)

data class UserProfile(
    val name: String,
    val email: String,
    val house: House,
    val xp: Int = 0,
    val completedLectureIds: Set<String> = emptySet(),
    val quizScores: Map<String, Int> = emptyMap(),
    val completedGames: Set<String> = emptySet(),
    val completedChapters: Set<String> = emptySet(),
    val storySound: Boolean = true
)
