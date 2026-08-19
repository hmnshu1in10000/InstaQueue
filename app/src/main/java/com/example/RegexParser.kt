package com.example

object RegexParser {
    fun parseInstagramLinks(text: String): List<ReelItem> {
        // Pattern: (?:https?:\/\/)?(?:www\.)?instagram\.com\/(?:reel|p|tv|share\/reel)\/([A-Za-z0-9_-]+)
        val pattern = Regex("(?:https?:\\/\\/)?(?:www\\.)?instagram\\.com\\/(?:reel|p|tv|share\\/reel)\\/([A-Za-z0-9_-]+)")
        val matches = pattern.findAll(text)
        val ids = matches.map { it.groupValues[1] }.distinct().toList()
        return ids.map { ReelItem(id = it, isWatched = false) }
    }
}
