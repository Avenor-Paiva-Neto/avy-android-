package io.avy.infra.firebase.firestore.outflow

import io.avy.data.outflow.OutflowRemoteDataSource
import io.avy.infra.firebase.firestore.FirestoreUser
import javax.inject.Inject

class FirestoreOutflowDataSource @Inject constructor(
    private val user: FirestoreUser
) : OutflowRemoteDataSource {
    override fun finish(batchId: String, quantity: Int, amountCents: Long, date: Long) {
        // Sem esperar o servidor, para funcionar sem internet
        user.root().collection("batches").document(batchId).update(
            mapOf(
                "status" to "FINISHED",
                "saleQuantity" to quantity,
                "saleAmountCents" to amountCents,
                "saleDate" to date
            )
        )
    }
}