package dev.arkbuilders.rate.feature.quickwidget.domain

import dev.arkbuilders.rate.core.domain.model.GroupFeatureType
import dev.arkbuilders.rate.core.domain.model.TimestampType
import dev.arkbuilders.rate.core.domain.repo.GroupRepo
import dev.arkbuilders.rate.core.domain.repo.TimestampRepo
import dev.arkbuilders.rate.feature.quick.domain.repo.QuickRepo
import dev.arkbuilders.rate.feature.quick.domain.usecase.GetSortedPinnedQuickCalculationsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveQuickWidgetStateUseCase @Inject constructor(
    private val quickRepo: QuickRepo,
    private val groupRepo: GroupRepo,
    private val timestampRepo: TimestampRepo,
    private val getPinned: GetSortedPinnedQuickCalculationsUseCase,
) {
    operator fun invoke(): Flow<QuickWidgetState> {
        val pinned =
            quickRepo.allFlow()
                .map { list -> list.filter { it.isPinned() } }
                .distinctUntilChanged()
        val calculationsByGroup =
            combine(
                pinned,
                timestampRepo.timestampFlow(TimestampType.FetchRates),
            ) { calculations, updatedAt ->
                getPinned(calculations, updatedAt).groupBy { it.calculation.group.id }
            }

        val quickGroups = groupRepo.allFlow(GroupFeatureType.Quick)
        return combine(calculationsByGroup, quickGroups) { byGroup, groups ->
            val pages =
                groups.sortedBy { it.orderIndex }.mapNotNull { group ->
                    val calculations = byGroup[group.id] ?: return@mapNotNull null
                    QuickWidgetPage(group, calculations)
                }
            QuickWidgetState(pages)
        }.distinctUntilChanged()
    }
}
