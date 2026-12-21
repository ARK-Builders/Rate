package dev.arkbuilders.rate.feature.quickwidget.di

import dagger.Component
import dev.arkbuilders.rate.core.domain.repo.AnalyticsManager
import dev.arkbuilders.rate.core.domain.repo.CurrencyRepo
import dev.arkbuilders.rate.feature.quick.di.QuickComponent
import dev.arkbuilders.rate.feature.quickwidget.presentation.QuickWidgetUpdater

@QuickWidgetScope
@Component(dependencies = [QuickComponent::class])
interface QuickWidgetComponent {
    fun widgetUpdater(): QuickWidgetUpdater

    fun currencyRepo(): CurrencyRepo

    fun analyticsManager(): AnalyticsManager
}
