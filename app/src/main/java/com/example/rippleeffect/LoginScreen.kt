package com.example.rippleeffect

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// countries communities can sign up from
enum class Country(@StringRes val nameRes: Int) {
    KENYA(R.string.country_kenya),
    TANZANIA(R.string.country_tanzania),
    GUATEMALA(R.string.country_guatemala),
    HONDURAS(R.string.country_honduras),
    ECUADOR(R.string.country_ecuador)
}

// doc steps 1-5: the first screen. company code, community name, country, then
// the app checks the community is pre-registered under that company.
@Composable
fun LoginScreen(onVerified: (Community) -> Unit, onNotFound: () -> Unit) {
    val scope = rememberCoroutineScope()
    var companyCode by remember { mutableStateOf("") }
    var communityName by remember { mutableStateOf("") }
    var country by remember { mutableStateOf<Country?>(null) }
    var countryMenuOpen by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var networkError by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }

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
        Text(stringResource(R.string.login_welcome), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
        Text(stringResource(R.string.login_subtitle), fontSize = 14.sp, color = AppColors.TextSecondary)

        // company code
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.login_company_code), fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = companyCode,
            onValueChange = { companyCode = it; showError = false; networkError = false },
            placeholder = { Text(stringResource(R.string.login_company_code_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text(stringResource(R.string.login_company_code_help), fontSize = 12.sp, color = AppColors.TextSecondary)

        // community name
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.login_community_name), fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = communityName,
            onValueChange = { communityName = it; showError = false; networkError = false },
            placeholder = { Text(stringResource(R.string.login_community_name_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // country dropdown is similar to the language dropdown box
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.login_country), fontWeight = FontWeight.Medium)
        Box(Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { countryMenuOpen = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    country?.let { stringResource(it.nameRes) } ?: stringResource(R.string.login_country_hint),
                    modifier = Modifier.weight(1f),
                    color = if (country == null) AppColors.TextSecondary else AppColors.TextPrimary
                )
                Icon(Icons.Default.ArrowDropDown, null)
            }
            DropdownMenu(expanded = countryMenuOpen, onDismissRequest = { countryMenuOpen = false }) {
                Country.entries.forEach { c ->
                    DropdownMenuItem(
                        text = { Text(stringResource(c.nameRes)) },
                        onClick = { country = c; showError = false; networkError = false; countryMenuOpen = false }
                    )
                }
            }
        }

        if (showError) {
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.login_error_missing), color = AppColors.ErrorRed, fontSize = 13.sp)
        }
        if (networkError) {
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.login_error_network), color = AppColors.ErrorRed, fontSize = 13.sp)
        }

        // continue
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                val chosen = country
                if (companyCode.isBlank() || communityName.isBlank() || chosen == null) {
                    showError = true
                } else {
                    // doc step 5: check the community is registered under this company
                    loading = true
                    scope.launch {
                        val result = CommunityRepository.find(companyCode, communityName, chosen)
                        loading = false
                        result.onSuccess { found -> if (found != null) onVerified(found) else onNotFound() }
                            .onFailure { networkError = true }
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
                Text(stringResource(R.string.login_continue), fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.login_need_help), fontSize = 13.sp, color = AppColors.TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.login_footer), fontSize = 12.sp, color = AppColors.TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

// doc step 5 "if not, display an error screen that tells them to contact their organization administrator"
@Composable
fun CommunityNotFoundScreen(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(AppColors.Background).statusBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Error, null, tint = AppColors.ErrorRed, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.not_found_title), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.not_found_body), fontSize = 15.sp, color = AppColors.TextSecondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
            shape = RoundedCornerShape(8.dp)
        ) { Text(stringResource(R.string.back), fontWeight = FontWeight.SemiBold) }
    }
}
