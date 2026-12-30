package io.avy.infra.firebase.firestore.placement

import io.avy.data.placement.PlacementRemoteDataSource
import io.avy.data.placement.model.AnimalTypeDto
import io.avy.data.placement.model.BatchDto
import io.avy.data.rearing.model.CostItemDto
import io.avy.data.rearing.model.EntryDto
import io.avy.infra.firebase.firestore.FirestoreUser
import io.avy.infra.firebase.firestore.observe
import javax.inject.Inject

/**
 * As gravações não esperam o servidor: valem no aparelho na hora
 * e sobem sozinhas quando houver internet.
 */
class FirestorePlacementDataSource @Inject constructor(
    private val user: FirestoreUser
) : PlacementRemoteDataSource {

    override fun observeBatches() =
        user.root().collection("batches").observe(BatchDto::class.java)

    override fun createBatch(
        batch: BatchDto, items: List<CostItemDto>, entries: List<EntryDto>
    ): String {
        val root = user.root()
        val doc = root.collection("batches").document()
        val write = user.db.batch()
        write.set(doc, batch.copy(id = doc.id))
        items.forEach { write.set(root.collection("costItems").document(it.id), it) }
        entries.forEach {
            val entry = doc.collection("entries").document()
            write.set(entry, it.copy(id = entry.id))
        }
        write.commit()
        return doc.id
    }

    override fun deleteBatch(batchId: String) {
        val doc = user.root().collection("batches").document(batchId)
        // O Firestore não apaga subcoleções sozinho
        doc.collection("entries").get().addOnSuccessListener { entries ->
            entries.documents.chunked(450).forEach { part ->
                val write = user.db.batch()
                part.forEach { write.delete(it.reference) }
                write.commit()
            }
            doc.delete()
        }
    }

    override fun observeAnimalTypes() =
        user.root().collection("animalTypes").observe(AnimalTypeDto::class.java)

    override fun createAnimalType(name: String): AnimalTypeDto {
        val doc = user.root().collection("animalTypes").document()
        val dto = AnimalTypeDto(doc.id, name)
        doc.set(dto)
        return dto
    }
}