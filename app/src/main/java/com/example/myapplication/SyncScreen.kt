package com.example.myapplication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkInfo
import androidx.work.WorkManager
import java.util.Date
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.work.*
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit


@Composable
fun SyncScreen() {
    val context = LocalContext.current
    val workManager = remember { WorkManager.getInstance(context) }

    val workInfos by workManager.getWorkInfosForUniqueWorkFlow("daily_sync")
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val latestWork = workInfos.lastOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "WorkManager после перезагрузки",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        if (latestWork == null) {
            Text("Задача ещё не запланирована")
        } else {
            when (latestWork.state) {
                WorkInfo.State.ENQUEUED -> Text("Запланировано (будет после перезагрузки или условий)")
                WorkInfo.State.RUNNING -> {
                    val progress = latestWork.progress.getInt("progress", 0)
                    Text("Выполняется: $progress%")
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                WorkInfo.State.SUCCEEDED -> {
                    val time = latestWork.outputData.getLong("sync_time", 0)
                    val date = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date(time))
                    Text("Последний успех: $date\nЗагружено: ${latestWork.outputData.getInt("items", 0)} элементов")
                }
                WorkInfo.State.FAILED -> Text("Ошибка в последней попытке")
                else -> Text("Состояние: ${latestWork.state}")
            }
        }

        Spacer(Modifier.height(32.dp))

        Button(onClick = {
            val constraints = Constraints.Builder()
            //    .setRequiredNetworkType(NetworkType.CONNECTED)
            //    .setRequiresBatteryNotLow(true)
                .build()

             val request = PeriodicWorkRequestBuilder<DailySyncWorker>(
                repeatInterval = 15, TimeUnit.MINUTES,
                flexTimeInterval = 5, TimeUnit.MINUTES             // ±5 мин
            )
                    .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.MINUTES)
                .build()

            workManager.enqueueUniquePeriodicWork(
                "daily_sync",
                ExistingPeriodicWorkPolicy.REPLACE,
                request
            )

        }) {
            Text("Запланировать / Проверить после перезагрузки")
        }

        Text(
            text = "После перезагрузки устройства задача автоматически возобновится",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 32.dp)
        )
    }
}