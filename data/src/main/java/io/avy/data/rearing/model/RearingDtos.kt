package io.avy.data.rearing.model


data class CostItemDto(
    var id: String = "", var name: String = "", var sector: String = "",
    var nature: String = "", var animalTypeId: String = ""
)

/** Um documento da coleção "entries". [type]: COST, LOSS, ARRIVAL ou INCOME. */
data class EntryDto(
    var id: String = "", var type: String = "", var itemId: String = "",
    var amountCents: Long = 0, var occurredAt: Long = 0, var createdAt: Long = 0,
    var quantity: Double? = null, var unit: String? = null, var product: String? = null,
    var durationMonths: Int? = null, var replacesId: String? = null,
    var weightGrams: Int = 0, var text: String = ""
)
