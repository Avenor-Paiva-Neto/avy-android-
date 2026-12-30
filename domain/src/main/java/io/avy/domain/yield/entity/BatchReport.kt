package io.avy.domain.yield.entity


data class ReportRow(val label: String, val value: String)

data class ReportSection(val title: String, val rows: List<ReportRow>)

data class BatchReport(val title: String, val subtitle: String, val sections: List<ReportSection>)