package com.example.team_project.domain

data class SearchItem(
    val targetCode: String,
    val word: String,
    val pos: String?,
    val definition: String?,
    val link: String?
)

data class WordDetail(
    val targetCode: String,
    val word: String,
    val pronunciation: String?,
    val sense: List<WordSense>
)

data class WordSense(
    val no: String,
    val pos: String?,
    val definition: String?,
    val link: String?
)