package com.kurukshetra.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kurukshetra.game.Auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * PBKDF2 (120,000 rounds) takes 100–300ms per hash — running it on the main
 * thread janks the UI and can ANR on slow devices. All auth calls go through
 * this helper: the work runs on Dispatchers.Default behind a busy flag, and
 * the result (null on success, error message otherwise) is delivered on the
 * main thread to [onResult]. Returns (busy, runAuth).
 */
@Composable
internal fun rememberAuthRunner(
    onResult: (String?) -> Unit,
): Pair<Boolean, ((() -> String?) -> Unit)> {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    val run: (() -> String?) -> Unit = { work ->
        if (!busy) {
            busy = true
            scope.launch {
                val err = withContext(Dispatchers.Default) { work() }
                busy = false
                onResult(err)
            }
        }
    }
    return busy to run
}

// --------------------------------------------------------- Register (signup)

/**
 * First-run screen: create the device account — email, password, and a
 * security question whose answer (with the registered email) can recover a
 * lost password.
 */
@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onGoLogin: () -> Unit,
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("What is the name of your first pet?") }
    var answer by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val (busy, runAuth) = rememberAuthRunner { err ->
        error = err
        if (err == null) onRegistered()
    }

    AuthScaffold(title = "Enlist, Warrior", subtitle = "Create your account — it stays on this device") {
        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = pass, onValueChange = { pass = it },
            label = { Text("Password (min 6 characters)") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = confirm, onValueChange = { confirm = it },
            label = { Text("Confirm password") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        Text("🔐 Lost-password recovery", color = WarGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = question, onValueChange = { question = it },
            label = { Text("Security question") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = answer, onValueChange = { answer = it },
            label = { Text("Your answer (never shown again)") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (pass != confirm) {
                    error = "The two passwords do not match."
                } else {
                    runAuth { Auth.register(ctx, email, pass, question, answer) }
                }
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = WarGold),
        ) { Text(if (busy) "Forging the account…" else "Create Account", color = WarInk, fontSize = 16.sp) }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onGoLogin) { Text("Already have an account? Sign in", color = WarCream) }
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Color(0xFFFFAB91), fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    }
}

// ------------------------------------------------------------------- Login

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onForgot: () -> Unit,
    onGoRegister: () -> Unit,
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val (busy, runAuth) = rememberAuthRunner { err ->
        error = err
        if (err == null) onLoggedIn()
    }

    AuthScaffold(title = "Welcome Back", subtitle = "Sign in to return to the war") {
        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = pass, onValueChange = { pass = it },
            label = { Text("Password") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { runAuth { Auth.login(ctx, email, pass) } },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = WarGold),
        ) { Text(if (busy) "Verifying…" else "Sign In", color = WarInk, fontSize = 16.sp) }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onForgot) { Text("Forgot password?", color = WarSaffron) }
        TextButton(onClick = onGoRegister) { Text("New here? Create an account", color = WarCream) }
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Color(0xFFFFAB91), fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    }
}

// -------------------------------------------------------- Forgot password

/** Two-step recovery: verify email, then verify the security answer. */
@Composable
fun ForgotPasswordScreen(
    onDone: () -> Unit, // password reset — return to sign-in
    onBack: () -> Unit,
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var step by remember { mutableIntStateOf(1) }
    var email by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val (busy, runAuth) = rememberAuthRunner { err ->
        error = err
        if (err == null) onDone()
    }

    AuthScaffold(
        title = if (step == 1) "Recover Password" else "Answer Your Question",
        subtitle = if (step == 1)
            "Enter the email registered on this device"
        else
            "A warrior remembers: ${Auth.securityQuestion(ctx) ?: "?"}",
    ) {
        if (step == 1) {
            OutlinedTextField(
                value = email, onValueChange = { email = it },
                label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val mail = email.trim().lowercase()
                    if (mail != Auth.accountEmail(ctx)) {
                        error = "That email does not match the account on this device."
                    } else {
                        error = null
                        step = 2
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = WarGold),
            ) { Text("Continue", color = WarInk, fontSize = 16.sp) }
        } else {
            OutlinedTextField(
                value = answer, onValueChange = { answer = it },
                label = { Text("Your answer") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = newPass, onValueChange = { newPass = it },
                label = { Text("New password (min 6 characters)") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { runAuth { Auth.resetPassword(ctx, email, answer, newPass) } },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = WarGold),
            ) { Text(if (busy) "Verifying…" else "Reset Password", color = WarInk, fontSize = 16.sp) }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onBack) { Text("Back to sign-in", color = WarCream) }
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Color(0xFFFFAB91), fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    }
}

// ------------------------------------------------------------------ shared

@Composable
private fun AuthScaffold(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(warBrush())
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🏹", fontSize = 48.sp)
        Text("KURUKSHETRA", color = WarGold, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, color = WarCream, fontSize = 13.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(title, color = WarSaffron, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0x33000000)),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(Modifier.padding(16.dp), content = content)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "One purchase — ₹299 — unlocks the whole 18-day war, forever.",
            color = WarCream, fontSize = 12.sp, textAlign = TextAlign.Center,
        )
    }
}
