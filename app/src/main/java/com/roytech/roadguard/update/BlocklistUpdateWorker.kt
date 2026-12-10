package com.roytech.roadguard.update

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.roytech.roadguard.filter.DomainBlocklist

class BlocklistUpdateWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            DomainBlocklist.loadAllBlocklists()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}