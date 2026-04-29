package com.appfactory.cityapp.features.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import com.google.firebase.auth.PhoneMultiFactorGenerator
import com.google.firebase.auth.auth
import java.util.concurrent.TimeUnit

private fun Context.findActivity(): Activity {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    throw IllegalStateException("Activity not found")
}


@Composable
fun MfaScreen(navController: NavHostController) {
    var code by remember { mutableStateOf("") }
    val context = LocalContext.current
    val activity = context.findActivity()

    // Retrieve the resolver passed from LoginScreen
    val resolver = navController.previousBackStackEntry
        ?.savedStateHandle
        ?.get<MultiFactorResolver>("mfaResolver")
        ?: return

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val phoneInfo = resolver.hints.firstOrNull() as? PhoneMultiFactorInfo
        val phoneNumber = phoneInfo?.phoneNumber ?: "Unknown"
        Text("A verification code was sent to $phoneNumber")

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = code,
            onValueChange = { code = it },
            label = { Text("Code") },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            val phoneInfo = resolver.hints.firstOrNull() as? PhoneMultiFactorInfo ?: return@Button

            val options = PhoneAuthOptions.newBuilder()
                .setActivity(activity)
                .setMultiFactorSession(resolver.session)
                .setMultiFactorHint(phoneInfo)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                        val credential = PhoneAuthProvider.getCredential(verificationId, code)
                        val assertion = PhoneMultiFactorGenerator.getAssertion(credential)
                        resolver.resolveSignIn(assertion)
                            .addOnSuccessListener {
                                navController.navigate("main") { popUpTo("login") { inclusive = true } }
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                            }
                    }
                    override fun onVerificationCompleted(credential: PhoneAuthCredential) {}
                    override fun onVerificationFailed(e: FirebaseException) {
                        Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                    }
                })
                .build()

            PhoneAuthProvider.verifyPhoneNumber(options)
        }) {
            Text("Submit")
        }
    }
}
