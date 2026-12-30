package io.avy.infra.firebase.firestore.rearing.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.avy.data.rearing.RearingRemoteDataSource
import io.avy.infra.firebase.firestore.rearing.FirestoreRearingDataSource
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RearingDataSourceModule {
    @Binds
    @Singleton
    abstract fun bind(impl: FirestoreRearingDataSource): RearingRemoteDataSource
}
