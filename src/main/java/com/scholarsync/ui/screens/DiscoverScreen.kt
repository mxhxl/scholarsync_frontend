package com.scholarsync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scholarsync.navigation.NavRoutes
import com.scholarsync.ui.components.BottomNavBar
import com.scholarsync.ui.components.CategoryChip
import com.scholarsync.ui.components.SearchField
import com.scholarsync.ui.theme.*

private val discoverTopics = listOf(
    "All",
    "Machine Learning",
    "NLP",
    "Computer Vision",
    "Quantum",
    "Biology",
    "Trending"
)

private data class DiscoverPaper(
    val id: String,
    val title: String,
    val topic: String,
    val snippet: String
)

@Composable
fun DiscoverScreen(
    onNavigate: (String) -> Unit,
    onPaperClick: (String) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf("All") }

    val papers = remember {
        listOf(
            DiscoverPaper("1", "Efficient Transformers for Long Sequences", "NLP", "Sparse attention methods for 10x longer context."),
            DiscoverPaper("2", "Foundation Models in Medical Imaging", "Computer Vision", "Zero-shot diagnosis across modalities."),
            DiscoverPaper("3", "Quantum Machine Learning Benchmarks", "Quantum", "Comparing hybrid classical–quantum pipelines."),
            DiscoverPaper("4", "Large Language Models for Biology", "Biology", "Protein design and gene regulation prediction."),
            DiscoverPaper("5", "Self-Supervised Learning in 2024", "Machine Learning", "Trending approaches and open challenges."),
            DiscoverPaper("6", "Multimodal Reasoning with LLMs", "NLP", "Combining text, images, and code.")
        )
    }

    val filteredPapers = papers
        .filter { p -> selectedTopic == "All" || p.topic == selectedTopic }
        .filter { p ->
            searchQuery.isBlank() ||
                p.title.contains(searchQuery, ignoreCase = true) ||
                p.topic.contains(searchQuery, ignoreCase = true) ||
                p.snippet.contains(searchQuery, ignoreCase = true)
        }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                currentRoute = NavRoutes.Discover.route,
                onNavigate = onNavigate
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            // Header — fixed, outside scaffold padding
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
                        .padding(horizontal = 24.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Discover",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Primary
                    )
                    Text(
                        text = "Find papers by topic and trending research",
                        fontSize = 14.sp,
                        color = Gray500,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = padding.calculateBottomPadding())
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                    SearchField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "Search papers, topics, keywords…",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Topic",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Gray500,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
                )
                // Full-width horizontal scroll with content padding so filters aren't clipped
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(24.dp))
                    discoverTopics.forEach { topic ->
                        CategoryChip(
                            text = topic,
                            selected = selectedTopic == topic,
                            onClick = { selectedTopic = topic }
                        )
                    }
                    Spacer(modifier = Modifier.width(24.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Explore",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gray800
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (filteredPapers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No papers match your search or topic.",
                            fontSize = 14.sp,
                            color = Gray400
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
                    ) {
                        filteredPapers.forEach { paper ->
                            DiscoverPaperCard(
                                title = paper.title,
                                topic = paper.topic,
                                snippet = paper.snippet,
                                onClick = { onPaperClick(paper.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiscoverPaperCard(
    title: String,
    topic: String,
    snippet: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Gray50),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Primary.copy(alpha = 0.1f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = topic,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Gray800,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = snippet,
                fontSize = 13.sp,
                color = Gray500,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
