package com.kurukshetra.game.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kurukshetra.game.Arsenal
import com.kurukshetra.game.BillingManager
import com.kurukshetra.game.GameData
import com.kurukshetra.game.GameEngine
import com.kurukshetra.game.Phase
import com.kurukshetra.game.Weapon

val WarCrimson = Color(0xFF870000)
val WarSaffron = Color(0xFFFF8F00)
val WarGold = Color(0xFFFFD54F)
val WarCream = Color(0xFFFFF8E1)
val WarInk = Color(0xFF1A0500)

fun warBrush() = Brush.verticalGradient(listOf(Color(0xFF2B0A00), WarCrimson, Color(0xFFE65100)))

// ---------------------------------------------------------------- Welcome

@Composable
fun WelcomeScreen(onPlayFree: () -> Unit, onSubscribe: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(warBrush())
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Text("🏹", fontSize = 60.sp)
        Text("KURUKSHETRA", color = WarGold, fontSize = 30.sp, fontWeight = FontWeight.Black)
        Text("The 18-Day War — You are Arjuna", color = WarCream, fontSize = 15.sp)
        Spacer(Modifier.height(18.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0x33000000)), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                listOf(
                    "⚔️ Fight all 18 days of the Mahabharata war",
                    "🎯 Begin with Arjuna's FULL celestial arsenal",
                    "✅ Right weapon: +1000 points, weapon re-armed",
                    "❌ Wrong weapon: the weapon is LOST from your arsenal",
                    "🛡️ Arjuna never dies from a first strike — unless you have lost every weapon",
                    "📜 Win by knowledge: every foe has exactly one right answer",
                ).forEach {
                    Text(it, color = WarCream, fontSize = 13.sp, modifier = Modifier.padding(vertical = 3.dp))
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onPlayFree,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = WarGold),
        ) { Text("Begin — Day 1 (Free)", color = WarInk, fontSize = 16.sp) }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onSubscribe,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF)),
        ) { Text("Unlock all 18 Days — ₹29 / week", color = WarCream, fontSize = 15.sp) }
        Spacer(Modifier.height(24.dp))
    }
}

// --------------------------------------------------------------- Paywall

@Composable
fun PaywallScreen(
    billing: BillingManager?,
    entitled: Boolean,
    onEntitled: () -> Unit,
    onBack: () -> Unit,
) {
    val activity = LocalContext.current as? ComponentActivity
    var msg by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(entitled) { if (entitled) onEntitled() }

    Column(
        Modifier
            .fillMaxSize()
            .background(warBrush())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🌟", fontSize = 48.sp)
        Text("Unlock the Full War", color = WarGold, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(8.dp))
        Text(
            "Days 2–18 of Arjuna's war. One weekly subscription — ₹29 per week, auto-renewing. Cancel anytime from Play.",
            color = WarCream, fontSize = 14.sp, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                if (billing == null || !billing.available) {
                    msg = "Google Play Billing is not available on this device/account. Subscriptions unlock in the Play Store build."
                } else {
                    val a = activity
                    if (a != null && !billing.launchWeeklyCheckout(a)) {
                        msg = "Could not start checkout — try again."
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = WarGold),
        ) { Text("Subscribe — ₹29 / week", color = WarInk, fontSize = 16.sp) }
        Spacer(Modifier.height(10.dp))
        TextButton(onClick = onBack) { Text("Back", color = WarCream) }
        msg?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Color(0xFFFFAB91), fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}

// ---------------------------------------------------------------- Day map

@Composable
fun DayMapScreen(
    maxUnlocked: Int, // 0-based index of highest unlocked day
    totalScore: Int,
    entitled: Boolean,
    onDay: (Int) -> Unit,
    onSubscribe: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(warBrush())
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Kurukshetra — 18 Days", color = WarGold, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Text("Score: $totalScore", color = WarCream, fontSize = 14.sp)
        if (!entitled) {
            Spacer(Modifier.height(6.dp))
            TextButton(onClick = onSubscribe) {
                Text("🔒 Days 2–18 — subscribe ₹29/week", color = WarSaffron, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        GameData.days.forEachIndexed { index, day ->
            val locked = index > maxUnlocked || (index > 0 && !entitled)
            val playable = index <= maxUnlocked
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        locked -> Color(0x22000000)
                        playable -> Color(0x55FFD54F)
                        else -> Color(0x33000000)
                    }
                ),
                shape = RoundedCornerShape(12.dp),
            ) {
                TextButton(
                    onClick = { if (!locked) onDay(index) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        if (locked) "🔒 Day ${day.day} — ${day.title}" else "⚔️ Day ${day.day} — ${day.title}",
                        color = if (locked) Color(0xFFB0A8A0) else WarInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

// ---------------------------------------------------------------- Battle

@Composable
fun BattleScreen(engine: GameEngine, onDayComplete: () -> Unit, onVictory: () -> Unit, onExit: () -> Unit) {
    val day = engine.currentDay
    val scene = engine.scene

    Column(
        Modifier
            .fillMaxSize()
            .background(warBrush())
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onExit) { Text("Map", color = WarCream, fontSize = 13.sp) }
            Text("Day ${day.day} • Scene ${engine.sceneIndex + 1}/${engine.sceneCount}", color = WarGold, fontSize = 13.sp)
            Text("⭐ ${engine.totalScore}", color = WarGold, fontSize = 13.sp)
        }
        Spacer(Modifier.height(6.dp))

        Card(shape = RoundedCornerShape(14.dp)) {
            Column {
                SceneArt(
                    day = day.day,
                    sceneIndex = engine.sceneIndex,
                    arjunaLabel = "Arjuna",
                    opponentLabel = scene.opponent,
                    opponentSymbol = scene.opponentSymbol,
                )
                Column(Modifier.padding(14.dp)) {
                    Text("You are ARJUNA 🏹", color = WarCrimson, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Text("Opponent: ${scene.opponent}", color = Color(0xFF6D4C41), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(scene.narration, fontSize = 14.sp, color = WarInk)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("Choose Arjuna's weapon:", color = WarGold, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        // Options: the scene's four choices, but only owned weapons are usable.
        // A correct answer lost earlier shows locked — you cannot score that
        // scene until you re-earn the weapon elsewhere.
        scene.options.forEach { wid ->
            val weapon = Arsenal.of(wid)
            val have = engine.owned(wid)
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (have) WarGold else Color(0x22800000)
                ),
                shape = RoundedCornerShape(12.dp),
            ) {
                TextButton(
                    onClick = { if (have) engine.choose(weapon) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                        Text(
                            (if (have) weapon.symbol else "🔒") + "  " + weapon.name,
                            color = if (have) WarInk else Color(0xFFB79A8A),
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Arsenal: ${engine.arsenal.size}/10 weapons remain", color = WarCream, fontSize = 12.sp)
        Spacer(Modifier.height(20.dp))
    }

    // ---- Correct answer ----
    if (engine.phase == Phase.CORRECT) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {
                TextButton(onClick = {
                    engine.acknowledgeCorrect()
                    if (engine.phase == Phase.DAY_COMPLETE) onDayComplete()
                    if (engine.phase == Phase.VICTORY) onVictory()
                }) { Text("Onward!") }
            },
            title = { Text("✅ +1000 points!", fontWeight = FontWeight.Black) },
            text = { Text(engine.correctFlash ?: "") },
        )
    }

    // ---- Wrong choice: restart level or continue without the weapon ----
    if (engine.phase == Phase.WRONG_CHOICE) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("❌ Wrong weapon!", fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "You used ${engine.lastWrong?.name}. That was not the right answer against ${scene.opponent} — 0 points, and the weapon is LOST from your arsenal.\n\n" +
                        "Weapons remaining: ${engine.arsenal.size}/10.\n\nRestart Day ${day.day}, or continue the war without it?"
                )
            },
            dismissButton = {
                TextButton(onClick = { engine.restartDay() }) { Text("Restart Day ${day.day}") }
            },
            confirmButton = {
                TextButton(onClick = { engine.continueWithoutWeapon() }) { Text("Continue without it") }
            },
        )
    }

    // ---- Disarmed: the first strike kills Arjuna ----
    if (engine.phase == Phase.DEAD) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {
                TextButton(onClick = { engine.restartDay() }) { Text("Restart Day ${day.day}") }
            },
            title = { Text("☠️ Arjuna Falls", fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "${engine.lastWrong?.name} was wrong against ${scene.opponent} — and with every weapon spent, there was nothing left to answer the first strike. Arjuna falls on Day ${day.day}.\n\nThe day begins anew, with the full arsenal returned."
                )
            },
        )
    }
}

// ------------------------------------------------------- Day complete etc.

@Composable
fun DayCompleteScreen(engine: GameEngine, onNext: () -> Unit, onMap: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(warBrush())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🌅", fontSize = 56.sp)
        Text("Day ${engine.currentDay.day} is won!", color = WarGold, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(8.dp))
        Text("Day score: ${engine.dayScore}", color = WarCream, fontSize = 16.sp)
        Text("Total: ${engine.totalScore}", color = WarCream, fontSize = 16.sp)
        Text("Arsenal restored for the next dawn.", color = Color(0xFFB0C4DE), fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onNext, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = WarGold)) {
            Text("March to Day ${engine.currentDay.day + 1}", color = WarInk)
        }
        TextButton(onClick = onMap) { Text("Back to the map", color = WarCream) }
    }
}

@Composable
fun VictoryScreen(totalScore: Int, maxPossible: Int, onRestart: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(warBrush())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🏆", fontSize = 60.sp)
        Text("Jaya! Vijaya!", color = WarGold, fontSize = 30.sp, fontWeight = FontWeight.Black)
        Text("All 18 days fought. Dharma upheld.", color = WarCream, fontSize = 15.sp)
        Spacer(Modifier.height(12.dp))
        Text("Final score: $totalScore / $maxPossible", color = WarCream, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onRestart, colors = ButtonDefaults.buttonColors(containerColor = WarGold)) {
            Text("Fight the war again", color = WarInk)
        }
    }
}
