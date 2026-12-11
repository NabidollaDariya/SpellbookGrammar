package com.owlquill.spellbookgrammar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owlquill.spellbookgrammar.data.GrammarContentRepository
import com.owlquill.spellbookgrammar.model.GrammarQuiz
import com.owlquill.spellbookgrammar.model.UserProfile
import com.owlquill.spellbookgrammar.ui.components.HouseBadge
import com.owlquill.spellbookgrammar.ui.theme.*

@Composable
fun QuizzesScreen(
    user: UserProfile,
    initialQuizId: String? = null,
    onClearInitialQuiz: () -> Unit = {},
    onQuizFinished: (quizId: String, earnedPoints: Int) -> Unit
) {
    var activeQuiz by remember { mutableStateOf<GrammarQuiz?>(null) }

    LaunchedEffect(initialQuizId) {
        if (initialQuizId != null) {
            activeQuiz = GrammarContentRepository.quizzes.find { it.id == initialQuizId }
                ?: GrammarContentRepository.quizzes.find { it.lectureId == initialQuizId }
            onClearInitialQuiz()
        }
    }

    if (activeQuiz == null) {
        QuizListContent(
            user = user,
            onStartQuiz = { activeQuiz = it }
        )
    } else {
        ActiveQuizContent(
            quiz = activeQuiz!!,
            user = user,
            onFinish = { earnedPoints ->
                onQuizFinished(activeQuiz!!.id, earnedPoints)
                activeQuiz = null
            },
            onExit = { activeQuiz = null }
        )
    }
}

@Composable
private fun QuizListContent(
    user: UserProfile,
    onStartQuiz: (GrammarQuiz) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Магические испытания",
                color = Parchment,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Каждый правильный ответ приносит XP вам и очки в копилку факультета ${user.house.title} ${user.house.mascot}",
                color = ParchmentMuted,
                fontSize = 13.sp
            )
        }

        items(GrammarContentRepository.quizzes, key = { it.id }) { quiz ->
            val bestScore = user.quizScores[quiz.id]
            val maxScore = quiz.questions.size * quiz.pointsPerQuestion

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onStartQuiz(quiz) },
                colors = CardDefaults.cardColors(containerColor = DeepCard),
                border = BorderStroke(1.dp, quiz.houseAffinity.primaryColor.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HouseBadge(house = quiz.houseAffinity)
                        if (bestScore != null) {
                            Text(
                                text = "Рекорд: $bestScore / $maxScore",
                                color = MagicGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = quiz.title,
                        color = Parchment,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${quiz.questions.size} вопросов • до $maxScore очков для факультета",
                        color = ParchmentMuted,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveQuizContent(
    quiz: GrammarQuiz,
    user: UserProfile,
    onFinish: (Int) -> Unit,
    onExit: () -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isCompleted by remember { mutableStateOf(false) }

    if (isCompleted) {
        val totalEarned = correctCount * quiz.pointsPerQuestion
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = MagicGold,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Испытание завершено!",
                color = Parchment,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Верных ответов: $correctCount из ${quiz.questions.size}",
                color = ParchmentMuted,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "+$totalEarned очков для ${user.house.title} ${user.house.mascot}",
                color = MagicGold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = { onFinish(totalEarned) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = user.house.primaryColor,
                    contentColor = Parchment
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Забрать очки в профиль", fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    val question = quiz.questions[currentIndex]
    val answered = selectedOption != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Вопрос ${currentIndex + 1} / ${quiz.questions.size}",
                color = MagicGold,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onExit) {
                Text("Выйти", color = ParchmentMuted)
            }
        }

        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / quiz.questions.size },
            color = user.house.secondaryColor,
            trackColor = DeepCardElevated,
            modifier = Modifier.fillMaxWidth()
        )

        Surface(
            color = question.houseSpeaker.primaryColor.copy(alpha = 0.25f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "${question.houseSpeaker.mascot} ${question.type.label}",
                    color = MagicGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = question.scenario,
                    color = ParchmentMuted,
                    fontSize = 13.sp
                )
            }
        }

        Text(
            text = question.prompt,
            color = Parchment,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 24.sp
        )

        question.options.forEachIndexed { idx, optionText ->
            val borderColor = when {
                !answered -> DeepCardElevated
                idx == question.correctIndex -> HighlightGreen
                idx == selectedOption -> ErrorCrimson
                else -> DeepCardElevated
            }
            val bgColor = when {
                !answered -> DeepCard
                idx == question.correctIndex -> HighlightGreen.copy(alpha = 0.16f)
                idx == selectedOption -> ErrorCrimson.copy(alpha = 0.16f)
                else -> DeepCard
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !answered) {
                        selectedOption = idx
                        if (idx == question.correctIndex) {
                            correctCount++
                        }
                    },
                colors = CardDefaults.cardColors(containerColor = bgColor),
                border = BorderStroke(1.5.dp, borderColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = optionText,
                    color = Parchment,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        if (answered) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepCardElevated),
                border = BorderStroke(1.dp, MagicGold.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val isRight = selectedOption == question.correctIndex
                    Text(
                        text = if (isRight) "Верно! +${quiz.pointsPerQuestion} очков" else "Заклинание не сработало",
                        color = if (isRight) HighlightGreen else ErrorCrimson,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = question.explanation,
                        color = ParchmentMuted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }

            Button(
                onClick = {
                    if (currentIndex + 1 < quiz.questions.size) {
                        currentIndex++
                        selectedOption = null
                    } else {
                        isCompleted = true
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = user.house.primaryColor,
                    contentColor = Parchment
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (currentIndex + 1 < quiz.questions.size) "Следующий вопрос" else "Завершить тест",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
