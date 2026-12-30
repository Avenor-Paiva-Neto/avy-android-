package io.avy.infra.firebase.firestore.placement.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.avy.data.placement.PlacementRemoteDataSource
import io.avy.infra.firebase.firestore.placement.FirestorePlacementDataSource
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlacementDataSourceModule {
    @Binds
    @Singleton
    abstract fun bind(impl: FirestorePlacementDataSource): PlacementRemoteDataSource
}
