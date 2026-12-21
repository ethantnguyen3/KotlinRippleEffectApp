package com.example.rippleeffect

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// shown after a login is created and before it's connected to the community.
// nothing is written to firestore until the email link is tapped.
@Composable
fun VerifyEmailScreen(email: String, onVerified: () -> Unit, onUseDifferentAccount: () -> Unit) {
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    // which message to show under the buttons, or null for none
    var messageRes by remember { mutableStateOf<Int?>(null) }
    var messageIsError by remember { mutableStateOf(false) }
    // seconds until "resend" can be tapped again, so the button can't be spammed
    var resendWait by remember { mutableIntStateOf(30) }

    LaunchedEffect(resendWait) {
        if (resendWait > 0) {
            delay(1000)
            resendWait -= 1
        }
    }

    Column(
        Modifier.fillMaxSize().background(AppColors.Background).statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Icon(Icons.Default.Email, null, tint = AppColors.Primary, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.verify_title), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.verify_body, email), fontSize = 15.sp, color = AppColors.TextSecondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.verify_spam_hint), fontSize = 13.sp, color = AppColors.TextSecondary, textAlign = TextAlign.Center)

        // "i've verified" re-checks with firebase
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                checking = true
                messageRes = null
                scope.launch {
                    val result = AuthRepository.refreshEmailVerified()
                    checking = false
                    result.onSuccess { verified ->
                        if (verified) onVerified()
                        else { messageRes = R.string.verify_not_yet; messageIsError = true }
                    }.onFailure { messageRes = R.string.login_error_network; messageIsError = true }
                }
            },
            enabled = !checking,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
            shape = RoundedCornerShape(8.dp)
        ) {
            if (checking) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            } else {
                Text(stringResource(R.string.verify_done_button), fontWeight = FontWeight.SemiBold)
            }
        }

        // resend, with a countdown between tries
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                resendWait = 30
                messageRes = null
                scope.launch {
                    AuthRepository.resendVerificationEmail()
                        .onSuccess { messageRes = R.string.verify_resent; messageIsError = false }
                        .onFailure { messageRes = R.string.login_error_generic; messageIsError = true }
                }
            },
            enabled = resendWait == 0,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                if (resendWait > 0) stringResource(R.string.verify_resend_wait, resendWait)
                else stringResource(R.string.verify_resend)
            )
        }

        messageRes?.let {
            Spacer(Modifier.height(12.dp))
            Text(stringResource(it), color = if (messageIsError) AppColors.ErrorRed else AppColors.SuccessGreen, fontSize = 13.sp, textAlign = TextAlign.Center)
        }

        // typo in the email? sign out and start over
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onUseDifferentAccount) {
            Text(stringResource(R.string.verify_different_account))
        }
    }
}
