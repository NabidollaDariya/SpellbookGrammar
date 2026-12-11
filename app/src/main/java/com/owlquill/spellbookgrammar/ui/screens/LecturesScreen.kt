package com.owlquill.spellbookgrammar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owlquill.spellbookgrammar.data.GrammarContentRepository
import com.owlquill.spellbookgrammar.model.GrammarLecture
import com.owlquill.spellbookgrammar.model.House
import com.owlquill.spellbookgrammar.model.UserProfile
import com.owlquill.spellbookgrammar.ui.components.HouseBadge
import com.owlquill.spellbookgrammar.ui.theme.*

@Composable
fun LecturesScreen(
    user: UserProfile,
    onLectureClick: (GrammarLecture) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedHouseFilter by remember { mutableStateOf<House?>(null) }

    val filteredLectures = remember(searchQuery, selectedHouseFilter) {
        GrammarContentRepository.lectures.filter { lecture ->
            val matchesHouse = selectedHouseFilter == null || lecture.houseAffinity == selectedHouseFilter
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                lecture.title.lowercase().contains(q) ||
                lecture.spellName.lowercase().contains(q) ||
                lecture.shortSummary.lowercase().contains(q)
            matchesHouse && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Книга грамматических заклинаний",
                color = Parchment,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Выберите тему, изучите формулу заклинания и закрепите практикой",
                color = ParchmentMuted,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Найти тему (например, Past Simple, Modals)...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedHouseFilter == null,
                    onClick = { selectedHouseFilter = null },
                    label = { Text("Все курсы") }
                )
                House.entries.forEach { house ->
                    FilterChip(
                        selected = selectedHouseFilter == house,
                        onClick = {
                            selectedHouseFilter = if (selectedHouseFilter == house) null else house
                        },
                        label = { Text("${house.mascot} ${house.russianSubtitle}") }
                    )
                }
            }
        }

        items(filteredLectures, key = { it.id }) { lecture ->
            val isRead = lecture.id in user.completedLectureIds
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLectureClick(lecture) },
                colors = CardDefaults.cardColors(containerColor = DeepCard),
                border = BorderStroke(
                    1.dp,
                    if (isRead) HighlightGreen.copy(alpha = 0.5f)
                    else lecture.houseAffinity.primaryColor.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Модуль ${lecture.moduleNumber} • ${lecture.levelTag}",
                            color = MagicGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (isRead) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Изучено",
                                    tint = HighlightGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Изучено",
                                    color = HighlightGreen,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = lecture.title,
                        color = Parchment,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = lecture.spellName,
                        color = lecture.houseAffinity.secondaryColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = lecture.shortSummary,
                        color = ParchmentMuted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HouseBadge(house = lecture.houseAffinity)
                }
            }
        }
    }
}
