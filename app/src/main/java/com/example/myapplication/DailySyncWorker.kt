package com.example.myapplication
import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class DailySyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Log.d("DailySyncWorker", "Задача запущена! (даже после перезагрузки)")

        // Симуляция полезной работы (3–10 секунд)
        setProgress(workDataOf("progress" to 0))
        delay(1500)

        setProgress(workDataOf("progress" to 40))
        delay(2000)

        setProgress(workDataOf("progress" to 80))
        delay(1500)

        setProgress(workDataOf("progress" to 100))

        Log.d("DailySyncWorker", "Синхронизация завершена успешно")

        return Result.success(
            workDataOf(
                "sync_time" to System.currentTimeMillis(),
                "items" to 42
            )
        )
    }
}