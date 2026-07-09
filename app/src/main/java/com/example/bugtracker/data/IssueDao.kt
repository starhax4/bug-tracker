package com.example.bugtracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface IssueDao {
    @Query("SELECT * FROM issues ORDER BY creationDate DESC")
    fun getAllIssues(): Flow<List<Issue>>

    @Query("SELECT * FROM issues WHERE isSynced = 0")
    suspend fun getUnsyncedIssues(): List<Issue>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssue(issue: Issue)

    @Update
    suspend fun updateIssue(issue: Issue)

    @Delete
    suspend fun deleteIssue(issue: Issue)

    @Query("UPDATE issues SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: Int)
}
