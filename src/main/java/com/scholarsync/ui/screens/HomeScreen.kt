package com.scholarsync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scholarsync.data.SessionManager
import com.scholarsync.navigation.NavRoutes
import com.scholarsync.ui.screens.BookmarkStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.scholarsync.ui.components.*
import com.scholarsync.ui.theme.*

data class PaperItem(
    val id: String,
    val title: String,
    val description: String,
    val source: String,
    val sourceColor: Color
)

@Composable
fun HomeScreen(
    onPaperClick: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val sessionManager = remember(context) { SessionManager(context) }
    val displayName = sessionManager.getDisplayName() ?: "Researcher"
    val todayDate = remember { SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date()) }

    var selectedCategory by remember { mutableStateOf("All Topics") }
    val categories = listOf("All Topics", "Machine Learning", "Quantum Computing", "NLP", "Robotics")

    val papers = listOf(
        PaperItem(
            id = "1",
            title = "Scalable Transformers for Long-Context Scientific Reasoning",
            description = "A novel architecture that enables processing of extremely long sequences without quadratic complexity overhead...",
            source = "arXiv:2403.1234",
            sourceColor = AccentTeal
        ),
        PaperItem(
            id = "2",
            title = "Neural Signal Processing for Real-time Brain-Computer Interfaces",
            description = "Investigating the latency-accuracy trade-offs in modern BCI systems using sparse coding techniques...",
            source = "Nature Intelligence",
            sourceColor = AccentGold
        ),
        PaperItem(
            id = "3",
            title = "Diffusion Models for Synthetic Medical Imaging Generation",
            description = "Synthesizing high-fidelity MRIs to augment rare disease datasets while preserving anatomical consistency...",
            source = "NeurIPS 2024",
            sourceColor = Primary
        )
    )

    Scaffold(
        bottomBar = {
            BottomNavBar(
                currentRoute = NavRoutes.Home.route,
                onNavigate = onNavigate
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Gray50)
        ) {
            // Header: extends behind status bar; content inset below it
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = 6.dp, bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text(
                                text = "WELCOME BACK",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Gray400,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = displayName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Papers",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary
                        )
                        Text(
                            text = todayDate,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Gray400
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp)
                    ) {
                        items(categories) { category ->
                            CategoryChip(
                                text = category,
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category }
                            )
                        }
                    }
                }
            }

            // Papers list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = padding.calculateBottomPadding() + 16.dp)
            ) {
                items(papers) { paper ->
                    PaperCard(
                        title = paper.title,
                        description = paper.description,
                        source = paper.source,
                        sourceColor = paper.sourceColor,
                        onClick = { onPaperClick(paper.id) },
                        isBookmarked = BookmarkStore.isBookmarked(paper.id),
                        onBookmarkClick = { BookmarkStore.toggle(paper.id, paper.title, "") }
                    )
                }
            }
        }
    }
}
