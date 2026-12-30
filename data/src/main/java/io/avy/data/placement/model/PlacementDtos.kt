package io.avy.data.placement.model


// Campos "var" com padrão: o Firestore precisa deles para montar o objeto
data class BatchDto(
    var id: String = "", var name: String = "",
    var animalTypeId: String = "", var animalTypeName: String = "",
    var initialQuantity: Int = 0, var initialWeightGrams: Int = 0,
    var startDate: Long = 0, var expectedDays: Int = 0,
    var status: String = "ACTIVE", var initialAgeDays: Int = 0, var expectedPriceCentsPerUnit: Long = 0,
    var saleQuantity: Int = 0, var saleAmountCents: Long = 0, var saleDate: Long = 0
)

data class AnimalTypeDto(var id: String = "", var name: String = "")