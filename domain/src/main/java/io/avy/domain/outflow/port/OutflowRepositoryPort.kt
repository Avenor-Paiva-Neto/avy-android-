package io.avy.domain.outflow.port

import io.avy.domain.outflow.entity.Sale

interface OutflowRepositoryPort {
    /** Registra a venda e marca o lote como finalizado. */
    suspend fun finish(batchId: String, sale: Sale): Result<Unit>
}