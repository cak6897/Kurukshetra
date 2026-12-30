package com.kurukshetra.game

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.kurukshetra.game.Auth
import com.kurukshetra.game.ui.BattleScreen
import com.kurukshetra.game.ui.CharacterSelectScreen
import com.kurukshetra.game.ui.DayCompleteScreen
import com.kurukshetra.game.ui.DayMapScreen
import com.kurukshetra.game.ui.ForgotPasswordScreen
import com.kurukshetra.game.ui.HallOfFameScreen
import com.kurukshetra.game.ui.LeaderboardEntry
import com.kurukshetra.game.ui.LoginScreen
import com.kurukshetra.game.ui.PaywallScreen
import com.kurukshetra.game.ui.RegisterScreen
import com.kurukshetra.game.ui.VictoryScreen
import com.kurukshetra.game.ui.WelcomeScreen

class MainActivity : ComponentActivity() {

    private var billing: BillingManager? = null

    // Compose-observed entitlement; BillingManager callbacks update it.
    private var entitled by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        GameAudio.init(this) // synthesized war audio (conch, strikes, ambience)
        billing = BillingManager(this) { e -> entitled = e }
        billing?.start()
        entitled = billing?.cachedEntitlement() ?: false

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    KurukshetraApp(billing = billing, entitled = entitled)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        billing?.checkEntitlement() // subscription state may have changed in Play
    }

    override fun onDestroy() {
        billing?.dispose()
        super.onDestroy()
    }
}

private enum class AppScreen { LOGIN, REGISTER, FORGOT, HALL_OF_FAME, WELCOME, PAYWALL, CHARACTER_SELECT, MAP, BATTLE, DAY_COMPLETE, VICTORY }

/** Every screen that touches the war itself requires the paid entitlement. */
private val GAMEPLAY_SCREENS =
    setOf(AppScreen.CHARACTER_SELECT, AppScreen.MAP, AppScreen.BATTLE, AppScreen.DAY_COMPLETE)

// --------------------------------------------------- Leaderboard (top 5)

private fun loadLeaderboard(prefs: SharedPreferences): List<LeaderboardEntry> =
    prefs.getString("entries", null)
        ?.split(";")
        ?.filter { it.isNotBlank() }
        ?.mapNotNull { raw ->
            val p = raw.split("|")
            if (p.size >= 3) LeaderboardEntry(p[0].toIntOrNull() ?: 0, p[1], p.drop(2).joinToString("|")) else null
        }
        ?: emptyList()

private fun saveLeaderboard(prefs: SharedPreferences, entries: List<LeaderboardEntry>) {
    prefs.edit()
        .putString("entries", entries.take(5).joinToString(";") {
            "${it.score}|${sanitizeField(it.name)}|${sanitizeField(it.fate)}"
        })
        .apply()
}

/** Fields are joined with ';' and '|' — strip those delimiters from user data. */
private fun sanitizeField(s: String): String = s.replace(';', ',').replace('|', '/')

/** Insert a run's result and return the new top-5 (highest score first). */
private fun recordRun(prefs: SharedPreferences, score: Int, name: String, fate: String): List<LeaderboardEntry> {
    val updated = (loadLeaderboard(prefs) + LeaderboardEntry(score, name, fate))
        .sortedByDescending { it.score }
        .take(5)
    saveLeaderboard(prefs, updated)
    return updated
}

@Composable
fun KurukshetraApp(billing: BillingManager?, entitled: Boolean) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("kk_progress", Context.MODE_PRIVATE) }
    val hallPrefs = remember { ctx.getSharedPreferences("kk_leaderboard", Context.MODE_PRIVATE) }

    // Account gate first: register on a fresh install, sign in otherwise.
    // Sessions are device-bound — a copied account fails sessionValid here
    // and at every login. After sign-in, the Hall of Fame is shown once per
    // launch (login time).
    var screen by remember {
        mutableStateOf(
            when {
                !Auth.hasAccount(ctx) -> AppScreen.REGISTER
                !Auth.sessionValid(ctx) -> AppScreen.LOGIN
                else -> AppScreen.HALL_OF_FAME
            }
        )
    }

    // THE WAR IS PAID: no gameplay screen is ever reachable without the
    // lifetime purchase. If entitlement is ever lost (Play revocation,
    // refund, offline cache tamper) while on a gameplay screen, the player
    // is thrown back to the paywall immediately.
    LaunchedEffect(entitled, screen) {
        if (!entitled && screen in GAMEPLAY_SCREENS) screen = AppScreen.PAYWALL
    }
    var maxUnlocked by remember { mutableIntStateOf(prefs.getInt("max_unlocked", 0)) }
    var banked by remember { mutableIntStateOf(prefs.getInt("banked", 0)) }
    var warriorName by remember { mutableStateOf(prefs.getString("warrior", null)) }
    var engine by remember { mutableStateOf<GameEngine?>(null) }
    var leaderboard by remember { mutableStateOf(loadLeaderboard(hallPrefs)) }
    var victoryScore by remember { mutableIntStateOf(0) }

    fun makeEngine(warrior: Warrior): GameEngine =
        GameEngine(warrior).apply {
            bankedScore = banked
            restoreAt(maxUnlocked)
        }

    fun persistBanked() {
        banked = engine?.bankedScore ?: 0
        prefs.edit().putInt("banked", banked).apply()
    }

    when (screen) {
        // Fresh install: create the device account (email + password + a
        // security question for lost-password recovery).
        AppScreen.REGISTER -> RegisterScreen(
            onRegistered = { screen = AppScreen.HALL_OF_FAME },
            onGoLogin = { screen = AppScreen.LOGIN },
        )

        AppScreen.LOGIN -> LoginScreen(
            onLoggedIn = { screen = AppScreen.HALL_OF_FAME },
            onForgot = { screen = AppScreen.FORGOT },
            onGoRegister = { screen = AppScreen.REGISTER },
        )

        AppScreen.FORGOT -> ForgotPasswordScreen(
            onDone = { screen = AppScreen.LOGIN },
            onBack = { screen = AppScreen.LOGIN },
        )

        // Login-time screen: the top 5 of all ages, shown once per launch.
        AppScreen.HALL_OF_FAME -> HallOfFameScreen(
            entries = leaderboard,
            onEnter = { screen = AppScreen.WELCOME },
        )

        AppScreen.WELCOME -> WelcomeScreen(
            entitled = entitled,
            onPlay = { screen = AppScreen.CHARACTER_SELECT },
            onBuy = { screen = AppScreen.PAYWALL },
        )

        AppScreen.PAYWALL -> PaywallScreen(
            billing = billing,
            entitled = entitled,
            onEntitled = { screen = AppScreen.MAP },
            onBack = { screen = AppScreen.WELCOME },
        )

        AppScreen.CHARACTER_SELECT -> CharacterSelectScreen(
            currentName = warriorName,
            onConfirm = { warrior ->
                // Changing commander mid-run never resets points — the score
                // belongs to the player, not the character.
                warriorName = warrior.name
                prefs.edit().putString("warrior", warrior.name).apply()
                engine = makeEngine(warrior)
                screen = AppScreen.BATTLE
            },
            onBack = { screen = if (engine == null) AppScreen.WELCOME else AppScreen.MAP },
        )

        AppScreen.MAP -> DayMapScreen(
            warriorName = warriorName ?: "Arjuna",
            fallsOnDay = warriorName?.let { runCatching { Warriors.of(it) }.getOrNull() }?.fallsOnDay,
            maxUnlocked = maxUnlocked,
            totalScore = banked,
            entitled = entitled,
            onDay = { index ->
                // Guarded lookup: stale prefs must never crash the map.
                val w = (warriorName ?: "Arjuna").let { name ->
                    runCatching { Warriors.of(name) }.getOrElse { Warriors.of("Arjuna") }
                }
                engine = GameEngine(w).apply {
                    bankedScore = banked
                    // Resume a mid-day run (process death) when warrior + day match.
                    val snap = RunStore.loadSnapshot(ctx)
                    val savedDay = snap?.substringBefore('|')?.toIntOrNull()
                    val resumed = snap != null && RunStore.loadWarrior(ctx) == w.name &&
                        savedDay == index && restoreSnapshot(snap)
                    if (!resumed) restoreAt(index)
                }
                screen = AppScreen.BATTLE
            },
            onBuy = { screen = AppScreen.PAYWALL },
            onChangeWarrior = { screen = AppScreen.CHARACTER_SELECT },
            onSignOut = {
                Auth.signOut(ctx)
                screen = AppScreen.LOGIN
            },
        )

        AppScreen.BATTLE -> {
            val e = engine
            if (e == null) {
                // No engine yet (e.g. entitlement path skipped selection).
                screen = AppScreen.CHARACTER_SELECT
            } else {
                BattleScreen(
                    engine = e,
                    onDayComplete = {
                        if (e.dayIndex + 1 > maxUnlocked) {
                            maxUnlocked = e.dayIndex + 1
                            prefs.edit().putInt("max_unlocked", maxUnlocked).apply()
                        }
                        persistBanked()
                        RunStore.clear(ctx)
                        screen = AppScreen.DAY_COMPLETE
                    },
                    onVictory = {
                        // 18 days survived: the score is sung in the Hall of
                        // Fame, then the ledger resets to zero.
                        victoryScore = e.totalScore
                        leaderboard = recordRun(hallPrefs, e.totalScore, e.warrior.name, "Vijaya — survived all 18 days")
                        e.resetPoints()
                        maxUnlocked = 0
                        banked = 0
                        RunStore.clear(ctx)
                        prefs.edit().putInt("max_unlocked", 0).putInt("banked", 0).apply()
                        screen = AppScreen.VICTORY
                    },
                    onDeath = {
                        // Death on any day: the lifetime points are lost,
                        // recorded once in the Hall of Fame, then reset.
                        leaderboard = recordRun(hallPrefs, e.totalScore, e.warrior.name, "Fell on Day ${e.currentDay.day}")
                        e.resetPoints()
                        e.restartDay()
                        banked = 0
                        prefs.edit().putInt("banked", 0).apply()
                        // Stay in the battle: the day restarts with an empty ledger.
                    },
                    onFate = {
                        // The commander's epic ends on their fate day, no matter
                        // how full the quiver: points recorded once, then reset.
                        val fateDay = e.warrior.fallsOnDay
                        leaderboard = recordRun(
                            hallPrefs, e.totalScore, e.warrior.name,
                            "Fell on Day $fateDay — ${e.warrior.fate}",
                        )
                        e.resetPoints()
                        banked = 0
                        RunStore.clear(ctx)
                        prefs.edit().putInt("banked", 0).apply()
                        engine = null
                        screen = AppScreen.CHARACTER_SELECT
                    },
                    onExit = {
                        persistBanked()
                        screen = AppScreen.MAP
                    },
                )
            }
        }

        AppScreen.DAY_COMPLETE -> {
            val e = engine
            if (e == null) screen = AppScreen.MAP else DayCompleteScreen(
                engine = e,
                onNext = {
                    RunStore.clear(ctx)
                    e.nextDay()
                    persistBanked()
                    screen = AppScreen.BATTLE
                },
                onMap = { persistBanked(); screen = AppScreen.MAP },
            )
        }

        AppScreen.VICTORY -> VictoryScreen(
            totalScore = victoryScore,
            maxPossible = engine?.let { GameData.maxPossibleFor(it.warrior) } ?: 0,
            onRestart = {
                engine = null
                screen = AppScreen.CHARACTER_SELECT
            },
        )
    }
}
