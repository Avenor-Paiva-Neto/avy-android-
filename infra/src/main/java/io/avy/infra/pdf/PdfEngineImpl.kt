package io.avy.infra.pdf

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import io.avy.domain.yield.entity.BatchReport
import io.avy.domain.yield.port.PdfGeneratorPort
import java.io.ByteArrayOutputStream
import javax.inject.Inject

/** Desenha o relatório em páginas A4. */
class PdfEngineImpl @Inject constructor() : PdfGeneratorPort {

    override fun generate(report: BatchReport): ByteArray {
        val document = PdfDocument()
        var number = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, number).create())
        var y = 56f
        val text = Paint(Paint.ANTI_ALIAS_FLAG)

        fun line(left: String, right: String = "", size: Float = 11f, bold: Boolean = false) {
            if (y > 800f) {
                document.finishPage(page)
                number++
                page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, number).create())
                y = 56f
            }
            text.textSize = size
            text.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            val room = 515f - text.measureText(right) - 12f
            val fits = text.breakText(left, true, room, null)
            page.canvas.drawText(left, 0, fits, 40f, y, text)
            page.canvas.drawText(right, 555f - text.measureText(right), y, text)
            y += size + 7f
        }

        line(report.title, size = 22f, bold = true)
        line(report.subtitle)
        report.sections.forEach { section ->
            y += 14f
            line(section.title, size = 14f, bold = true)
            section.rows.forEach { line(it.label, it.value) }
        }
        document.finishPage(page)

        return ByteArrayOutputStream().also {
            document.writeTo(it)
            document.close()
        }.toByteArray()
    }
}