package com.nightshot.music.core.music

data class SearchResponse(
    val results: List<SearchResult>,
    val continuationToken: String?,
    val spellCorrection: String?,
    val topMatch: SearchResult? = null
)
