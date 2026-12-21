package dev.arkbuilders.rate.feature.quickwidget.domain

import dev.arkbuilders.rate.core.domain.model.Group
import dev.arkbuilders.rate.feature.quick.domain.model.PinnedQuickCalculation

data class QuickWidgetPage(
    val group: Group,
    val calculations: List<PinnedQuickCalculation>,
)

data class QuickWidgetState(
    val pages: List<QuickWidgetPage>,
    val hasPinnedCalculations: Boolean,
) {
    fun page(
        groupId: Long?,
        offset: Int = 0,
    ): QuickWidgetPage? {
        if (pages.isEmpty()) return null
        val index = pages.indexOfFirst { it.group.id == groupId }.coerceAtLeast(0)
        return pages[Math.floorMod(index + offset, pages.size)]
    }
}
