package com.buildxide.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.buildxide.ui.theme.*
import com.buildxide.ui.viewmodel.BuildViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuildScreen(
    owner: String,
    repo: String,
    runId: String,
    onNavigateBack: () -> Unit,
    viewModel: BuildViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var isRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(owner, repo) {
        viewModel.loadWorkflowRuns(owner, repo)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Build Status",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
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
                        onClick = {
                            isRefreshing = true
                            viewModel.loadWorkflowRuns(owner, repo)
                            isRefreshing = false
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = TextPrimary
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Build Status Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = BackgroundSecondary
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Build #${runId.takeLast(8)}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = viewModel.getBuildStatusText(),
                                fontSize = 14.sp,
                                color = getStatusColor(state.status, state.conclusion)
                            )
                        }

                        // Status Indicator
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (state.status == "in_progress" || state.status == "queued") {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(40.dp),
                                    color = AccentBlue,
                                    strokeWidth = 3.dp
                                )
                            } else {
                                Icon(
                                    imageVector = getStatusIcon(state.status, state.conclusion),
                                    contentDescription = null,
                                    tint = getStatusColor(state.status, state.conclusion),
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Build Info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        InfoChip(
                            icon = Icons.Default.Branch,
                            label = state.currentBuild?.headBranch ?: "main"
                        )
                        InfoChip(
                            icon = Icons.Default.Commit,
                            label = state.currentBuild?.headSha?.take(7) ?: "N/A"
                        )
                        InfoChip(
                            icon = Icons.Default.Timeline,
                            label = state.currentBuild?.event ?: "workflow_dispatch"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Actions
            Text(
                text = "Actions",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Download APK Button
            if (state.apkUrl != null) {
                Button(
                    onClick = { /* TODO: Download APK */ },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGreen
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Download APK")
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // View Logs Button
            OutlinedButton(
                onClick = { /* TODO: Show logs */ },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Build Logs")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Build Log Preview
            Text(
                text = "Build Log",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                shape = RoundedCornerShape(12.dp),
                color = BackgroundPrimary
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    if (state.isLoading) {
                        Text(
                            text = "Loading logs...",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    } else {
                        Text(
                            text = buildLogPlaceholder(),
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = BackgroundTertiary
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

private fun getStatusIcon(status: String, conclusion: String?): androidx.compose.ui.graphics.vector.ImageVector {
    return when {
        status == "queued" -> Icons.Default.Schedule
        status == "in_progress" -> Icons.Default.Timeline
        conclusion == "success" -> Icons.Default.CheckCircle
        conclusion == "failure" -> Icons.Default.Error
        conclusion == "cancelled" -> Icons.Default.Cancel
        else -> Icons.Default.Help
    }
}

private fun getStatusColor(status: String, conclusion: String?): Color {
    return when {
        status == "queued" -> AccentYellow
        status == "in_progress" -> AccentBlue
        conclusion == "success" -> AccentGreen
        conclusion == "failure" -> AccentRed
        conclusion == "cancelled" -> TextSecondary
        else -> TextSecondary
    }
}

private fun buildLogPlaceholder(): String {
    return "[2024-01-15T10:30:00.000Z] Starting build...\n" +
            "[2024-01-15T10:30:01.000Z] Checking out repository...\n" +
            "[2024-01-15T10:30:05.000Z] Setting up Gradle...\n" +
            "[2024-01-15T10:30:10.000Z] Running ./gradlew assembleDebug...\n" +
            "[2024-01-15T10:30:15.000Z] > Task :app:compileDebugKotlin\n" +
            "[2024-01-15T10:30:30.000Z] > Task :app:compileDebugJavaWithJavac\n" +
            "[2024-01-15T10:30:45.000Z] > Task :app:mergeDebugAssets\n" +
            "[2024-01-15T10:31:00.000Z] > Task :app:packageDebug\n" +
            "[2024-01-15T10:31:05.000Z] Build completed successfully!"
}
