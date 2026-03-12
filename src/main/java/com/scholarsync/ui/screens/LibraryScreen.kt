package com.scholarsync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scholarsync.navigation.NavRoutes
import com.scholarsync.ui.components.BottomNavBar
import com.scholarsync.ui.components.FolderCard
import com.scholarsync.ui.theme.*

data class LibraryPaper(
    val paperId: String,
    val title: String,
    val author: String,
    val date: String,
    val folderName: String? = null
)

@Composable
fun LibraryScreen(
    onNavigate: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var selectedFolder by remember { mutableStateOf<String?>(null) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }

    var folders by remember {
        mutableStateOf(listOf(
            "Deep Learning" to 12,
            "NLP Projects" to 8
        ))
    }

    val allRecentPapers = remember {
        listOf(
            LibraryPaper("p1", "Attention is All You Need", "Vaswani et al.", "2 days ago", "Deep Learning"),
            LibraryPaper("p2", "BERT: Pre-training of Deep Bidirectional Transformers", "Devlin et al.", "5 days ago", "NLP Projects"),
            LibraryPaper("p3", "EfficientNet: Rethinking Model Scaling", "Tan et al.", "1 week ago", "Deep Learning"),
            LibraryPaper("p4", "GPT-3: Language Models are Few-Shot Learners", "Brown et al.", "3 days ago", null)
        )
    }

    val papersInSelectedFolder = remember(selectedFolder, allRecentPapers) {
        selectedFolder?.let { name -> allRecentPapers.filter { it.folderName == name } }.orEmpty()
    }

    val recentPapers = remember(searchQuery, selectedFolder, allRecentPapers) {
        val list = if (selectedFolder != null) papersInSelectedFolder else allRecentPapers
        if (searchQuery.isBlank()) list
        else list.filter { paper ->
            paper.title.contains(searchQuery, ignoreCase = true) ||
                paper.author.contains(searchQuery, ignoreCase = true)
        }
    }
    val filteredFolders = remember(searchQuery) {
        if (searchQuery.isBlank()) folders
        else folders.filter { (name, _) -> name.contains(searchQuery, ignoreCase = true) }
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false; newFolderName = "" },
            containerColor = Color.White,
            title = { Text("New Folder", color = NavBar, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    placeholder = { Text("Folder name", color = Gray400) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NavBar,
                        unfocusedBorderColor = Gray300,
                        focusedTextColor = NavBar,
                        unfocusedTextColor = NavBar,
                        cursorColor = NavBar
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newFolderName.isNotBlank()) {
                            folders = folders + (newFolderName.trim() to 0)
                            newFolderName = ""
                            showNewFolderDialog = false
                        }
                    }
                ) {
                    Text("Create", color = NavBar, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false; newFolderName = "" }) {
                    Text("Cancel", color = Gray500)
                }
            }
        )
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                currentRoute = NavRoutes.Library.route,
                onNavigate = onNavigate
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(bottom = padding.calculateBottomPadding())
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isSearchExpanded) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (selectedFolder != null) {
                                IconButton(onClick = { selectedFolder = null }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Primary)
                                }
                            }
                            Text(
                                text = selectedFolder ?: "Library",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Primary
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search papers, folders...", color = Gray500) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Gray200,
                                focusedTextColor = Primary,
                                cursorColor = Primary,
                                focusedLabelColor = Primary
                            )
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = {
                                isSearchExpanded = !isSearchExpanded
                                if (!isSearchExpanded) searchQuery = ""
                            }
                        ) {
                            Icon(
                                imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = if (isSearchExpanded) "Close search" else "Search",
                                tint = Primary
                            )
                        }
                        if (!isSearchExpanded) {
                            IconButton(onClick = { onNavigate(NavRoutes.Alerts.route) }) {
                                Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = Primary)
                            }
                        }
                    }
                }
            }

            // Content
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Folders section (only when not inside a folder)
                if (selectedFolder == null) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "FOLDERS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Primary,
                                letterSpacing = 1.sp
                            )
                            TextButton(onClick = { showNewFolderDialog = true }) {
                                Text("New Folder", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Primary)
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            filteredFolders.forEach { (name, count) ->
                                FolderCard(
                                    name = name,
                                    paperCount = count,
                                    onClick = { selectedFolder = name },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Papers section (folder contents or recent papers)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedFolder != null) "PAPERS" else "RECENT PAPERS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Primary,
                            letterSpacing = 1.sp
                        )
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = "Filter",
                            tint = Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                items(recentPapers) { paper ->
                    RecentPaperItem(
                        paper = paper,
                        onClick = { onNavigate(NavRoutes.PaperDetails.createRoute(paper.paperId)) }
                    )
                }
                if (searchQuery.isNotBlank() && recentPapers.isEmpty() && filteredFolders.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No papers or folders match \"$searchQuery\"",
                                fontSize = 14.sp,
                                color = Gray500
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentPaperItem(
    paper: LibraryPaper,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Description,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = paper.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${paper.date} • ${paper.author}",
                        fontSize = 12.sp,
                        color = Gray500
                    )
                }
            }
            TextButton(onClick = onClick) {
                Text("View", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Primary)
            }
        }
    }
}
