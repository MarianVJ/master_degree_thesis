//package com.appfactory.cityapp.features.auth
//
//import android.app.Activity
//import android.util.Log
//import android.widget.Toast
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.unit.dp
//import androidx.navigation.NavController
//import com.google.firebase.FirebaseException
//import com.google.firebase.auth.*
//import java.util.concurrent.TimeUnit
//
//@Composable
//fun OTPScreen(navController: NavController) {
//    val context = LocalContext.current
//    val activity = context as? Activity
//
//    // This key ensures we always get the LATEST resolver when the screen appears
//    val initialResolver = remember(Unit) { MfaResolverHolder.resolver }
//
//    var otp by remember { mutableStateOf("") }
//    var verificationId by remember { mutableStateOf<String?>(null) }
//    var isLoading by remember { mutableStateOf(false) }
//
//    val phoneHint = remember(initialResolver) {
//        initialResolver?.hints?.firstOrNull() as? PhoneMultiFactorInfo
//    }
//
//    // This effect handles sending the OTP code via Firebase
//    LaunchedEffect(initialResolver, phoneHint, activity) {
//        // Only run if all required objects are present
//        if (initialResolver != null && phoneHint != null && activity != null) {
//            val options = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
//                .setPhoneNumber(phoneHint.phoneNumber!!)
//                .setTimeout(60L, TimeUnit.SECONDS)
//                .setActivity(activity)
//                .setMultiFactorSession(initialResolver.session)
//                .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
//
//                    override fun onVerificationCompleted(credential: PhoneAuthCredential) {
//                        // This callback is for auto-retrieval, which might happen on some devices
//                        val currentResolver = MfaResolverHolder.resolver ?: return
//                        val assertion = PhoneMultiFactorGenerator.getAssertion(credential)
//                        currentResolver.resolveSignIn(assertion).addOnCompleteListener { task ->
//                            try {
//                                if (task.isSuccessful) {
//                                    navController.navigate("home") {
//                                        popUpTo("login") { inclusive = true }
//                                    }
//                                } else {
//                                    Toast.makeText(context, task.exception?.localizedMessage ?: "MFA failed.", Toast.LENGTH_SHORT).show()
//                                }
//                            } catch (e: Exception) {
//                                Log.e("MFA_OTP_ERROR", "Navigation failed on verification completion.", e)
//                            } finally {
//                                // CRITICAL: Clean up the resolver to prevent leaks and state issues
//                                MfaResolverHolder.resolver = null
//                            }
//                        }
//                    }
//
//                    override fun onVerificationFailed(e: FirebaseException) {
//                        Toast.makeText(context, e.localizedMessage ?: "Verification failed.", Toast.LENGTH_SHORT).show()
//                        MfaResolverHolder.resolver = null // Cleanup on failure
//                    }
//
//                    override fun onCodeSent(verId: String, token: PhoneAuthProvider.ForceResendingToken) {
//                        // This is the normal flow: code was sent, and we store the verificationId
//                        verificationId = verId
//                        Toast.makeText(context, "OTP sent.", Toast.LENGTH_SHORT).show()
//                    }
//                }).build()
//            PhoneAuthProvider.verifyPhoneNumber(options)
//        }
//    }
//
//    // --- UI Layout ---
//    Column(
//        modifier = Modifier.fillMaxSize().padding(16.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ) {
//        // Show an error/invalid state view if the resolver isn't set up correctly
//        if (initialResolver == null || phoneHint == null || activity == null) {
//            Text("MFA process is not available. Please go back.")
//            Spacer(modifier = Modifier.height(8.dp))
//            Button(onClick = {
//                MfaResolverHolder.resolver = null // Clean up just in case
//                navController.popBackStack()
//            }) {
//                Text("Go Back")
//            }
//        } else {
//            // This is the main UI shown when everything is ready for OTP input
//            Text("Enter OTP", style = MaterialTheme.typography.headlineMedium)
//            Spacer(modifier = Modifier.height(16.dp))
//
//            OutlinedTextField(
//                value = otp,
//                onValueChange = { if (it.length <= 6) otp = it },
//                label = { Text("6-Digit Code") },
//                singleLine = true,
//                modifier = Modifier.fillMaxWidth()
//            )
//            Spacer(modifier = Modifier.height(24.dp))
//
//            Button(
//                onClick = {
//                    val currentResolver = MfaResolverHolder.resolver
//                    if (otp.length != 6 || verificationId == null || currentResolver == null) {
//                        Toast.makeText(context, "Please enter a valid 6-digit OTP.", Toast.LENGTH_SHORT).show()
//                        return@Button
//                    }
//
//                    isLoading = true
//                    val credential = PhoneAuthProvider.getCredential(verificationId!!, otp)
//                    val assertion = PhoneMultiFactorGenerator.getAssertion(credential)
//
//                    currentResolver.resolveSignIn(assertion).addOnCompleteListener { task ->
//                        try {
//                            isLoading = false
//                            if (task.isSuccessful) {
//                                navController.navigate("home") {
//                                    popUpTo("login") { inclusive = true }
//                                }
//                            } else {
//                                Toast.makeText(context, task.exception?.localizedMessage ?: "MFA failed.", Toast.LENGTH_SHORT).show()
//                            }
//                        } catch (e: Exception) {
//                            Log.e("MFA_OTP_ERROR", "Navigation failed on manual verification.", e)
//                        } finally {
//                            // CRITICAL: Always clean up the resolver after the flow is finished
//                            MfaResolverHolder.resolver = null
//                        }
//                    }
//                },
//                // The button is only enabled when not loading and after the OTP has been sent
//                enabled = !isLoading && verificationId != null
//            ) {
//                Text(if (isLoading) "Verifying..." else "Verify OTP")
//            }
//        }
//    }
//}
