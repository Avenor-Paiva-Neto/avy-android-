package io.avy.domain.yield.port

import io.avy.domain.yield.entity.BatchReport

interface PdfGeneratorPort {
    fun generate(report: BatchReport): ByteArray
}