package com.example.team_project.data

import com.squareup.moshi.Json

data class ViewResponseDto(
    val channel: ViewChannelDto?
)

data class ViewChannelDto(
    val total: Int?,
    val item: List<ViewItemDto>?
)

data class ViewItemDto(
    @Json(name = "target_code") val targetCode: String?,
    @Json(name = "word_info") val wordInfo: WordInfoDto?,
    val sense: List<ViewSenseDto>?
)

data class WordInfoDto(
    val word: String?,
    @Json(name = "pronunciation_info") val pronunciationInfo: PronunciationInfoDto?
)

data class PronunciationInfoDto(
    val pronunciation: String?
)

data class ViewSenseDto(
    @Json(name = "sense_no") val senseNo: String?,
    val definition: String?,
    val pos: String?,
    val link: String?,
    val type: String?
)