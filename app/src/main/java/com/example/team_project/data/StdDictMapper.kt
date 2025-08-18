package com.example.team_project.data

import com.example.team_project.domain.SearchItem
import com.example.team_project.domain.WordDetail
import com.example.team_project.domain.WordSense

fun SearchResponseDto.toDomain(): List<SearchItem> =
    channel?.item.orEmpty().mapNotNull { it->
        val tc = it.targetCode ?: return@mapNotNull null
        val w = it.word ?: return@mapNotNull null
        SearchItem(
            targetCode = tc,
            word = w,
            pos = it.pos,
            definition = it.sense?.definition,
            link = it.sense?.link
        )
    }
fun ViewResponseDto.toDomain(): WordDetail? {
    val first = channel?.item?.firstOrNull() ?: return null
    val tc = first.targetCode ?: return null
    val w = first.wordInfo?.word ?: return null
    val pron = first.wordInfo?.pronunciationInfo?.pronunciation
    val sense = first.sense.orEmpty().map {
        WordSense(
            no = it.senseNo ?: "",
            pos = it.pos,
            definition = it.definition,
            link = it.link
        )
    }
    return WordDetail(tc, w, pron, sense)
}