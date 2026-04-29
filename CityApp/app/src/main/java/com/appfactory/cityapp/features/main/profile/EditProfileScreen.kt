package com.appfactory.cityapp.features.main.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.appfactory.cityapp.models.User
import com.appfactory.cityapp.repositories.UserFirebaseRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navHostController: NavHostController, user: User) {
    var id by remember { mutableStateOf(user.id) }
    var firstName by remember { mutableStateOf(user.firstName) }
    var lastName by remember { mutableStateOf(user.lastName) }
    var phone by remember { mutableStateOf(user.phone) }
    var isLoading by remember { mutableStateOf(false) }

    val currentUser = Firebase.auth.currentUser
    var email = currentUser?.email ?: ""
    val SoftBlue = Color(0xFF42A5F5)

    var context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) {data ->
            androidx.compose.material3.Snackbar(
                snackbarData = data,
                containerColor = Color(0xFF4CAF50), // green = success
                contentColor = Color.White
            )} }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(top = 12.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Actualizează datele personale folosind formularul de mai jos",
                color = Color.DarkGray,
                fontSize = 18.sp,      // slightly bigger than default
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("Prenume") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Nume") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))


            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Număr de telefon") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { },
                label = { Text("Adresă de email") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = false
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                scope.launch {  // <- This starts a coroutine
                    // 1. Update user

                    UserFirebaseRepository.updateUser(
                        User(
                            user.id,
                            firstName,
                            lastName,
                            phone
                        )
                    )

                    // 2. Show snackbar inside coroutine
                    val result = snackbarHostState.showSnackbar(
                        message = "Profilul a fost actualizat cu succes",
                        duration = SnackbarDuration.Short
                    )

                    // 3. Navigate back after snackbar
                    if (result == SnackbarResult.Dismissed || result == SnackbarResult.ActionPerformed) {
                        navHostController.popBackStack()
                    }
                }

            }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftBlue,
                    contentColor = Color.White
                )) {
                Text("Salvează modificările")
            }

        }
    }
}