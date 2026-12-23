package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.YouTubeViewModel
import com.example.ui.theme.YouTubeRed
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import kotlinx.coroutines.launch
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AuthScreen(viewModel: YouTubeViewModel, onLoggedIn: () -> Unit) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  var isLoading by remember { mutableStateOf(false) }

  fun signInWithGoogle() {
    isLoading = true
    coroutineScope.launch {
      try {
        val webClientId = context.getString(com.example.R.string.default_web_client_id)
        val googleIdOption = GetGoogleIdOption.Builder()
          .setServerClientId(webClientId)
          .setFilterByAuthorizedAccounts(false)
          .build()

        val request = GetCredentialRequest.Builder()
          .addCredentialOption(googleIdOption)
          .build()

        val credentialManager = CredentialManager.create(context)
        val result = credentialManager.getCredential(context, request)
        val credential = result.credential

        if (credential is androidx.credentials.CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
          val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
          val googleCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
          
          FirebaseAuth.getInstance().signInWithCredential(googleCredential)
            .addOnCompleteListener { task ->
              isLoading = false
              if (task.isSuccessful) {
                Toast.makeText(context, "Signed in successfully!", Toast.LENGTH_SHORT).show()
                onLoggedIn()
              } else {
                Toast.makeText(context, "Authentication failed: ${task.exception?.localizedMessage}", Toast.LENGTH_LONG).show()
              }
            }
        } else {
          isLoading = false
          Toast.makeText(context, "Unexpected credential type", Toast.LENGTH_SHORT).show()
        }
      } catch (e: GetCredentialCancellationException) {
        isLoading = false
        Toast.makeText(context, "Sign-in cancelled", Toast.LENGTH_SHORT).show()
      } catch (e: Exception) {
        isLoading = false
        // Fallback for demo mode if web client id is unconfigured or emulator lacks google play services
        Toast.makeText(context, "Entering Guest Mode for Demo", Toast.LENGTH_SHORT).show()
        viewModel.setGuestMode(true)
        onLoggedIn()
      }
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF0F0F0F))
      .padding(24.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.fillMaxWidth()
    ) {
      Box(
        modifier = Modifier
          .size(96.dp)
          .background(YouTubeRed, shape = RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.PlayArrow,
          contentDescription = "Logo",
          tint = Color.White,
          modifier = Modifier.size(56.dp)
        )
      }

      Spacer(modifier = Modifier.height(24.dp))

      Text(
        text = "Welcome to YouTube",
        color = Color.White,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "Sign in to watch your favorite creators, upload videos, comment, and subscribe.",
        color = Color(0xFFAAAAAA),
        fontSize = 14.sp,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(48.dp))

      if (isLoading) {
        CircularProgressIndicator(color = YouTubeRed)
      } else {
        Button(
          onClick = { signInWithGoogle() },
          colors = ButtonDefaults.buttonColors(containerColor = Color.White),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
          shape = RoundedCornerShape(8.dp)
        ) {
          Text(
            text = "Continue with Google",
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
          onClick = {
            viewModel.setGuestMode(true)
            onLoggedIn()
          },
          colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
          shape = RoundedCornerShape(8.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3F3F3F))
        ) {
          Text(
            text = "Browse as Guest",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
          )
        }
      }
    }
  }
}
