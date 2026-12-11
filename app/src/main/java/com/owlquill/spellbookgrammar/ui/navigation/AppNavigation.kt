package com.owlquill.spellbookgrammar.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.owlquill.spellbookgrammar.data.UserStorage
import com.owlquill.spellbookgrammar.model.GrammarLecture
import com.owlquill.spellbookgrammar.ui.screens.*
import com.owlquill.spellbookgrammar.ui.theme.DeepCard
import com.owlquill.spellbookgrammar.ui.theme.MagicGold
import com.owlquill.spellbookgrammar.ui.theme.ParchmentMuted
import com.owlquill.spellbookgrammar.ui.theme.SpellbookGrammarTheme

private enum class BottomTab(val title: String) {
    STORY("Книга"),
    LECTURES("Лекции"),
    QUIZZES("Тесты"),
    GAMES("Игры"),
    PROFILE("Профиль")
}

@Composable
fun SpellbookApp() {
    val context = LocalContext.current
    val storage = remember { UserStorage(context) }

    var showSplash by remember { mutableStateOf(true) }
    var user by remember { mutableStateOf(storage.loadUser()) }
    var housePoints by remember { mutableStateOf(storage.loadHousePoints()) }

    var currentTab by remember { mutableStateOf(BottomTab.STORY) }
    var openedLecture by remember { mutableStateOf<GrammarLecture?>(null) }
    var pendingQuizLectureId by remember { mutableStateOf<String?>(null) }
    var showAbout by remember { mutableStateOf(false) }

    val accentColor = user?.house?.secondaryColor ?: MagicGold

    SpellbookGrammarTheme(accentColor = accentColor) {
        Surface(color = MaterialTheme.colorScheme.background) {
            when {
                showSplash -> {
                    SplashScreen(onFinished = { showSplash = false })
                }

                user == null -> {
                    AuthScreen(
                        onAuthenticated = { newUser ->
                            storage.saveUser(newUser)
                            user = newUser
                        }
                    )
                }

                showAbout -> {
                    AboutScreen(onBack = { showAbout = false })
                }

                openedLecture != null -> {
                    val lecture = openedLecture!!
                    LectureDetailScreen(
                        lecture = lecture,
                        isCompleted = lecture.id in user!!.completedLectureIds,
                        onBack = { openedLecture = null },
                        onMarkCompleted = {
                            if (lecture.id !in user!!.completedLectureIds) {
                                val updated = user!!.copy(
                                    xp = user!!.xp + 10,
                                    completedLectureIds = user!!.completedLectureIds + lecture.id
                                )
                                storage.saveUser(updated)
                                user = updated
                                housePoints = storage.addHousePoints(updated.house, 10)
                            }
                        },
                        onGoToQuiz = {
                            pendingQuizLectureId = lecture.id
                            openedLecture = null
                            currentTab = BottomTab.QUIZZES
                        }
                    )
                }

                else -> {
                    Scaffold(
                        bottomBar = {
                            NavigationBar(containerColor = DeepCard) {
                                BottomTab.entries.forEach { tab ->
                                    val icon = when (tab) {
                                        BottomTab.STORY -> Icons.Default.Book
                                        BottomTab.LECTURES -> Icons.Default.Book
                                        BottomTab.QUIZZES -> Icons.Default.Star
                                        BottomTab.GAMES -> Icons.Default.SportsEsports
                                        BottomTab.PROFILE -> Icons.Default.Person
                                    }
                                    NavigationBarItem(
                                        selected = currentTab == tab,
                                        onClick = { currentTab = tab },
                                        icon = { Icon(icon, contentDescription = tab.title) },
                                        label = { Text(tab.title) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = accentColor,
                                            selectedTextColor = accentColor,
                                            unselectedIconColor = ParchmentMuted,
                                            unselectedTextColor = ParchmentMuted
                                        )
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Surface(modifier = Modifier.padding(innerPadding)) {
                            when (currentTab) {
                                BottomTab.STORY -> StoryBookScreen(
                                    user = user!!,
                                    onSoundChange = { enabled ->
                                        val updated = user!!.copy(storySound = enabled)
                                        storage.saveUser(updated)
                                        user = updated
                                    },
                                    onChapterPassed = { id ->
                                        val current = user!!
                                        if (id !in current.completedChapters) {
                                            val updated = current.copy(xp = current.xp + 20, completedChapters = current.completedChapters + id)
                                            storage.saveUser(updated)
                                            user = updated
                                            housePoints = storage.addHousePoints(updated.house, 20)
                                        }
                                    }
                                )

                                BottomTab.LECTURES -> LecturesScreen(
                                    user = user!!,
                                    onLectureClick = { openedLecture = it }
                                )

                                BottomTab.QUIZZES -> QuizzesScreen(
                                    user = user!!,
                                    initialQuizId = pendingQuizLectureId,
                                    onClearInitialQuiz = { pendingQuizLectureId = null },
                                    onQuizFinished = { quizId, earnedPoints ->
                                        val prevBest = user!!.quizScores[quizId] ?: 0
                                        val reward = (earnedPoints - prevBest).coerceAtLeast(0)
                                        val newScores = user!!.quizScores.toMutableMap().apply {
                                            put(quizId, maxOf(prevBest, earnedPoints))
                                        }
                                        val updated = user!!.copy(
                                            xp = user!!.xp + reward,
                                            quizScores = newScores
                                        )
                                        storage.saveUser(updated)
                                        user = updated
                                        if (reward > 0) {
                                            housePoints = storage.addHousePoints(updated.house, reward)
                                        }
                                    }
                                )

                                BottomTab.GAMES -> GamesScreen(
                                    user = user!!,
                                    onVictory = { id, reward ->
                                        val current = user!!
                                        if (id !in current.completedGames) {
                                            val updated = current.copy(
                                                xp = current.xp + reward,
                                                completedGames = current.completedGames + id
                                            )
                                            storage.saveUser(updated)
                                            user = updated
                                            housePoints = storage.addHousePoints(updated.house, reward)
                                        }
                                    }
                                )

                                BottomTab.PROFILE -> ProfileScreen(
                                    user = user!!,
                                    housePoints = housePoints,
                                    onChangeHouse = { newHouse ->
                                        val updated = user!!.copy(house = newHouse)
                                        storage.saveUser(updated)
                                        user = updated
                                    },
                                    onOpenAbout = { showAbout = true },
                                    onLogout = {
                                        storage.clearUser()
                                        user = null
                                        currentTab = BottomTab.STORY
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
