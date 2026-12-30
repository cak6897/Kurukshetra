package com.kurukshetra.game

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.kurukshetra.game.ui.BattleScreen
import com.kurukshetra.game.ui.DayCompleteScreen
import com.kurukshetra.game.ui.DayMapScreen
import com.kurukshetra.game.ui.PaywallScreen
import com.kurukshetra.game.ui.VictoryScreen
import com.kurukshetra.game.ui.WelcomeScreen

class MainActivity : ComponentActivity() {

    private var billing: BillingManager? = null

    // Compose-observed entitlement; BillingManager callbacks update it.
    private var entitled by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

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

private enum class AppScreen { WELCOME, PAYWALL, MAP, BATTLE, DAY_COMPLETE, VICTORY }

@Composable
fun KurukshetraApp(billing: BillingManager?, entitled: Boolean) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("kk_progress", Context.MODE_PRIVATE) }

    var screen by remember { mutableStateOf(AppScreen.WELCOME) }
    var maxUnlocked by remember { mutableIntStateOf(prefs.getInt("max_unlocked", 0)) }
    var banked by remember { mutableIntStateOf(prefs.getInt("banked", 0)) }
    var engine by remember { mutableStateOf(GameEngine()) }

    val maxPossible = remember { GameData.days.sumOf { it.scenes.size } * 1000 }

    when (screen) {
        AppScreen.WELCOME -> WelcomeScreen(
            onPlayFree = {
                engine = GameEngine().apply { bankedScore = banked; restoreAt(maxUnlocked) }
                screen = AppScreen.BATTLE
            },
            onSubscribe = { screen = AppScreen.PAYWALL },
        )

        AppScreen.PAYWALL -> PaywallScreen(
            billing = billing,
            entitled = entitled,
            onEntitled = { screen = AppScreen.MAP },
            onBack = { screen = AppScreen.WELCOME },
        )

        AppScreen.MAP -> DayMapScreen(
            maxUnlocked = maxUnlocked,
            totalScore = banked,
            entitled = entitled,
            onDay = { index ->
                engine = GameEngine().apply { bankedScore = banked; restoreAt(index) }
                screen = AppScreen.BATTLE
            },
            onSubscribe = { screen = AppScreen.PAYWALL },
        )

        AppScreen.BATTLE -> BattleScreen(
            engine = engine,
            onDayComplete = {
                if (engine.dayIndex + 1 > maxUnlocked) {
                    maxUnlocked = engine.dayIndex + 1
                    banked = engine.bankedScore
                    prefs.edit().putInt("max_unlocked", maxUnlocked).putInt("banked", banked).apply()
                }
                screen = AppScreen.DAY_COMPLETE
            },
            onVictory = {
                banked = engine.bankedScore
                prefs.edit().putInt("banked", banked).apply()
                screen = AppScreen.VICTORY
            },
            onExit = { screen = AppScreen.MAP },
        )

        AppScreen.DAY_COMPLETE -> DayCompleteScreen(
            engine = engine,
            onNext = {
                engine.nextDay()
                screen = AppScreen.BATTLE
            },
            onMap = { screen = AppScreen.MAP },
        )

        AppScreen.VICTORY -> VictoryScreen(
            totalScore = engine.totalScore,
            maxPossible = maxPossible,
            onRestart = {
                maxUnlocked = 0
                banked = 0
                prefs.edit().putInt("max_unlocked", 0).putInt("banked", 0).apply()
                engine = GameEngine().apply { restoreAt(0) }
                screen = AppScreen.MAP
            },
        )
    }
}
