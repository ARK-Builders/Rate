package dev.arkbuilders.rate.feature.quickwidget.worker

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dev.arkbuilders.rate.feature.quickwidget.di.QuickWidgetComponentHolder
import dev.arkbuilders.rate.feature.quickwidget.presentation.QuickCalculationsWidget
import dev.arkbuilders.rate.feature.quickwidget.presentation.QuickWidgetUpdater

class QuickCalculationsWidgetRefreshWorker(
    params: WorkerParameters,
    context: Context,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        if (!QuickWidgetUpdater.hasWidgets(applicationContext)) return Result.success()
        QuickWidgetComponentHolder.provide(applicationContext).currencyRepo().updateRates()
        QuickCalculationsWidget().updateAll(applicationContext)
        return Result.success()
    }

    companion object {
        const val NAME = "RatesRefreshWorker"
    }
}
