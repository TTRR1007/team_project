package com.example.team_project.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SearchResponseDto(val channel: SearchChannelDto?)
data class SearchChannelDto(
    val title: String? = null,
    val total: Int? = null,
    val start: Int? = null,
    val num: Int? = null,
    val item: List<SearchItemDto>? = null
)
data class SearchItemDto(
    @Json(name = "target_code") val targetCode: String?,
    val word: String?,
    val pos: String?,
    val sense: SenseDto?
)
data class SenseDto(
    val definition: String?,
    val link: String?,
    val type: String?
)