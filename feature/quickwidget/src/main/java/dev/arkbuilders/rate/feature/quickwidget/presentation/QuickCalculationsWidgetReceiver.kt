package dev.arkbuilders.rate.feature.quickwidget.presentation

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import dev.arkbuilders.rate.feature.quickwidget.di.QuickWidgetComponentHolder

class QuickCalculationsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickCalculationsWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        val component = QuickWidgetComponentHolder.provide(context)
        component.analyticsManager().logEvent("quick_widget_enabled")
        component.widgetUpdater().start(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        val component = QuickWidgetComponentHolder.provide(context)
        component.analyticsManager().logEvent("quick_widget_disabled")
        component.widgetUpdater().stop()
    }
}
