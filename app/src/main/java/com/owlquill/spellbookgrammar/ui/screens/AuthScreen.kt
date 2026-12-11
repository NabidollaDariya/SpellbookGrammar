package com.owlquill.spellbookgrammar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owlquill.spellbookgrammar.model.House
import com.owlquill.spellbookgrammar.model.UserProfile
import com.owlquill.spellbookgrammar.ui.theme.*

@Composable
fun AuthScreen(
    onAuthenticated: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var selectedHouse by remember { mutableStateOf(House.CRIMSON_LIONS) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MagicGold,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Зачисление в школу магии",
                color = Parchment,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Создайте профиль ученика и выберите факультет, за который будете зарабатывать очки в тестах.",
            color = ParchmentMuted,
            fontSize = 14.sp
        )

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                errorMessage = null
            },
            label = { Text("Имя волшебника / студентки") },
            placeholder = { Text("Например, Дария или Нургуль") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = null
            },
            label = { Text("Почта совиной доставки (Email)") },
            placeholder = { Text("wizard@owlpost.edu") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Выберите свой факультет:",
            color = MagicGold,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        House.entries.forEach { house ->
            val isSelected = house == selectedHouse
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedHouse = house },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) house.primaryColor.copy(alpha = 0.25f) else DeepCard
                ),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) house.secondaryColor else DeepCardElevated
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = house.mascot, fontSize = 30.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${house.title} — ${house.russianSubtitle}",
                            color = Parchment,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = house.traits,
                            color = house.secondaryColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = house.description,
                            color = ParchmentMuted,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = ErrorCrimson,
                fontSize = 13.sp
            )
        }

        Button(
            onClick = {
                when {
                    name.isBlank() -> errorMessage = "Введите имя ученика."
                    !email.contains("@") -> errorMessage = "Введите корректный email."
                    else -> {
                        onAuthenticated(
                            UserProfile(
                                name = name.trim(),
                                email = email.trim(),
                                house = selectedHouse,
                                xp = 0
                            )
                        )
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = selectedHouse.primaryColor,
                contentColor = Parchment
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "Начать обучение в ${selectedHouse.title}",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
