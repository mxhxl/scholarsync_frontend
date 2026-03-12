package com.scholarsync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.os.Handler
import android.os.Looper
import com.scholarsync.api.PaperSummaryApi
import com.scholarsync.api.PaperSummaryApiImpl
import com.scholarsync.api.SummaryResponse
import com.scholarsync.data.SessionManager
import com.scholarsync.ui.theme.*

@Composable
fun PaperDetailsScreen(
    paperId: String,
    onBack: () -> Unit,
    onNavigateToAlerts: () -> Unit = {},
    paperTitle: String? = null,
    paperAuthor: String? = null
) {
    val context = LocalContext.current
    val sessionManager = remember(context) { SessionManager(context) }
    val summaryApi: PaperSummaryApi = remember { PaperSummaryApiImpl() }

    val displayTitle = paperTitle?.ifBlank { null } ?: "Attention is All You Need: Scaling Transformers to Infinite Context Windows"
    val displayAuthor = paperAuthor?.ifBlank { null } ?: "Ashish Vaswani, et al."

    var summary by remember { mutableStateOf<SummaryResponse?>(null) }
    var summaryLoading by remember { mutableStateOf(false) }
    var summaryError by remember { mutableStateOf<String?>(null) }

    val isBookmarked = BookmarkStore.isBookmarked(paperId)

    fun loadSummary() {
        summaryError = null
        summaryLoading = true
        val baseUrl = sessionManager.getApiBaseUrl()
        val apiKey = sessionManager.getApiKey()
        summaryApi.fetchSummary(paperId, baseUrl, apiKey) { result ->
            Handler(Looper.getMainLooper()).post {
                summaryLoading = false
                result.fold(
                    onSuccess = { summary = it },
                    onFailure = { summaryError = it.message ?: "Failed to load summary" }
                )
            }
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .drawBehind {
                        drawLine(
                            color = Gray100,
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1f
                        )
                    }
            ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 24.dp)
                    .padding(top = 6.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = Primary)
                }
                Row {
                    IconButton(
                        onClick = {
                            BookmarkStore.toggle(paperId, displayTitle, displayAuthor)
                        }
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.Bookmark,
                            contentDescription = "Bookmark",
                            tint = Primary
                        )
                    }
                    IconButton(onClick = onNavigateToAlerts) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = Primary)
                    }
                }
            }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Divider(color = Gray100)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { loadSummary() },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = ButtonDefaults.outlinedButtonBorder.copy(width = 2.dp),
                        enabled = !summaryLoading
                    ) {
                        if (summaryLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Primary
                            )
                        } else {
                            Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (summaryLoading) "Loading…" else "AI Summary",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Button(
                        onClick = { /* TODO: open or download PDF */ },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open PDF", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                // Category tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Primary.copy(alpha = 0.05f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "COMPUTER SCIENCE • LLMS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Primary,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title
                Text(
                    text = displayTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Primary,
                    lineHeight = 28.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Author and date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayAuthor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Gray700
                    )
                    Text(" • ", fontSize = 14.sp, color = Gray500)
                    Text("Dec 2023", fontSize = 14.sp, color = Gray500)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Stats cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatInfoCard(
                        icon = Icons.Default.FormatQuote,
                        label = "Citations",
                        value = "1.2k",
                        modifier = Modifier.weight(1f)
                    )
                    StatInfoCard(
                        icon = Icons.Default.QueryStats,
                        label = "Impact",
                        value = "High",
                        modifier = Modifier.weight(1f)
                    )
                    StatInfoCard(
                        icon = Icons.Default.Speed,
                        label = "Reading",
                        value = "12m",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Summary section (static fallback or API result)
                SectionHeader(title = if (summary != null) "AI Summary" else "Executive Summary")

                Spacer(modifier = Modifier.height(12.dp))

                when {
                    summaryError != null -> Text(
                        text = summaryError!!,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.error,
                        lineHeight = 22.sp
                    )
                    summary != null -> {
                        val s = summary!!
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (s.purpose.isNotBlank()) {
                                Text("Purpose", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Primary)
                                Text(s.purpose, fontSize = 15.sp, color = Gray600, lineHeight = 24.sp)
                            }
                            if (s.methodology.isNotBlank()) {
                                Text("Methodology", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Primary)
                                Text(s.methodology, fontSize = 15.sp, color = Gray600, lineHeight = 24.sp)
                            }
                            if (s.keyResults.isNotBlank()) {
                                Text("Key results", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Primary)
                                Text(s.keyResults, fontSize = 15.sp, color = Gray600, lineHeight = 24.sp)
                            }
                            if (s.limitations.isNotBlank()) {
                                Text("Limitations", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Primary)
                                Text(s.limitations, fontSize = 15.sp, color = Gray600, lineHeight = 24.sp)
                            }
                            if (s.relevance.isNotBlank()) {
                                Text("Relevance", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Primary)
                                Text(s.relevance, fontSize = 15.sp, color = Gray600, lineHeight = 24.sp)
                            }
                        }
                    }
                    else -> Text(
                        text = "This paper proposes a novel architecture that allows Transformer models to process sequences of arbitrary length without the quadratic memory overhead. By implementing a sliding window attention mechanism coupled with dynamic key-value compression, the authors demonstrate 10x throughput improvements.",
                        fontSize = 15.sp,
                        color = Gray600,
                        lineHeight = 24.sp
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun StatInfoCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Primary.copy(alpha = 0.03f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Primary,
            letterSpacing = 0.5.sp
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Gray800
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(12.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Primary)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title.uppercase(),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Primary,
            letterSpacing = 0.5.sp
        )
    }
}

