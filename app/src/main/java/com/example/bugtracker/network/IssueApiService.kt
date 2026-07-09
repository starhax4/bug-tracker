package com.example.bugtracker.network

import com.example.bugtracker.data.Issue
import retrofit2.Response
import retrofit2.http.*

interface IssueApiService {
    @GET("issues")
    suspend fun getIssues(): List<Issue>

    @POST("issues")
    suspend fun createIssue(@Body issue: Issue): Response<Issue>

    @PUT("issues/{id}")
    suspend fun updateIssue(@Path("id") id: Int, @Body issue: Issue): Response<Issue>

    @DELETE("issues/{id}")
    suspend fun deleteIssue(@Path("id") id: Int): Response<Unit>
}
