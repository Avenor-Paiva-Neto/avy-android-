package io.avy.infra.pdf.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.avy.domain.yield.port.PdfGeneratorPort
import io.avy.infra.pdf.PdfEngineImpl

@Module
@InstallIn(SingletonComponent::class)
abstract class PdfModule {
    @Binds
    abstract fun bind(impl: PdfEngineImpl): PdfGeneratorPort
}