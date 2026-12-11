package com.owlquill.spellbookgrammar.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owlquill.spellbookgrammar.data.GameRepository
import com.owlquill.spellbookgrammar.data.GameLevel
import com.owlquill.spellbookgrammar.model.QuizQuestion
import com.owlquill.spellbookgrammar.model.UserProfile
import com.owlquill.spellbookgrammar.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun GamesScreen(user: UserProfile, onVictory: (String, Int) -> Unit) {
    var active by remember { mutableStateOf<GameLevel?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<Boolean?>(null) }
    var awarded by remember { mutableIntStateOf(0) }
    fun exit() { active = null; result = null }
    BackHandler(active != null) { exit() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val level = active
        if (level == null) {
            Text("Карта приключений", style = MaterialTheme.typography.headlineSmall, color = MagicGold, fontWeight = FontWeight.Bold)
            Text("Пройди испытания школы магии и доберись до дракона.", color = ParchmentMuted)
            val count = GameRepository.levels.count { it.id in user.completedGames }
            LinearProgressIndicator(progress = { count / 5f }, modifier = Modifier.fillMaxWidth(), color = MagicGold)
            Text("Пройдено $count из 5 • ${user.xp} XP")
            GameRepository.levels.forEachIndexed { index, item ->
                val done = item.id in user.completedGames
                val unlocked = index == 0 || GameRepository.levels.take(index).all { it.id in user.completedGames }
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = DeepCard)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${item.icon}  ${index + 1}. ${item.title}", fontSize = 20.sp, color = MagicGold)
                        Text(item.description)
                        Text(if (done) "✓ Пройдено • повтор без XP" else if (unlocked) "Награда: ${item.reward} XP" else "🔒 Пройди предыдущий уровень", color = ParchmentMuted)
                        Button(onClick = { active = item; result = null; attempt++; awarded = 0 }, enabled = unlocked, modifier = Modifier.fillMaxWidth()) { Text(if (done) "Играть снова" else "Начать") }
                    }
                }
            }
        } else {
            TextButton(onClick = { exit() }) { Text("← Карта приключений") }
            Text("${level.icon} ${level.title}", fontSize = 24.sp, color = MagicGold, fontWeight = FontWeight.Bold)
            if (result != null) {
                Text(if (result == true) "🏆 Победа!" else "Попробуй ещё раз", fontSize = 30.sp, color = if (result == true) HighlightGreen else ErrorCrimson)
                Text(if (result == true) "Получено $awarded XP. ${if (level.id == "boss") "Все испытания пройдены!" else "Следующий уровень доступен!"}" else "Не сдавайся — знания делают мага сильнее.")
                Button(onClick = { result = null; attempt++; awarded = 0 }, modifier = Modifier.fillMaxWidth()) { Text("Играть заново") }
                OutlinedButton(onClick = { exit() }, modifier = Modifier.fillMaxWidth()) { Text("К карте") }
            } else {
                val finish: (Boolean) -> Unit = { won ->
                    if (result == null) {
                        awarded = if (won && level.id !in user.completedGames) level.reward else 0
                        result = won
                        if (won) onVictory(level.id, level.reward)
                    }
                }
                key(level.id, attempt) {
                    when (level.id) {
                        "duel" -> BattleGame(false, user.house.mascot, finish)
                        "potion" -> PotionGame(finish)
                        "memory" -> MemoryGame(finish)
                        "maze" -> MazeGame(finish)
                        "boss" -> BattleGame(true, user.house.mascot, finish)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionPanel(question: QuizQuestion, enabled: Boolean, onAnswer: (Boolean) -> Unit) {
    Text(question.scenario, color = ParchmentMuted)
    Text(question.prompt, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    question.options.forEachIndexed { i, option ->
        OutlinedButton(onClick = { onAnswer(i == question.correctIndex) }, enabled = enabled, modifier = Modifier.fillMaxWidth()) { Text(option) }
    }
}

@Composable
private fun BattleGame(boss: Boolean, mascot: String, onFinish: (Boolean) -> Unit) {
    val questions = remember { GameRepository.questions() }
    val maxEnemy = if (boss) 180 else 100
    var hp by remember { mutableIntStateOf(100) }
    var enemy by remember { mutableIntStateOf(maxEnemy) }
    var index by remember { mutableIntStateOf(0) }
    var pending by remember { mutableStateOf<Boolean?>(null) }
    var streak by remember { mutableIntStateOf(0) }
    var shield by remember { mutableStateOf(true) }
    var shieldActive by remember { mutableStateOf(false) }
    val question = questions[index % questions.size]
    val hit by animateFloatAsState(if (pending == null) 0f else 1f, tween(350), label = "attack")
    Text(if (boss) "Дракон сильнее обычного мага. Используй щит в сложный момент." else "Правильный ответ атакует врага. Три ответа подряд — усиленный удар.")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) { Text("Ты • $hp HP"); LinearProgressIndicator(progress = { hp / 100f }, modifier = Modifier.fillMaxWidth(), color = HighlightGreen) }
        Column(Modifier.weight(1f)) { Text("Враг • $enemy HP"); LinearProgressIndicator(progress = { enemy.toFloat() / maxEnemy }, modifier = Modifier.fillMaxWidth(), color = ErrorCrimson) }
    }
    Row(Modifier.fillMaxWidth().background(DeepCard, RoundedCornerShape(18.dp)).padding(vertical = 30.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        Text(mascot, fontSize = 52.sp, modifier = Modifier.graphicsLayer { translationX = if (pending == true) hit * 35.dp.toPx() else 0f })
        Text(if (pending == true) "✨" else if (pending == false) "💥" else "⚡", fontSize = 30.sp)
        Text(if (boss) "🐉" else "🧙", fontSize = 56.sp, modifier = Modifier.graphicsLayer { translationX = if (pending == false) -hit * 35.dp.toPx() else 0f })
    }
    Text("Серия: $streak • ${if (shieldActive) "Щит активен" else if (shield) "Щит готов" else "Щит использован"}")
    OutlinedButton(onClick = { shield = false; shieldActive = true }, enabled = shield && pending == null) { Text("🛡 Активировать щит") }
    QuestionPanel(question, pending == null) { correct ->
        pending = correct
        if (correct) { streak++; enemy = (enemy - if (streak % 3 == 0) 40 else 25).coerceAtLeast(0) }
        else { streak = 0; if (shieldActive) shieldActive = false else hp = (hp - if (boss) 25 else 20).coerceAtLeast(0) }
    }
    if (pending != null) {
        Text(if (pending == true) "✨ Заклинание сработало!" else "Ответ: ${question.options[question.correctIndex]}", color = if (pending == true) HighlightGreen else ErrorCrimson)
        Text(question.explanation, color = ParchmentMuted)
        Button(onClick = { if (enemy == 0 || hp == 0) onFinish(enemy == 0) else { index++; pending = null } }, modifier = Modifier.fillMaxWidth()) { Text(if (enemy == 0 || hp == 0) "Результат" else "Следующий ход") }
    }
}

@Composable
private fun PotionGame(onFinish: (Boolean) -> Unit) {
    val recipes = remember { GameRepository.recipes.shuffled().take(3) }
    var round by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("") }
    var success by remember { mutableStateOf(false) }
    val recipe = recipes[round]
    val ingredients = remember(round) { recipe.words.shuffled() }
    var chosen by remember(round) { mutableStateOf(emptyList<Int>()) }
    val scale by animateFloatAsState(if (success) 1.3f else 1f, tween(350), label = "potion")
    Text("Зелье ${round + 1}/3 • Ошибки $mistakes/3")
    Text(if (success) "🧪" else if (message.isNotEmpty()) "💨" else "⚗️", fontSize = 90.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().graphicsLayer { scaleX = scale; scaleY = scale })
    Text("Собери предложение: ${recipe.translation}")
    Card(Modifier.fillMaxWidth()) { Text(chosen.joinToString(" ") { ingredients[it] }.ifBlank { "Добавь ингредиенты в котёл" }, Modifier.padding(16.dp), fontSize = 19.sp) }
    ingredients.indices.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { i -> OutlinedButton(onClick = { chosen = chosen + i }, enabled = i !in chosen && !success && mistakes < 3, modifier = Modifier.weight(1f)) { Text(ingredients[i]) } }
        }
    }
    if (!success && mistakes < 3) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { chosen = chosen.dropLast(1); message = "" }, enabled = chosen.isNotEmpty(), modifier = Modifier.weight(1f)) { Text("Убрать") }
            Button(onClick = {
                if (chosen.map { ingredients[it] } == recipe.words) { success = true; message = "Зелье готово!" }
                else { mistakes++; message = "Котёл дымится! Проверь порядок слов."; chosen = emptyList() }
            }, enabled = chosen.size == ingredients.size, modifier = Modifier.weight(1f)) { Text("Сварить") }
        }
    }
    if (message.isNotEmpty()) Text(message, color = if (success) HighlightGreen else ErrorCrimson)
    if (success) Button(onClick = { if (round == recipes.lastIndex) onFinish(true) else { round++; success = false; message = "" } }, modifier = Modifier.fillMaxWidth()) { Text("Продолжить") }
    if (mistakes >= 3) Button(onClick = { onFinish(false) }) { Text("Результат") }
}

@Composable
private fun MemoryGame(onFinish: (Boolean) -> Unit) {
    val deck = remember { GameRepository.memoryDeck() }
    var first by remember { mutableStateOf<Int?>(null) }
    var second by remember { mutableStateOf<Int?>(null) }
    var matched by remember { mutableStateOf(emptySet<Int>()) }
    var moves by remember { mutableIntStateOf(0) }
    LaunchedEffect(first, second) {
        val a = first; val b = second
        if (a != null && b != null) {
            delay(900)
            if (deck[a].pair == deck[b].pair) matched = matched + a + b
            first = null; second = null
        }
    }
    Text("Найди пары: неправильный глагол и его форма Past Simple.")
    Text("Пары ${matched.size / 2}/6 • Ходы $moves")
    deck.indices.chunked(3).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { i ->
                val visible = i == first || i == second || i in matched
                Button(onClick = { if (first == null) first = i else { second = i; moves++ } }, enabled = i !in matched && i != first && second == null && (moves < 24 || first != null), modifier = Modifier.weight(1f).height(76.dp), colors = ButtonDefaults.buttonColors(containerColor = if (visible) DeepCardElevated else MaterialTheme.colorScheme.primaryContainer, contentColor = Parchment, disabledContainerColor = if (i in matched) EmeraldGreen else DeepCardElevated, disabledContentColor = Parchment), contentPadding = PaddingValues(4.dp)) { Text(if (visible) deck[i].text else "✦", fontSize = 17.sp) }
            }
        }
    }
    if (matched.size == deck.size) Button(onClick = { onFinish(true) }, modifier = Modifier.fillMaxWidth()) { Text("Забрать награду") }
    else if (moves >= 24 && second == null) Button(onClick = { onFinish(false) }) { Text("Завершить попытку") }
}

@Composable
private fun MazeGame(onFinish: (Boolean) -> Unit) {
    val maze = GameRepository.maze
    val questions = remember { GameRepository.questions() }
    var player by remember { mutableStateOf(0 to 0) }
    var gate by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var opened by remember { mutableStateOf(emptySet<Pair<Int, Int>>()) }
    var attempts by remember { mutableIntStateOf(0) }
    var hp by remember { mutableIntStateOf(3) }
    var feedback by remember { mutableStateOf("") }
    val atExit = maze[player.first][player.second] == 'E'
    fun move(dr: Int, dc: Int) {
        if (gate != null || hp == 0 || atExit) return
        val next = player.first + dr to player.second + dc
        val (r, c) = next
        if (r !in maze.indices || c !in maze[r].indices || maze[r][c] == '#') { feedback = "Стена! Найди другой путь."; return }
        if (maze[r][c] == 'G' && next !in opened) { gate = next; feedback = "Магическая дверь закрыта." }
        else { player = next; feedback = "" }
    }
    Text("Доберись до сундука. Чтобы открыть двери, отвечай на вопросы.")
    Text("Жизни: ${"♥ ".repeat(hp)} • Двери: ${opened.size}/3")
    Column(Modifier.fillMaxWidth().padding(4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        maze.forEachIndexed { r, line ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                line.forEachIndexed { c, tile ->
                    val pos = r to c
                    val color = when { pos == player -> SapphireBlue; tile == '#' -> Color(0xFF3C4252); tile == 'G' && pos !in opened -> Color(0xFF735525); else -> DeepCardElevated }
                    Box(Modifier.weight(1f).aspectRatio(1f).background(color, RoundedCornerShape(5.dp)).border(1.dp, DeepCard, RoundedCornerShape(5.dp)), contentAlignment = Alignment.Center) { Text(when { pos == player -> "🧙"; tile == 'E' -> "🎁"; tile == 'G' && pos !in opened -> "🔒"; else -> "" }, fontSize = 20.sp) }
                }
            }
        }
    }
    if (atExit || hp == 0) Button(onClick = { onFinish(atExit) }, modifier = Modifier.fillMaxWidth()) { Text(if (atExit) "Открыть сундук" else "Результат") }
    else if (gate != null) {
        val question = questions[attempts % questions.size]
        QuestionPanel(question, true) { correct ->
            if (correct) { val target = gate!!; opened = opened + target; player = target; gate = null; feedback = "Дверь открыта!" }
            else { hp--; feedback = "Ответ: ${question.options[question.correctIndex]}"; if (hp == 0) gate = null }
            attempts++
        }
    } else {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Button(onClick = { move(-1, 0) }) { Text("↑") }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { Button(onClick = { move(0, -1) }) { Text("←") }; Button(onClick = { move(1, 0) }) { Text("↓") }; Button(onClick = { move(0, 1) }) { Text("→") } }
        }
    }
    if (feedback.isNotEmpty()) Text(feedback, color = ParchmentMuted)
}
