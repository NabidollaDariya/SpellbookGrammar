package com.owlquill.spellbookgrammar.ui.screens

import android.media.MediaPlayer
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owlquill.spellbookgrammar.R
import com.owlquill.spellbookgrammar.data.StoryRepository
import com.owlquill.spellbookgrammar.model.UserProfile

private val Ink = Color(0xFF432D22)
private val Paper = Color(0xFFF5E6C5)
private val Leather = Color(0xFF39251E)
private val Brass = Color(0xFF9D6A2E)

@Composable
fun StoryBookScreen(user: UserProfile, onSoundChange: (Boolean) -> Unit, onChapterPassed: (String) -> Unit) {
    val context = LocalContext.current
    val chapters = StoryRepository.chapters
    var chapterIndex by remember { mutableIntStateOf(-1) }
    var page by remember { mutableIntStateOf(0) }
    var questionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    val turn = remember { Animatable(1f) }
    fun stopSound() { player?.release(); player = null }
    fun play(resource: Int) {
        stopSound()
        if (user.storySound) {
            player = runCatching { MediaPlayer.create(context, resource)?.apply { start() } }.getOrNull()
        }
    }
    DisposableEffect(Unit) { onDispose { player?.release() } }
    fun open(index: Int) {
        chapterIndex = index; page = 0; questionIndex = 0; score = 0; selected = null
        play(R.raw.book_turn)
    }
    BackHandler(chapterIndex >= 0) { chapterIndex = -1; play(R.raw.book_turn) }
    LaunchedEffect(chapterIndex, page, questionIndex) {
        turn.snapTo(0f); turn.animateTo(1f, tween(320))
    }
    Column(Modifier.fillMaxSize().background(Leather).padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { chapterIndex = -1; play(R.raw.book_turn) }) { Text("✦ Оглавление", color = Paper) }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { if (user.storySound) stopSound(); onSoundChange(!user.storySound) }) {
                Text(if (user.storySound) "Звук: вкл" else "Звук: выкл", color = Paper)
            }
        }
        key(chapterIndex, page, questionIndex) {
            Column(Modifier.weight(1f).fillMaxWidth().graphicsLayer {
                alpha = turn.value; translationX = (1f - turn.value) * 32.dp.toPx(); rotationY = (1f - turn.value) * -12f
            }.background(Paper, RoundedCornerShape(12.dp)).verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (chapterIndex < 0) {
                    BookTitle("SPELLBOOK\nThe Lost Seal")
                    Text("История о потерянной печати академии", color = Ink, fontFamily = FontFamily.Serif)
                    Text("Пролог. Из академии исчезла древняя печать. Восстанови её силу, изучая язык магии. Каждая глава открывает следующую часть истории.", color = Ink)
                    val count = chapters.count { it.id in user.completedChapters }
                    LinearProgressIndicator(progress = { count.toFloat() / chapters.size }, modifier = Modifier.fillMaxWidth(), color = Brass, trackColor = Paper.copy(red = .8f))
                    Text("Пройдено $count из ${chapters.size} глав", color = Ink)
                    chapters.forEachIndexed { index, chapter ->
                        if (index % 5 == 0) BookTitle(listOf("Книга I · Прибытие", "Книга II · Тайна академии", "Книга III · Возвращение света")[index / 5])
                        val unlocked = StoryRepository.isUnlocked(index, user.completedChapters)
                        OutlinedButton(onClick = { open(index) }, enabled = unlocked, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, Brass)) {
                            Column(Modifier.fillMaxWidth()) {
                                Text("${if (chapter.id in user.completedChapters) "✓" else if (unlocked) "✦" else "🔒"} ${index + 1}. ${chapter.title}", color = if (unlocked) Ink else Ink.copy(alpha = .5f))
                                Text(chapter.topic, color = Ink.copy(alpha = .7f), fontSize = 12.sp)
                            }
                        }
                    }
                } else {
                    val chapter = chapters[chapterIndex]
                    Text("ГЛАВА ${chapterIndex + 1}  ·  ${chapter.topic}", color = Brass, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    HorizontalDivider(color = Brass)
                    BookTitle(chapter.title)
                    when (page) {
                        0 -> {
                            Text("✦  Сюжет  ✦", color = Brass, fontFamily = FontFamily.Serif)
                            Text(chapter.story, color = Ink, fontFamily = FontFamily.Serif, fontSize = 20.sp, lineHeight = 29.sp)
                            BookButton("Перелистнуть →") { page = 1; play(R.raw.book_turn) }
                        }
                        1 -> {
                            Text("Правило заклинания", color = Brass, fontWeight = FontWeight.Bold)
                            Text(chapter.rule, color = Ink, fontSize = 18.sp)
                            Text(chapter.example, color = Ink, fontFamily = FontFamily.Serif, fontSize = 18.sp)
                            Text("Чтобы открыть следующую главу, ответь правильно минимум на 4 из 5 вопросов.", color = Ink)
                            BookButton("Начать испытание →") { page = 2; play(R.raw.book_turn) }
                            TextButton(onClick = { page = 0; play(R.raw.book_turn) }) { Text("← Назад", color = Ink) }
                        }
                        2 -> {
                            val question = chapter.questions[questionIndex]
                            val options = remember(chapter.id, questionIndex) { (question.distractors + question.answer).shuffled() }
                            Text("Испытание ${questionIndex + 1} из ${chapter.questions.size} · Верно: $score", color = Brass)
                            LinearProgressIndicator(progress = { questionIndex.toFloat() / chapter.questions.size }, modifier = Modifier.fillMaxWidth(), color = Brass)
                            Text(question.prompt, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            options.forEach { option ->
                                val color = when { selected != null && option == question.answer -> Color(0xFF28613D); selected == option -> Color(0xFF9B332C); else -> Ink }
                                OutlinedButton(onClick = {
                                    if (selected == null) {
                                        selected = option
                                        if (option == question.answer) { score++; play(R.raw.book_success) } else play(R.raw.book_error)
                                    }
                                }, enabled = selected == null, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, color)) { Text(option, color = color) }
                            }
                            if (selected != null) {
                                Text(if (selected == question.answer) "✦ Заклинание сработало!" else "Попробуй запомнить правило.", color = Ink, fontWeight = FontWeight.Bold)
                                Text(question.explanation, color = Ink)
                                BookButton(if (questionIndex == chapter.questions.lastIndex) "Результат" else "Дальше →") {
                                    if (questionIndex == chapter.questions.lastIndex) {
                                        page = 3
                                        if (score >= 4) { onChapterPassed(chapter.id); play(R.raw.book_success) } else play(R.raw.book_error)
                                    } else { selected = null; questionIndex++; play(R.raw.book_turn) }
                                }
                            }
                        }
                        3 -> {
                            val passed = score >= 4
                            BookTitle(if (passed) "Печать открыта!" else "Нужно повторить")
                            Text("Результат: $score / ${chapter.questions.size}", color = Ink, fontSize = 22.sp)
                            Text(if (passed && chapterIndex == chapters.lastIndex) "Эпилог. Печать восстановлена. Свет возвращается в академию!" else if (passed) "Ты восстановил часть печати. Следующая глава открыта. За первое прохождение начисляется 20 XP." else "Перечитай правило и попробуй ещё раз.", color = Ink)
                            if (passed && chapterIndex < chapters.lastIndex) BookButton("Следующая глава →") { open(chapterIndex + 1) }
                            BookButton(if (passed) "Повторить главу" else "Повторить испытание") { open(chapterIndex) }
                            TextButton(onClick = { chapterIndex = -1; play(R.raw.book_turn) }) { Text("В оглавление", color = Ink) }
                        }
                    }
                    HorizontalDivider(color = Brass)
                    Text("❦   ${chapterIndex + 1} / ${chapters.size}   ❦", color = Brass, modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }
    }
}

@Composable private fun BookTitle(value: String) {
    Text(value, color = Ink, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp)
}
@Composable private fun BookButton(value: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Leather, contentColor = Paper)) { Text(value) }
}
