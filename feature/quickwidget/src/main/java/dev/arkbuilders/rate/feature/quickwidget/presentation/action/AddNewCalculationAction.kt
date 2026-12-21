package dev.arkbuilders.rate.feature.quickwidget.presentation.action

import android.content.Context
import android.content.Intent
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import dev.arkbuilders.rate.feature.quickwidget.di.QuickWidgetComponentHolder
import dev.arkbuilders.rate.feature.quickwidget.presentation.QuickWidgetUpdater

class AddNewCalculationAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val component = QuickWidgetComponentHolder.provide(context)
        component.analyticsManager().logEvent("quick_widget_add_calculation_clicked")
        val prefs = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId)
        val state = component.widgetUpdater().snapshot()
        val groupId = state?.page(prefs[QuickWidgetUpdater.currentGroupIdKey])?.group?.id
        context.startActivity(
            Intent().apply {
                setClassName(context, "dev.arkbuilders.rate.presentation.MainActivity")
                putExtra(ADD_NEW_CALCULATION, "ADD_NEW_CALCULATION")
                groupId?.let { putExtra(ADD_NEW_CALCULATION_GROUP_KEY, it) }
                setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
    }

    companion object {
        const val ADD_NEW_CALCULATION = "QUICK_CALCULATIONS_WIDGET_NEW_CALCULATION"
        const val ADD_NEW_CALCULATION_GROUP_KEY = "ADD_NEW_CALCULATION_GROUP_KEY"
    }
}
