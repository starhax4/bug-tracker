package com.example.bugtracker.repository

import com.example.bugtracker.data.Issue
import com.example.bugtracker.data.IssueDao
import com.example.bugtracker.network.IssueApiService
import kotlinx.coroutines.flow.Flow

class IssueRepository(private val issueDao: IssueDao, private val apiService: IssueApiService) {

    val allIssues: Flow<List<Issue>> = issueDao.getAllIssues()

    suspend fun insert(issue: Issue) {
        issueDao.insertIssue(issue)
        // Attempt to sync
        syncIssue(issue)
    }

    suspend fun update(issue: Issue) {
        issueDao.updateIssue(issue)
        syncIssue(issue)
    }

    suspend fun delete(issue: Issue) {
        issueDao.deleteIssue(issue)
        try {
            apiService.deleteIssue(issue.id)
        } catch (e: Exception) {
            // Handle error or mark for deletion on server later
        }
    }

    private suspend fun syncIssue(issue: Issue) {
        try {
            val response = if (issue.id == 0) {
                apiService.createIssue(issue)
            } else {
                apiService.updateIssue(issue.id, issue)
            }
            if (response.isSuccessful) {
                issueDao.markAsSynced(issue.id)
            }
        } catch (e: Exception) {
            // Failed to sync, will be handled by periodic worker
        }
    }

    suspend fun syncAllUnsynced() {
        val unsynced = issueDao.getUnsyncedIssues()
        unsynced.forEach { syncIssue(it) }
    }
}
