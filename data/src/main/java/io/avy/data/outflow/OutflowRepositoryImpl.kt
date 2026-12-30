package io.avy.data.outflow

import io.avy.domain.outflow.entity.Sale
import io.avy.domain.outflow.port.OutflowRepositoryPort
import javax.inject.Inject

interface OutflowRemoteDataSource {
    fun finish(batchId: String, quantity: Int, amountCents: Long, date: Long)
}

class OutflowRepositoryImpl @Inject constructor(
    private val remote: OutflowRemoteDataSource
) : OutflowRepositoryPort {
    override suspend fun finish(batchId: String, sale: Sale): Result<Unit> =
        runCatching { remote.finish(batchId, sale.quantity, sale.amountCents, sale.date) }
}