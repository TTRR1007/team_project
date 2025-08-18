package com.example.team_project.data

import com.example.team_project.domain.SearchItem
import com.example.team_project.domain.WordDetail
import com.example.team_project.domain.WordRepository
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class WordRepositoryImpl @Inject constructor(
    private val api: DictionaryApi,
    @Named("stDictKey") private val apiKey: String
) : WordRepository {

    override suspend fun search(query: String, start: Int, num: Int): Result<List<SearchItem>> =
        runCatching {
            require(query.isNotBlank()) {"검색어를 입력하세요."}
            api.search(
                key = apiKey,
                query = query.trim(),
                reqType = "json",
                start = start,
                num = num,
                advanced = "n"
            ).toDomain()
        }

    override suspend fun viewByTargetCode(targetCode: String): Result<WordDetail?> =
        runCatching {
            api.viewByTargetCode(
                key = apiKey,
                method = "target_code",
                reqType = "json",
                targetCode = targetCode
            ).toDomain()
        }
}