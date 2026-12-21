package dev.arkbuilders.rate.feature.quickwidget.presentation.action

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import dev.arkbuilders.rate.feature.quickwidget.di.QuickWidgetComponentHolder

class PreviousPageAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val component = QuickWidgetComponentHolder.provide(context)
        component.analyticsManager().logEvent("quick_widget_previous_group_clicked")
        component.widgetUpdater().changeGroup(context, glanceId, offset = -1)
    }
}
