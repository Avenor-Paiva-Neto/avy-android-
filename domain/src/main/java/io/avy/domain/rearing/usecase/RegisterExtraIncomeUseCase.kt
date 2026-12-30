package io.avy.domain.rearing.usecase

import io.avy.domain.rearing.port.RearingRepositoryPort
import io.avy.domain.rearing.entity.ExtraIncome

class RegisterExtraIncomeUseCase(private val repository: RearingRepositoryPort) {
    suspend operator fun invoke(income: ExtraIncome): Result<Unit> =
        if (income.amountCents <= 0) Result.failure(IllegalArgumentException("Informe o valor recebido."))
        else repository.saveIncome(income)
}
