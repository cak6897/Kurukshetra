package com.kurukshetra.game.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kurukshetra.game.Armory
import com.kurukshetra.game.Army
import com.kurukshetra.game.BillingManager
import com.kurukshetra.game.Category
import com.kurukshetra.game.GameAudio
import com.kurukshetra.game.GameData
import com.kurukshetra.game.GameEngine
import com.kurukshetra.game.Phase
import com.kurukshetra.game.RunStore
import com.kurukshetra.game.Warriors
import com.kurukshetra.game.BuildConfig
import com.kurukshetra.game.Weapon
import com.kurukshetra.game.Warrior

val WarCrimson = Color(0xFF870000)
val WarSaffron = Color(0xFFFF8F00)
val WarGold = Color(0xFFFFD54F)
val WarCream = Color(0xFFFFF8E1)
val WarInk = Color(0xFF1A0500)
val WarBlue = Color(0xFF1565C0)    // Pandava
val WarDarkRed = Color(0xFFB71C1C) // Kaurava

fun warBrush() = Brush.verticalGradient(listOf(Color(0xFF2B0A00), WarCrimson, Color(0xFFE65100)))

fun cardBackBrush() = Brush.linearGradient(listOf(Color(0xFF4A0C0C), WarCrimson, Color(0xFF7B1FA2)))

/** One Hall of Fame record: score, commander, and how the run ended. */
data class LeaderboardEntry(val score: Int, val name: String, val fate: String)

// ------------------------------------------------------------ Hall of Fame

/**
 * Shown ONCE per app launch, at "login" time — the top 5 warriors by
 * lifetime points, whether still playing or fallen.
 */
@Composable
fun HallOfFameScreen(entries: List<LeaderboardEntry>, onEnter: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(warBrush())
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(28.dp))
        Text("📜", fontSize = 56.sp)
        Text("HALL OF FAME", color = WarGold, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Text("The five mightiest of Kurukshetra", color = WarCream, fontSize = 14.sp)
        Spacer(Modifier.height(18.dp))

        if (entries.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0x33000000)), shape = RoundedCornerShape(16.dp)) {
                Text(
                    "No warrior has yet been sung of.\nBe the first name in the epic.",
                    color = WarCream, fontSize = 14.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp),
                )
            }
        } else {
            entries.forEachIndexed { i, e ->
                Card(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (i == 0) Color(0x66FFD54F) else Color(0x33000000)
                    ),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            when (i) { 0 -> "🥇"; 1 -> "🥈"; 2 -> "🥉"; else -> "${i + 1}." },
                            fontSize = 20.sp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(e.name, color = WarGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(e.fate, color = WarCream, fontSize = 12.sp)
                        }
                        Text("⭐ ${e.score}", color = WarGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onEnter,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = WarGold),
        ) { Text("Enter Kurukshetra", color = WarInk, fontSize = 16.sp) }
        Spacer(Modifier.height(24.dp))
    }
}

// ------------------------------------------------------- Character select

@Composable
fun CharacterSelectScreen(currentName: String?, onConfirm: (Warrior) -> Unit, onBack: () -> Unit) {
    var selected by remember { mutableStateOf(Warriors.ALL.firstOrNull { it.name == currentName }) }

    Column(
        Modifier
            .fillMaxSize()
            .background(warBrush())
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Choose Your Commander", color = WarGold, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Text("25 warriors of the Pandava and Kaurava hosts", color = WarCream, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))

        listOf(Army.PANDAVA to "Pandava Army", Army.KAURAVA to "Kaurava Army").forEach { (army, title) ->
            Text(
                title,
                color = if (army == Army.PANDAVA) WarBlue else WarDarkRed,
                fontSize = 15.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp),
            )
            val members = Warriors.ALL.filter { it.army == army }
            members.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { w ->
                        val isSel = selected?.name == w.name
                        Card(
                            Modifier
                                .weight(1f)
                                .clickable { selected = w }
                                .border(
                                    width = if (isSel) 2.dp else 0.dp,
                                    color = if (isSel) WarGold else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp),
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSel) Color(0x66FFD54F) else Color(0x33000000)
                            ),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Column(
                                Modifier.padding(vertical = 8.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(w.symbol, fontSize = 20.sp)
                                Text(
                                    w.name, color = WarCream, fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold, maxLines = 1,
                                )
                            }
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(6.dp))
            }
        }

        selected?.let { w ->
            Spacer(Modifier.height(10.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color(0x55FFD54F)), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("${w.symbol}  ${w.name}", color = WarInk, fontSize = 17.sp, fontWeight = FontWeight.Black)
                    Text(w.epithet, color = Color(0xFF5D4037), fontSize = 12.sp)
                    Text(
                        if (w.fallsOnDay == null) "Survives all 18 days of the war"
                        else "Fights Days 1–${w.fallsOnDay} — falls as the epic ordains",
                        color = WarCrimson, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    )
                    Text(w.fate, color = Color(0xFF6D4C41), fontSize = 11.sp)
                    Text(
                        "Peak glory: \u2b50 ${GameData.maxPossibleFor(w)} points" +
                            if (w.fallsOnDay == null) "" else " (Days 1\u2013${w.fallsOnDay})",
                        color = WarInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${w.weapons.size} weapons in the quiver — drawn blind as face-down cards; you know each weapon only after it lands.",
                        color = Color(0xFF4E342E), fontSize = 11.sp,
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Button(
            onClick = { selected?.let(onConfirm) },
            enabled = selected != null,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = WarGold),
        ) { Text("Take up arms${selected?.let { " as ${it.name}" } ?: ""}", color = WarInk, fontSize = 15.sp) }
        TextButton(onClick = onBack) { Text("Back", color = WarCream) }
        Spacer(Modifier.height(20.dp))
    }
}

// ---------------------------------------------------------------- Welcome

@Composable
fun WelcomeScreen(entitled: Boolean, onPlay: () -> Unit, onBuy: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(warBrush())
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(20.dp))
        Text("🏹", fontSize = 60.sp)
        Text("KURUKSHETRA", color = WarGold, fontSize = 30.sp, fontWeight = FontWeight.Black)
        Text("The 18-Day War — choose any of 25 commanders", color = WarCream, fontSize = 15.sp)
        Spacer(Modifier.height(18.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0x33000000)), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                listOf(
                    "⚔️ Fight all 18 days of the Mahabharata war",
                    "🛡️ Play as any of 25 heroes — Pandava or Kaurava",
                    "🎴 No weapon options are shown — flip a face-down card and let fate draw your weapon",
                    "✅ The right kind of weapon: points equal to its complexity (an everyday bow wins little; Pashupatastra wins much), re-armed",
                    "❌ A wrong draw: 0 points, and that weapon is LOST",
                    "⏳ Every commander's fate is fixed — Bhishma fights only until Day 10, Abhimanyu until Day 13, Karna until Day 17…",
                    "🏆 Your points live for your whole life in the war — fall, and they reset to zero",
                    "📜 Hall of Fame: the top 5 warriors of the age, shown when you enter",
                ).forEach {
                    Text(it, color = WarCream, fontSize = 13.sp, modifier = Modifier.padding(vertical = 3.dp))
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        if (entitled) {
            Button(
                onClick = onPlay,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = WarGold),
            ) { Text("⚔️ Enter the battlefield", color = WarInk, fontSize = 16.sp) }
            Spacer(Modifier.height(6.dp))
            Text("Lifetime warrior — the whole 18-day war is yours, forever.", color = WarSaffron, fontSize = 12.sp)
        } else {
            Button(
                onClick = onBuy,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = WarGold),
            ) { Text("Buy once — ₹299 (lifetime)", color = WarInk, fontSize = 16.sp) }
            Spacer(Modifier.height(6.dp))
            Text(
                "One purchase unlocks all 18 days and all 25 commanders — no renewals, no subscriptions, yours forever.",
                color = WarCream, fontSize = 12.sp, textAlign = TextAlign.Center,
            )
        }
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
            "All 18 days of the great war, for all 25 commanders. One payment — ₹299, once — and the war is yours for life. Nothing renews, nothing expires.",
            color = WarCream, fontSize = 14.sp, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                if (billing == null || !billing.available) {
                    msg = "Google Play Billing is not available on this device/account. The lifetime unlock is available in the Play Store build."
                } else {
                    val a = activity
                    if (a != null && !billing.launchLifetimeCheckout(a)) {
                        msg = "Could not start checkout — try again."
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = WarGold),
        ) { Text("Buy once — ₹299 (lifetime)", color = WarInk, fontSize = 16.sp) }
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
    warriorName: String,
    fallsOnDay: Int?, // the commander's fate day (null = survives all 18)
    maxUnlocked: Int, // 0-based index of highest unlocked day
    totalScore: Int,
    entitled: Boolean,
    onDay: (Int) -> Unit,
    onBuy: () -> Unit,
    onChangeWarrior: () -> Unit,
    onSignOut: () -> Unit,
) {
    var showSettings by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxSize()
            .background(warBrush())
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Kurukshetra — 18 Days", color = WarGold, fontSize = 22.sp, fontWeight = FontWeight.Black)
            SoundToggle()
        }
        Text("Commander: $warriorName", color = WarCream, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text("Lifetime score: ⭐ $totalScore", color = WarGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        TextButton(onClick = onChangeWarrior) {
            Text("🛡️ Change commander (points are kept)", color = WarSaffron, fontSize = 12.sp)
        }
        if (!entitled) {
            TextButton(onClick = onBuy) {
                Text("🔓 Unlock the whole war — ₹299, once, forever", color = WarSaffron, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(4.dp))
        GameData.days.forEachIndexed { index, day ->
            val fateLocked = fallsOnDay != null && index + 1 > fallsOnDay
            val locked = fateLocked || index > maxUnlocked
            val playable = index <= maxUnlocked && !fateLocked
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
                    onClick = { onDay(index) },
                    enabled = !locked, // locked days are disabled, not silent no-ops
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        when {
                            fateLocked -> "📜 Day ${day.day} — beyond ${warriorName}'s fate"
                            locked -> "🔒 Day ${day.day} — ${day.title}"
                            else -> "⚔️ Day ${day.day} — ${day.title}"
                        },
                        color = if (locked) Color(0xFFB0A8A0) else WarInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        TextButton(onClick = { showSettings = true }) {
            Text("⚙️ Settings", color = Color(0xFFB0A8A0), fontSize = 12.sp)
        }
        Spacer(Modifier.height(12.dp))
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            confirmButton = {
                TextButton(onClick = { showSettings = false }) { Text("Close") }
            },
            title = { Text("⚙️ Settings", fontWeight = FontWeight.Black) },
            text = {
                Column {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("War audio", fontSize = 14.sp)
                        SoundToggle()
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Version ${BuildConfig.VERSION_NAME}", fontSize = 12.sp, color = Color(0xFF6D4C41))
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = onSignOut) {
                        Text("Sign out", color = WarCrimson)
                    }
                }
            },
        )
    }
}

// ---------------------------------------------------------------- Battle

/**
 * Battle scene. Weapon options are NEVER shown: the remaining arsenal is
 * dealt as face-down cards (shuffled fresh for every scene), and flipping
 * one is the player's random draw.
 */
@Composable
fun BattleScreen(
    engine: GameEngine,
    onDayComplete: () -> Unit,
    onVictory: () -> Unit,
    onDeath: () -> Unit,
    onFate: () -> Unit,
    onExit: () -> Unit,
) {
    val day = engine.currentDay
    val scene = engine.scene

    // War audio: conch at the first light of the day, then the day's
    // battlefield ambience loops until the player leaves.
    DisposableEffect(engine.dayIndex) {
        GameAudio.conch()
        GameAudio.ambient(day.day)
        onDispose { GameAudio.stopAmbient() }
    }
    // Stings for the verdict of each draw.
    LaunchedEffect(engine.phase) {
        when (engine.phase) {
            Phase.CORRECT -> GameAudio.correct()
            Phase.WRONG_CHOICE -> GameAudio.wrong()
            Phase.DEAD -> GameAudio.death()
            Phase.FALLEN -> GameAudio.fate()
            else -> {}
        }
    }
    // Mid-run persistence: snapshot the live state whenever a fresh scene is
    // on screen, so a process death resumes exactly here (never mid-draw).
    val runCtx = LocalContext.current
    LaunchedEffect(
        engine.dayIndex,
        engine.sceneIndex,
        engine.arsenal.size,
        engine.bankedScore,
        engine.dayScore,
        engine.phase,
    ) {
        if (engine.phase == Phase.SCENE) RunStore.save(runCtx, engine)
    }

    // Face-down deck: reshuffled per scene and whenever the arsenal changes.
    val deck = remember(engine.dayIndex, engine.sceneIndex, engine.arsenal.size) {
        engine.arsenal.shuffled()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(warBrush())
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onExit) { Text("Map", color = WarCream, fontSize = 13.sp) }
            Text("Day ${day.day} • Scene ${engine.sceneIndex + 1}/${engine.sceneCount}", color = WarGold, fontSize = 13.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⭐ ${engine.totalScore}", color = WarGold, fontSize = 13.sp)
                SoundToggle()
            }
        }
        Spacer(Modifier.height(6.dp))

        Card(shape = RoundedCornerShape(14.dp)) {
            Column {
                SceneArt(
                    day = day.day,
                    sceneIndex = engine.sceneIndex,
                    warriorLabel = engine.warrior.name,
                    opponentLabel = scene.opponent,
                    opponentSymbol = scene.opponentSymbol,
                )
                Column(Modifier.padding(14.dp)) {
                    Text(
                        "You are ${engine.warrior.name.uppercase()} ${engine.warrior.symbol}",
                        color = WarCrimson, fontWeight = FontWeight.Black, fontSize = 14.sp,
                    )
                    Text("Opponent: ${scene.opponent}", color = Color(0xFF6D4C41), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(scene.narration, fontSize = 14.sp, color = WarInk)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "Your quiver of fate — flip a card, know it only after the draw:",
            color = WarGold, fontSize = 14.sp, fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))

        // Face-down cards (no weapon names shown until flipped).
        deck.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { weapon ->
                    val isDrawn = engine.lastDrawn?.id == weapon.id && engine.phase != Phase.SCENE
                    Card(
                        Modifier
                            .weight(1f)
                            .height(92.dp)
                            .clickable(enabled = engine.phase == Phase.SCENE) {
                                engine.draw(weapon)
                                GameAudio.strike(weapon.category)   // the drawn weapon answers — hear its nature
                            }
                            .border(
                                width = if (isDrawn) 2.dp else 1.dp,
                                color = if (isDrawn) WarGold else Color(0x66FFD54F),
                                shape = RoundedCornerShape(10.dp),
                            ),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(cardBackBrush()),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (isDrawn) weapon.symbol else "⚔️", fontSize = 24.sp)
                                Text(
                                    if (isDrawn) weapon.name else "Mystery weapon",
                                    color = WarCream,
                                    fontSize = if (isDrawn) 10.sp else 11.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                )
                            }
                        }
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(8.dp))
        }

        Text("Cards remaining: ${engine.arsenal.size}", color = WarCream, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
    }

    // ---- Revealed card + correct answer ----
    if (engine.phase == Phase.CORRECT) {
        val drawn = engine.lastDrawn
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {
                TextButton(onClick = {
                    engine.acknowledgeCorrect()
                    if (engine.phase == Phase.DAY_COMPLETE) onDayComplete()
                    if (engine.phase == Phase.VICTORY) onVictory()
                }) { Text("Onward!") }
            },
            title = { Text("✅ +${drawn?.points ?: 0} points!", fontWeight = FontWeight.Black) },
            text = {
                Column {
                    Text("${drawn?.symbol ?: ""} You drew ${drawn?.name ?: "?"} — the right kind of weapon for this moment.")
                    Spacer(Modifier.height(6.dp))
                    Text(engine.correctFlash ?: "")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "History remembers: ${Armory.of(scene.historic).name}",
                        fontSize = 12.sp, color = Color(0xFF6D4C41),
                    )
                }
            },
        )
    }

    // ---- Wrong draw: restart level or continue without the weapon ----
    if (engine.phase == Phase.WRONG_CHOICE) {
        val drawn = engine.lastDrawn
        AlertDialog(
            onDismissRequest = {},
            title = { Text("❌ Wrong weapon!", fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "You drew ${drawn?.name}. It was not the right answer against ${scene.opponent} — 0 points, and the weapon is LOST from your arsenal.\n\n" +
                        "Cards remaining: ${engine.arsenal.size}.\n\nRestart Day ${day.day}, or continue the war without it?"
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

    // ---- Fate day: the epic ends this commander's run, arsenal or no arsenal ----
    if (engine.phase == Phase.FALLEN) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {
                TextButton(onClick = onFate) { Text("So it is written") }
            },
            title = { Text("📜 ${engine.warrior.name} Fulfills Fate", fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "Day ${engine.warrior.fallsOnDay} ends as the epic ordains: ${engine.warrior.fate}.\n\n" +
                        "No quiver, however full, can change what is written. All ${engine.totalScore} lifetime points are sung once in the Hall of Fame — and the ledger resets."
                )
            },
        )
    }

    // ---- Disarmed: the first strike kills the commander; points reset ----
    if (engine.phase == Phase.DEAD) {
        val drawn = engine.lastDrawn
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {
                TextButton(onClick = onDeath) { Text("Rise again") }
            },
            title = { Text("☠️ ${engine.warrior.name} Falls", fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "${drawn?.name} was wrong against ${scene.opponent} — and with every weapon spent, there was nothing left to answer the first strike. ${engine.warrior.name} falls on Day ${day.day}.\n\n" +
                        "All ${engine.totalScore} lifetime points are lost to time. The war begins anew with an empty ledger."
                )
            },
        )
    }
}

// ------------------------------------------------------- Day complete etc.

/**
 * Small speaker toggle, persisted across sessions. Reads GameAudio's
 * shared observable mute state, so every toggle on screen shows the same
 * value and flipping one updates all of them instantly.
 */
@Composable
fun SoundToggle() {
    val ctx = LocalContext.current
    val muted = GameAudio.muteState.value
    TextButton(
        onClick = { GameAudio.toggle(ctx) },
        modifier = Modifier.semantics { contentDescription = if (muted) "Unmute war audio" else "Mute war audio" },
    ) {
        Text(if (muted) "🔇" else "🔊", fontSize = 15.sp)
    }
}

@Composable
fun DayCompleteScreen(engine: GameEngine, onNext: () -> Unit, onMap: () -> Unit) {
    LaunchedEffect(Unit) { GameAudio.dayWon() }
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
        Text("Day score: ${engine.lastDayScore}", color = WarCream, fontSize = 16.sp)
        Text("Lifetime total: ⭐ ${engine.totalScore}", color = WarCream, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
    LaunchedEffect(Unit) { GameAudio.victory() }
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
        Text("All 18 days fought and survived. Dharma upheld.", color = WarCream, fontSize = 15.sp)
        Spacer(Modifier.height(12.dp))
        Text("Final score: ⭐ $totalScore / $maxPossible", color = WarCream, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("The score is now sung in the Hall of Fame — your ledger begins anew.", color = Color(0xFFB0C4DE), fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onRestart, colors = ButtonDefaults.buttonColors(containerColor = WarGold)) {
            Text("Fight the war again", color = WarInk)
        }
    }
}
