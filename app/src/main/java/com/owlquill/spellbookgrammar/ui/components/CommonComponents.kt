package com.owlquill.spellbookgrammar.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owlquill.spellbookgrammar.model.HighlightedExample
import com.owlquill.spellbookgrammar.model.House
import com.owlquill.spellbookgrammar.ui.theme.DeepCardElevated
import com.owlquill.spellbookgrammar.ui.theme.MagicGold
import com.owlquill.spellbookgrammar.ui.theme.Parchment
import com.owlquill.spellbookgrammar.ui.theme.ParchmentMuted

@Composable
fun HouseBadge(
    house: House,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = house.primaryColor.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, house.secondaryColor.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = house.mascot, fontSize = 15.sp)
            Text(
                text = "${house.title} (${house.russianSubtitle})",
                color = Parchment,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun HighlightedExampleCard(
    example: HighlightedExample,
    accentColor: Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DeepCardElevated),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            val annotated = buildAnnotatedString {
                example.segments.forEach { segment ->
                    if (segment.isHighlighted) {
                        withStyle(
                            SpanStyle(
                                color = MagicGold,
                                fontWeight = FontWeight.Bold,
                                background = MagicGold.copy(alpha = 0.16f)
                            )
                        ) {
                            append(segment.text)
                        }
                    } else {
                        withStyle(SpanStyle(color = Parchment)) {
                            append(segment.text)
                        }
                    }
                }
            }
            Text(
                text = annotated,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = example.translation,
                color = ParchmentMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun HouseCrestAvatar(
    house: House,
    sizeDp: Int = 68
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(house.primaryColor.copy(alpha = 0.28f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.size((sizeDp - 8).dp),
            shape = CircleShape,
            color = house.primaryColor.copy(alpha = 0.45f),
            border = BorderStroke(2.dp, house.secondaryColor)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = house.mascot, fontSize = (sizeDp / 2).sp)
            }
        }
    }
}
