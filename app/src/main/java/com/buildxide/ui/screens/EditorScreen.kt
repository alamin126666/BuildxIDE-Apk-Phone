package com.buildxide.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.buildxide.ui.theme.*
import com.buildxide.ui.viewmodel.EditorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    owner: String,
    repo: String,
    branch: String,
    initialFilePath: String,
    onNavigateBack: () -> Unit,
    onNavigateToBuild: (runId: String) -> Unit,
    viewModel: EditorViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showSaveDialog by remember { mutableStateOf(false) }

    LaunchedEffect(owner, repo, branch, initialFilePath) {
        viewModel.loadFile(owner, repo, branch, initialFilePath)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "$owner/$repo",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = initialFilePath.substringAfterLast("/")
                                .ifEmpty { "New File" },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSaveDialog = true },
                        enabled = state.isModified
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = "Save",
                            tint = if (state.isModified) AccentGreen else TextSecondary
                        )
                    }
                    IconButton(onClick = { /* TODO: Trigger build */ }) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = "Build",
                            tint = AccentBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundPrimary,
                    titleContentColor = TextPrimary
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AccentBlue)
                }
            } else {
                // Code Editor placeholder
                // In production, integrate with Sora Editor here
                TextField(
                    value = state.fileContent,
                    onValueChange = viewModel::updateContent,
                    modifier = Modifier
                        .fillMaxSize()
                        .fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = BackgroundPrimary,
                        unfocusedContainerColor = BackgroundPrimary,
                        focusedIndicatorColor = AccentBlue,
                        unfocusedIndicatorColor = Border,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    minLines = 20,
                    maxLines = Int.MAX_VALUE,
                    textStyle = LocalTextStyle.current.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontSize = 13.sp
                    )
                )
            }

            // Error/Snackbar
            state.error?.let { error ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    containerColor = AccentRed,
                    contentColor = TextPrimary
                ) {
                    Text(error)
                }
                LaunchedEffect(Unit) {
                    viewModel.clearMessages()
                }
            }
        }
    }

    if (showSaveDialog) {
        SaveDialog(
            onDismiss = { showSaveDialog = false },
            onSave = { message ->
                viewModel.saveFile(message)
                showSaveDialog = false
            }
        )
    }
}

@Composable
private fun SaveDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var commitMessage by remember { mutableStateOf("Update file") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Changes") },
        text = {
            Column {
                Text("Enter commit message:")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = commitMessage,
                    onValueChange = { commitMessage = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(commitMessage) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}
