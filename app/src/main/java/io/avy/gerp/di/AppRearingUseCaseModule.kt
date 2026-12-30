package io.avy.gerp.di

import dagger.Module
import io.avy.domain.rearing.usecase.EditCostUseCase
import io.avy.domain.rearing.usecase.RegisterArrivalUseCase
import io.avy.domain.rearing.usecase.RegisterExtraIncomeUseCase
import io.avy.domain.rearing.usecase.RegisterLossUseCase
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import io.avy.domain.rearing.port.RearingRepositoryPort
import io.avy.domain.rearing.usecase.CreateCostItemUseCase
import io.avy.domain.rearing.usecase.ObserveBatchLedgerUseCase
import io.avy.domain.rearing.usecase.ObserveBatchTotalsUseCase
import io.avy.domain.rearing.usecase.ObserveCostItemsUseCase
import io.avy.domain.rearing.usecase.RegisterCostUseCase

@Module
@InstallIn(ViewModelComponent::class)
object AppRearingUseCaseModule {
    @Provides fun observeBatchTotals(r: RearingRepositoryPort) = ObserveBatchTotalsUseCase(r)
    @Provides fun observeLedger(r: RearingRepositoryPort) = ObserveBatchLedgerUseCase(r)
    @Provides fun observeItems(r: RearingRepositoryPort) = ObserveCostItemsUseCase(r)
    @Provides fun createItem(r: RearingRepositoryPort) = CreateCostItemUseCase(r)
    @Provides fun editCost(register: RegisterCostUseCase) = EditCostUseCase(register)
    @Provides fun loss(r: RearingRepositoryPort) = RegisterLossUseCase(r)
    @Provides fun arrival(r: RearingRepositoryPort) = RegisterArrivalUseCase(r)
    @Provides fun income(r: RearingRepositoryPort) = RegisterExtraIncomeUseCase(r)
    @Provides fun registerCost(r: RearingRepositoryPort) = RegisterCostUseCase(r)
}