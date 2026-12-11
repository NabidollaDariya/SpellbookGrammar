package com.owlquill.spellbookgrammar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owlquill.spellbookgrammar.data.GrammarContentRepository
import com.owlquill.spellbookgrammar.model.House
import com.owlquill.spellbookgrammar.model.UserProfile
import com.owlquill.spellbookgrammar.model.WizardRank
import com.owlquill.spellbookgrammar.ui.components.HouseBadge
import com.owlquill.spellbookgrammar.ui.components.HouseCrestAvatar
import com.owlquill.spellbookgrammar.ui.theme.*

@Composable
fun ProfileScreen(
    user: UserProfile,
    housePoints: Map<House, Int>,
    onChangeHouse: (House) -> Unit,
    onOpenAbout: () -> Unit,
    onLogout: () -> Unit
) {
    var showHouseDialog by remember { mutableStateOf(false) }

    val currentRank = WizardRank.fromXp(user.xp)
    val nextRank = WizardRank.nextRank(user.xp)
    val totalLectures = GrammarContentRepository.lectures.size
    val totalQuizzes = GrammarContentRepository.quizzes.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepCard),
            border = BorderStroke(1.5.dp, user.house.secondaryColor.copy(alpha = 0.7f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HouseCrestAvatar(house = user.house)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = user.name,
                    color = Parchment,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = user.email,
                    color = ParchmentMuted,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                HouseBadge(house = user.house)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Звание: ${currentRank.title}",
                    color = user.house.secondaryColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (nextRank != null) {
                    val progress = ((user.xp - currentRank.minXp).toFloat() /
                        (nextRank.minXp - currentRank.minXp).coerceAtLeast(1)).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        color = user.house.secondaryColor,
                        trackColor = DeepCardElevated,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${user.xp} XP • до «${nextRank.title}»: ${nextRank.minXp - user.xp} XP",
                        color = ParchmentMuted,
                        fontSize = 12.sp
                    )
                } else {
                    Text(
                        text = "${user.xp} XP • Высший магический ранг достигнут!",
                        color = MagicGold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Text("Главы книги: ${user.completedChapters.size} / ${com.owlquill.spellbookgrammar.data.StoryRepository.chapters.size}", color = MagicGold)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                title = "Лекции",
                value = "${user.completedLectureIds.size} / $totalLectures",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Тесты",
                value = "${user.quizScores.size} / $totalQuizzes",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Всего XP",
                value = "${user.xp}",
                modifier = Modifier.weight(1f)
            )
        }

        StatCard(title = "Игровые испытания", value = "${user.completedGames.size} / 5", modifier = Modifier.fillMaxWidth())

        Card(
            colors = CardDefaults.cardColors(containerColor = DeepCard),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Кубок факультетов",
                    color = MagicGold,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                val sortedHouses = housePoints.entries.sortedByDescending { it.value }
                val leaderScore = (sortedHouses.firstOrNull()?.value ?: 1).coerceAtLeast(1)

                sortedHouses.forEachIndexed { index, (house, points) ->
                    val isMine = house == user.house
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${index + 1}. ${house.mascot} ${house.title}" + if (isMine) " (Вы)" else "",
                                color = if (isMine) MagicGold else Parchment,
                                fontWeight = if (isMine) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "$points очков",
                                color = ParchmentMuted,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { points.toFloat() / leaderScore },
                            color = house.primaryColor,
                            trackColor = DeepCardElevated,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { showHouseDialog = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Сменить факультет")
        }

        OutlinedButton(
            onClick = onOpenAbout,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("О приложении и авторах")
        }

        TextButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.ExitToApp, contentDescription = null, tint = ErrorCrimson)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Выйти из аккаунта", color = ErrorCrimson)
        }
    }

    if (showHouseDialog) {
        AlertDialog(
            onDismissRequest = { showHouseDialog = false },
            containerColor = DeepCard,
            title = { Text("Перераспределение факультета", color = Parchment) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    House.entries.forEach { house ->
                        OutlinedButton(
                            onClick = {
                                onChangeHouse(house)
                                showHouseDialog = false
                            },
                            border = BorderStroke(1.dp, house.secondaryColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${house.mascot} ${house.title} (${house.russianSubtitle})", color = Parchment)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHouseDialog = false }) {
                    Text("Закрыть")
                }
            }
        )
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DeepCardElevated),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, color = MagicGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = title, color = ParchmentMuted, fontSize = 12.sp)
        }
    }
}
