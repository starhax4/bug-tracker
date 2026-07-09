package com.example.bugtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.work.*
import com.example.bugtracker.data.AppDatabase
import com.example.bugtracker.data.Issue
import com.example.bugtracker.network.RetrofitInstance
import com.example.bugtracker.repository.IssueRepository
import com.example.bugtracker.ui.theme.BugTrackerTheme
import com.example.bugtracker.worker.SyncWorker
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = IssueRepository(database.issueDao(), RetrofitInstance.api)

        // Schedule periodic sync
        val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, WorkRequest.MIN_BACKOFF_MILLIS, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "SyncIssues",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )

        setContent {
            BugTrackerTheme {
                BugTrackerApp(repository)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BugTrackerApp(repository: IssueRepository) {
    val issues by repository.allIssues.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Bug Tracker") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                scope.launch {
                    repository.insert(
                        Issue(
                            title = "New Bug",
                            description = "Description",
                            priority = "HIGH",
                            status = "OPEN"
                        )
                    )
                }
            }) {
                Text("+")
            }
        }
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            items(issues) { issue ->
                IssueItem(issue)
            }
        }
    }
}

@Composable
fun IssueItem(issue: Issue) {
    Card(modifier = Modifier.padding(8.dp).fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = issue.title, style = MaterialTheme.typography.titleMedium)
            Text(text = issue.description)
            Text(text = "Status: ${issue.status} | Synced: ${issue.isSynced}")
        }
    }
}
