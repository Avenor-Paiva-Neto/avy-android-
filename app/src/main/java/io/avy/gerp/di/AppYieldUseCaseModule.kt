package io.avy.gerp.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import io.avy.domain.yield.port.PdfGeneratorPort
import io.avy.domain.yield.usecase.GenerateBatchReportUseCase

@Module
@InstallIn(ViewModelComponent::class)
object AppYieldUseCaseModule {
    @Provides fun report(generator: PdfGeneratorPort) = GenerateBatchReportUseCase(generator)
}