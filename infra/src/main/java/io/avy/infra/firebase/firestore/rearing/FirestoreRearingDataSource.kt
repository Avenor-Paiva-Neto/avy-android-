package io.avy.infra.firebase.firestore.rearing

import io.avy.data.rearing.RearingRemoteDataSource
import io.avy.data.rearing.model.CostItemDto
import io.avy.data.rearing.model.EntryDto
import io.avy.infra.firebase.firestore.FirestoreUser
import io.avy.infra.firebase.firestore.observe
import javax.inject.Inject

class FirestoreRearingDataSource @Inject constructor(
    private val user: FirestoreUser
) : RearingRemoteDataSource {

    override fun observeItems(animalTypeId: String) =
        user.root().collection("costItems")
            .whereEqualTo("animalTypeId", animalTypeId)
            .observe(CostItemDto::class.java)

    override fun observeEntries(batchId: String) =
        user.root().collection("batches").document(batchId)
            .collection("entries").observe(EntryDto::class.java)

    override fun createItem(item: CostItemDto): CostItemDto {
        val doc = user.root().collection("costItems").document()
        val saved = item.copy(id = doc.id)
        doc.set(saved)
        return saved
    }

    override fun saveEntry(batchId: String, entry: EntryDto) {
        val doc = user.root().collection("batches").document(batchId)
            .collection("entries").document()
        doc.set(entry.copy(id = doc.id))
    }
}
