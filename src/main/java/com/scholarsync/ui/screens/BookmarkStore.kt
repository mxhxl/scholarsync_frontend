package com.scholarsync.ui.screens

import androidx.compose.runtime.mutableStateListOf

/**
 * In-memory store for bookmarked papers. Bookmark icon on PaperDetailsScreen
 * adds/removes papers here; BookmarksScreen displays this list.
 */
object           BookmarkStore {
    val bookmarks = mutableStateListOf<BookmarkItem>()

    fun isBookmarked(paperId: String): Boolean =
        bookmarks.any { it.id == paperId }

    fun toggle(paperId: String, title: String = "Paper", author: String = "") {
        val index = bookmarks.indexOfFirst { it.id == paperId }
        if (index >= 0) {
            bookmarks.removeAt(index)
        } else {
            bookmarks.add(BookmarkItem(id = paperId, title = title.ifBlank { "Paper $paperId" }, author = author))
        }
    }

    fun remove(paperId: String) {
        bookmarks.removeAll { it.id == paperId }
    }
}
