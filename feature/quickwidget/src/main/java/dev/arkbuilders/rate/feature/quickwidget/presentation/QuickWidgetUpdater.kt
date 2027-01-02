package dev.arkbuilders.rate.feature.quickwidget.presentation

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import dev.arkbuilders.rate.feature.quickwidget.di.QuickWidgetScope
import dev.arkbuilders.rate.feature.quickwidget.domain.ObserveQuickWidgetStateUseCase
import dev.arkbuilders.rate.feature.quickwidget.domain.QuickWidgetState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber
import javax.inject.Inject

@QuickWidgetScope
class QuickWidgetUpdater @Inject constructor(
    observeState: ObserveQuickWidgetStateUseCase,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var observer: Job? = null

    val state =
        observeState()
            .retryWhen { error, attempt ->
                if (error !is Exception) return@retryWhen false
                Timber.e(error, "Failed to load quick widget data")
                delay(minOf(5_000L * (attempt + 1), 60_000L))
                true
            }
            .shareIn(scope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), replay = 1)

    // A failed first read must not block the Glance session or an action while Room retries.
    suspend fun snapshot(): QuickWidgetState? = withTimeoutOrNull(5_000) { state.first() }

    fun start(context: Context) {
        if (observer?.isActive == true) return
        val app = context.applicationContext
        observer =
            scope.launch {
                // A running composition collects state directly. Wake any inactive widgets too.
                state.collect {
                    try {
                        QuickCalculationsWidget().updateAll(app)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Timber.e(e, "Failed to update quick widgets")
                    }
                }
            }
    }

    fun stop() {
        observer?.cancel()
        observer = null
    }

    suspend fun changeGroup(
        context: Context,
        glanceId: GlanceId,
        offset: Int,
    ) {
        val snapshot = snapshot() ?: return
        updateAppWidgetState(context, glanceId) { prefs -> prefs.selectGroup(snapshot, offset) }
        QuickCalculationsWidget().update(context, glanceId)
    }

    companion object {
        val currentGroupIdKey = longPreferencesKey("currentGroupIdKey")

        fun hasWidgets(context: Context): Boolean {
            val provider = ComponentName(context, QuickCalculationsWidgetReceiver::class.java)
            return AppWidgetManager.getInstance(context).getAppWidgetIds(provider).isNotEmpty()
        }
    }
}

internal fun MutablePreferences.selectGroup(
    state: QuickWidgetState,
    offset: Int,
) {
    val key = QuickWidgetUpdater.currentGroupIdKey
    val id = state.page(this[key], offset)?.group?.id
    if (id == null) {
        remove(key)
    } else {
        this[key] = id
    }
}
