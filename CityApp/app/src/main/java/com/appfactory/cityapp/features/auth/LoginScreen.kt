package com.appfactory.cityapp.features.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import com.google.firebase.auth.PhoneMultiFactorGenerator
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/* ================= ACTIVITY HELPER (FIXES CRASH) ================= */

private fun Context.findActivity(): Activity {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    throw IllegalStateException("Activity not found")
}

/* ================= LOGIN SCREEN ================= */

@Composable
fun LoginScreen(navController: NavHostController) {
    val SoftBlue = Color(0xFF42A5F5)
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var forgotPasswordDialogBox by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val activity = context.findActivity() // ✅ SAFE

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Red SnackbarHost
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) { snackbarData ->
            Snackbar(
                containerColor = Color.Red,
                contentColor = Color.White
            ) {
                Text(
                    text = snackbarData.visuals.message,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Text(
                "Autentificare",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Parolă") },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if (passwordVisible)
                        Icons.Default.Visibility
                    else
                        Icons.Default.VisibilityOff

                    IconButton(onClick = {
                        passwordVisible = !passwordVisible
                    }) {
                        Icon(
                            imageVector = image,
                            contentDescription = if (passwordVisible) "Ascunde parola" else "Arată parola"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (
                        email.isBlank() ||
                        password.isBlank()
                    ) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Te rugăm să completezi toate câmpurile")
                        }
                        return@Button
                    }
                    Firebase.auth
                        .signInWithEmailAndPassword(email, password)
                        .addOnSuccessListener {
                            Toast.makeText(
                                context,
                                "Autentificare reușită",
                                Toast.LENGTH_SHORT
                            ).show()
                            navController.navigate("main") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                        .addOnFailureListener { e ->
                            if (e is FirebaseAuthMultiFactorException) {
                                startMfa(
                                    e,
                                    navController
                                )  // ✅ Remove 'activity'
                            } else {
                                val mesaj = when (e) {
                                    is FirebaseAuthInvalidUserException -> "Utilizatorul nu există."
                                    is FirebaseAuthInvalidCredentialsException -> "Email sau parolă incorecte."
                                    is FirebaseAuthRecentLoginRequiredException -> "Trebuie să te reconectezi pentru a continua."
                                    else -> "A apărut o eroare: ${e.localizedMessage}"
                                }


                                scope.launch {
                                    snackbarHostState.showSnackbar(mesaj)
                                }
                            }
                        }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftBlue,
                    contentColor = Color.White
                )
            ) {
                Text("Conectare")
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = { forgotPasswordDialogBox = true }) {
                Text("Ai uitat parola?")
            }

            if (forgotPasswordDialogBox) {
                var resetEmail by remember { mutableStateOf("") }

                AlertDialog(
                    title = { Text("Recuperare parolă") },
                    text = {
                        OutlinedTextField(
                            value = resetEmail,
                            onValueChange = { resetEmail = it },
                            label = { Text("Adresă de email") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            Firebase.auth.sendPasswordResetEmail(resetEmail)
                            forgotPasswordDialogBox = false
                        }) {
                            Text("Trimite")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            forgotPasswordDialogBox = false
                        }) {
                            Text("Anulează")
                        }
                    },
                    onDismissRequest = { forgotPasswordDialogBox = false }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = {
                navController.navigate("signup") {
                    popUpTo("login") { inclusive = true }
                }
            }) {
                Text("Nu ai un cont? Creează unul")
            }
        }
    }
}

/* ================= MFA HARD-CODED TEST FLOW ================= */

private fun startMfa(
    e: FirebaseAuthMultiFactorException,
    navController: NavHostController
) {
    val resolver = e.resolver
    val phoneInfo =
        resolver.hints.firstOrNull() as? PhoneMultiFactorInfo ?: return

    navController.currentBackStackEntry?.savedStateHandle?.set(
        "mfaResolver",
        resolver
    )
    navController.navigate("mfa")
}