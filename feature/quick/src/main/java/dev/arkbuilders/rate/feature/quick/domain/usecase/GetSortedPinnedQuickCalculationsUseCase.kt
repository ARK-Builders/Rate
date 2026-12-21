package dev.arkbuilders.rate.feature.quick.domain.usecase

import dev.arkbuilders.rate.core.domain.repo.CurrencyRepo
import dev.arkbuilders.rate.core.domain.usecase.ConvertWithRateUseCase
import dev.arkbuilders.rate.feature.quick.domain.model.PinnedQuickCalculation
import dev.arkbuilders.rate.feature.quick.domain.model.QuickCalculation
import java.time.OffsetDateTime

class GetSortedPinnedQuickCalculationsUseCase(
    private val currencyRepo: CurrencyRepo,
    private val convertUseCase: ConvertWithRateUseCase,
) {
    suspend operator fun invoke(
        pinned: List<QuickCalculation>,
        ratesUpdatedAt: OffsetDateTime?,
    ): List<PinnedQuickCalculation> {
        if (pinned.isEmpty()) return emptyList()

        val rates = currencyRepo.getCodeToCurrencyRate()
        return pinned.sortedByDescending { it.pinnedDate }.mapNotNull { calc ->
            if (rates[calc.from]?.rate?.signum() != 1 || calc.to.isEmpty()) return@mapNotNull null
            if (calc.to.any { rates[it.code]?.rate?.signum() != 1 }) return@mapNotNull null

            val actualTo =
                calc.to.map { to ->
                    convertUseCase(calc.from, calc.amount, to.code, rates).first
                }
            PinnedQuickCalculation(calc, actualTo, ratesUpdatedAt ?: calc.calculatedDate)
        }
    }
}
