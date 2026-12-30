package com.kurukshetra.game.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kurukshetra.game.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Scene art pipeline (AI-image slot):
 *  1. Bundled drawable  `day{d}_scene{s}`  — drop AI-generated images into
 *     app/src/main/res/drawable-nodpi/ with this exact name.
 *  2. Remote image at   {IMAGE_BASE_URL}/day{d}_scene{s}.jpg  (BuildConfig,
 *     settable at build time via KK_IMAGE_BASE_URL).
 *  3. Procedural vivid fallback art so the game never shows a blank screen.
 */
@Composable
fun SceneArt(day: Int, sceneIndex: Int, warriorLabel: String, opponentLabel: String, opponentSymbol: String) {
    val ctx = LocalContext.current
    val resId = remember(day, sceneIndex) {
        ctx.resources.getIdentifier("day${day}_scene${sceneIndex}", "drawable", ctx.packageName)
    }
    if (resId != 0) {
        Image(
            painter = painterResource(resId),
            contentDescription = "Scene art",
            modifier = Modifier.fillMaxWidth().height(190.dp),
            contentScale = ContentScale.Crop,
        )
        return
    }
    var remote by remember(day, sceneIndex) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(day, sceneIndex) {
        withContext(Dispatchers.IO) {
            // 1) disk cache — a scene is downloaded once per install, never again
            try {
                val cacheFile = File(ctx.cacheDir, "kk_art/day${day}_scene${sceneIndex}.jpg")
                if (cacheFile.exists()) {
                    BitmapFactory.decodeFile(cacheFile.absolutePath)?.let {
                        remote = it
                        return@withContext
                    }
                }
                // 2) network, then cache
                val url = URL("${BuildConfig.IMAGE_BASE_URL}/day${day}_scene${sceneIndex}.jpg")
                val conn = url.openConnection() as HttpURLConnection
                try {
                    conn.connectTimeout = 4000
                    conn.readTimeout = 6000
                    if (conn.responseCode == 200) {
                        val bmp = conn.inputStream.use { BitmapFactory.decodeStream(it) }
                        if (bmp != null) {
                            remote = bmp
                            cacheFile.parentFile?.mkdirs()
                            FileOutputStream(cacheFile).use { out ->
                                bmp.compress(Bitmap.CompressFormat.JPEG, 80, out)
                            }
                        }
                    }
                } finally {
                    conn.disconnect() // the socket is released on every path, success or not
                }
            } catch (_: Exception) { /* fall back to procedural art */ }
        }
    }
    remote?.let {
        Image(
            bitmap = it.asImageBitmap(),
            contentDescription = "Scene art",
            modifier = Modifier.fillMaxWidth().height(190.dp),
            contentScale = ContentScale.Crop,
        )
        return
    }
    ProceduralSceneArt(day, warriorLabel, opponentLabel, opponentSymbol)
}

// Distinct vivid palette per day so every level feels like a new scene.
private val DAY_PALETTES = listOf(
    listOf(Color(0xFFB71C1C), Color(0xFFFF8F00)), // day 1: crimson-saffron dawn
    listOf(Color(0xFF4A148C), Color(0xFFE65100)),
    listOf(Color(0xFF0D47A1), Color(0xFFFFA000)),
    listOf(Color(0xFF33691E), Color(0xFFF57C00)),
    listOf(Color(0xFF880E4F), Color(0xFFFFB300)),
    listOf(Color(0xFF006064), Color(0xFFFF7043)),
    listOf(Color(0xFF1A237E), Color(0xFFD84315)),
    listOf(Color(0xFF4E342E), Color(0xFFFFB74D)),
    listOf(Color(0xFFBF360C), Color(0xFFFFD54F)),
    listOf(Color(0xFF311B92), Color(0xFFFF5252)),
    listOf(Color(0xFF004D40), Color(0xFFFFAB40)),
    listOf(Color(0xFF827717), Color(0xFFFF7043)),
    listOf(Color(0xFFB71C1C), Color(0xFF4DD0E1)),
    listOf(Color(0xFF1B5E20), Color(0xFFEEFF41)),
    listOf(Color(0xFF01579B), Color(0xFFFFCA28)),
    listOf(Color(0xFF6A1B9A), Color(0xFFFF6E40)),
    listOf(Color(0xFF870000), Color(0xFFFFD740)),
    listOf(Color(0xFF0D47A1), Color(0xFFFFAB91)),
)

@Composable
private fun ProceduralSceneArt(day: Int, warriorLabel: String, opponentLabel: String, opponentSymbol: String) {
    val palette = DAY_PALETTES[(day - 1).coerceIn(0, DAY_PALETTES.size - 1)]
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .background(
                Brush.verticalGradient(
                    listOf(palette[0], palette[0].copy(alpha = 0.85f), palette[1])
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        // battlefield sun
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(56.dp)
                .background(Brush.radialGradient(listOf(Color(0xFFFFF176), Color.Transparent)), RoundedCornerShape(50))
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(opponentSymbol, fontSize = 48.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                "⚔️  ${warriorLabel.uppercase()}  vs  $opponentLabel  ⚔️",
                color = Color(0xFFFFF8E1),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
            )
            Text(
                "Day $day of the great war",
                color = Color(0xFFFFE082),
                fontSize = 12.sp,
            )
        }
    }
}
