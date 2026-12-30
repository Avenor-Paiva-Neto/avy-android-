package io.avy.infra.firebase.firestore.outflow.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import io.avy.data.outflow.OutflowRemoteDataSource
import io.avy.infra.firebase.firestore.outflow.FirestoreOutflowDataSource

@Module
@InstallIn(SingletonComponent::class)
abstract class OutflowDataSourceModule {
    @Binds @Singleton
    abstract fun bind(impl: FirestoreOutflowDataSource): OutflowRemoteDataSource
}