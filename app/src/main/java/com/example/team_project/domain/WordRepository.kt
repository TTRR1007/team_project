package com.example.team_project.domain

interface WordRepository {
    suspend fun search(query: String, start: Int = 1, num: Int = 20): Result<List<SearchItem>>
    suspend fun viewByTargetCode(targetCode: String): Result<WordDetail?>
}