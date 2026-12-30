package io.avy.domain.rearing.usecase

import io.avy.domain.rearing.port.RearingRepositoryPort
import io.avy.domain.rearing.entity.Arrival

class RegisterArrivalUseCase(private val repository: RearingRepositoryPort) {
    suspend operator fun invoke(arrival: Arrival): Result<Unit> =
        if (arrival.quantity <= 0 || arrival.amountCents < 0) Result.failure(IllegalArgumentException("Confira a quantidade e o valor."))
        else repository.saveArrival(arrival)
}
