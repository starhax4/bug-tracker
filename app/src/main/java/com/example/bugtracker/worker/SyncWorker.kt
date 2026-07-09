package com.example.bugtracker.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker.Result
import androidx.work.WorkerParameters
import com.example.bugtracker.data.AppDatabase
import com.example.bugtracker.network.RetrofitInstance
import com.example.bugtracker.repository.IssueRepository

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = IssueRepository(database.issueDao(), RetrofitInstance.api)

        return try {
            repository.syncAllUnsynced()
            Result.success()
        } catch (e: Exception) {
            // If it fails, retry based on WorkManager's backoff policy
            Result.retry()
        }
    }
}
