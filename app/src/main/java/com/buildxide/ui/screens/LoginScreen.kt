package com.buildxide.ui.screens

import android.app.Activity
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.buildxide.ui.theme.AccentBlue
import com.buildxide.ui.theme.AccentGreen
import com.buildxide.ui.theme.BackgroundPrimary
import com.buildxide.ui.theme.BackgroundSecondary
import com.buildxide.ui.theme.TextPrimary
import com.buildxide.ui.theme.TextSecondary
import com.buildxide.ui.viewmodel.AuthViewModel
import net.openid.appauth.*

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val authState by viewModel.authState.collectAsState()
    val context = LocalContext.current
    var showTokenDialog by remember { mutableStateOf(false) }

    LaunchedEffect(authState.isLoggedIn) {
        if (authState.isLoggedIn) {
            onNavigateToHome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // App Icon/Logo placeholder
            Surface(
                modifier = Modifier.size(120.dp),
                shape = RoundedCornerShape(24.dp),
                color = BackgroundSecondary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Bx",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Buildx IDE",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Build Android Apps on Your Phone",
                fontSize = 16.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // GitHub Login Button
            Button(
                onClick = {
                    // Launch OAuth flow
                    launchOAuthFlow(context) { token ->
                        if (token != null) {
                            viewModel.saveToken(token)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BackgroundSecondary,
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Continue with GitHub",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "or",
                color = TextSecondary,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // PAT Login Button
            OutlinedButton(
                onClick = { showTokenDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Use Personal Access Token",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (authState.isLoading) {
                Spacer(modifier = Modifier.height(24.dp))
                CircularProgressIndicator(
                    color = AccentBlue,
                    modifier = Modifier.size(32.dp)
                )
            }

            if (authState.error != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = authState.error!!,
                    color = Color(0xFFF85149),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showTokenDialog) {
        TokenDialog(
            onDismiss = { showTokenDialog = false },
            onTokenSubmit = { token ->
                viewModel.saveToken(token)
                showTokenDialog = false
            }
        )
    }
}

private fun launchOAuthFlow(context: android.content.Context, onTokenReceived: (String?) -> Unit) {
    val clientId = "Ov23liGTP0B4D0GnT2Hx" // Buildx IDE OAuth App
    val redirectUri = Uri.parse("buildxide://oauth/callback")

    val serviceConfig = AuthorizationServiceConfiguration(
        Uri.parse("https://github.com/login/oauth/authorize"),
        Uri.parse("https://github.com/login/oauth/access_token")
    )

    val scopes = listOf("repo", "workflow")
    val builder = AuthorizationRequest.Builder(
        serviceConfig,
        clientId,
        ResponseTypeValues.CODE,
        redirectUri
    )
    builder.setScopes(scopes)

    val request = builder.build()

    val customTabsIntent = CustomTabsIntent.Builder().build()
    val authorizationIntent = request.getAuthorizationIntent(customTabsIntent)

    if (context is Activity) {
        context.startActivity(authorizationIntent)
    }
}

@Composable
private fun TokenDialog(
    onDismiss: () -> Unit,
    onTokenSubmit: (String) -> Unit
) {
    var token by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = BackgroundSecondary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Enter Personal Access Token",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Generate a token at github.com/settings/tokens with 'repo' and 'workflow' scopes",
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Token") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = Color(0xFF30363D)
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { onTokenSubmit(token) },
                        enabled = token.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGreen
                        )
                    ) {
                        Text("Connect")
                    }
                }
            }
        }
    }
}
