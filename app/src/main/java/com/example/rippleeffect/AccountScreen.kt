package com.example.rippleeffect

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.launch

// turns a Firebase error into a message the user can read (in their language)
@StringRes
private fun authErrorMessage(e: Throwable): Int = when (e) {
    is FirebaseAuthWeakPasswordException -> R.string.login_error_password_short
    is FirebaseAuthUserCollisionException -> R.string.login_error_email_in_use
    is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException -> R.string.login_error_wrong_credentials
    is FirebaseNetworkException -> R.string.login_error_network
    else -> R.string.login_error_generic
}

// doc important note: after the community is verified, it creates its own login.
// shows which community it's joining so they know the codes worked.
@Composable
fun AccountScreen(community: Community, onSignedIn: () -> Unit, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    // true = new community creating an account, false = returning user signing in
    var isCreating by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    // which error to show, or null for none
    var errorRes by remember { mutableStateOf<Int?>(null) }
    var loading by remember { mutableStateOf(false) }
    val countryName = Country.entries.firstOrNull { it.name == community.country }?.let { stringResource(it.nameRes) } ?: community.country

    Column(
        Modifier.fillMaxSize().background(AppColors.Background).statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        // header card
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(AppColors.Primary).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.ripple_logo),
                contentDescription = stringResource(R.string.logo_content_description),
                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)).background(Color.White).padding(8.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.app_name), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.login_accounting), color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.login_tagline), color = Color.White, fontSize = 14.sp, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(24.dp))
        Text(stringResource(if (isCreating) R.string.account_title_create else R.string.account_title_sign_in), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)

        // which community this login will be connected to
        Spacer(Modifier.height(8.dp))
        Card(colors = CardDefaults.cardColors(containerColor = AppColors.CardBackground), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text(community.communityName, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
                Text(if (community.orgName.isBlank()) countryName else "$countryName · ${community.orgName}", fontSize = 13.sp, color = AppColors.TextSecondary)
            }
        }

        // email
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.login_email), fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; errorRes = null },
            placeholder = { Text(stringResource(R.string.login_email_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        // password (dots instead of letters)
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.login_password), fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorRes = null },
            placeholder = { Text(stringResource(R.string.login_password_hint)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        errorRes?.let {
            Spacer(Modifier.height(8.dp))
            Text(stringResource(it), color = AppColors.ErrorRed, fontSize = 13.sp)
        }

        // continue
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                val trimmedEmail = email.trim()
                // check the form first so we don't bother Firebase with obvious mistakes
                errorRes = when {
                    !android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> R.string.login_error_email
                    password.length < 6 -> R.string.login_error_password_short
                    else -> null
                }
                if (errorRes == null) {
                    loading = true
                    scope.launch {
                        val result = if (isCreating) AuthRepository.signUp(trimmedEmail, password)
                                     else AuthRepository.signIn(trimmedEmail, password)
                        loading = false
                        result.onSuccess { onSignedIn() }
                            .onFailure { errorRes = authErrorMessage(it) }
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
            shape = RoundedCornerShape(8.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            } else {
                Text(stringResource(if (isCreating) R.string.account_create_button else R.string.login_sign_in), fontWeight = FontWeight.SemiBold)
            }
        }

        // switch between creating an account and signing in
        TextButton(
            onClick = { isCreating = !isCreating; errorRes = null },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(stringResource(if (isCreating) R.string.login_switch_to_sign_in else R.string.login_switch_to_create))
        }

        // wrong community? go back to the first screen
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(stringResource(R.string.back))
        }

        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.login_need_help), fontSize = 13.sp, color = AppColors.TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.login_footer), fontSize = 12.sp, color = AppColors.TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}
