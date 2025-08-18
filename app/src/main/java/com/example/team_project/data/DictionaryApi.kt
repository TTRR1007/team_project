package com.example.team_project.data

import com.example.team_project.data.SearchResponseDto
import com.example.team_project.data.ViewResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface DictionaryApi {
    @GET("api/search.do")
    suspend fun search(
        @Query("key") key: String,
        @Query("q") query: String,
        @Query("req_type") reqType: String = "json",
        @Query("start") start: Int = 1,
        @Query("num") num: Int = 20,
        @Query("advanced") advanced: String = "n",
        @Query("method") method: String = "include",
        @Query("target") target: Int = 1
    ) : SearchResponseDto

    @GET("api/view.do")
    suspend fun viewByTargetCode(
        @Query("key") key: String,
        @Query("method") method: String = "target_code",
        @Query("req_type") reqType: String = "json",
        @Query("target_code") targetCode: String
    ) : ViewResponseDto
}