package io.avy.infra.firebase.auth.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.avy.data.AuthRemoteDataSource
import io.avy.infra.firebase.auth.FirebaseAuthRemoteDataSource
import javax.inject.Singleton

/** Liga o contrato da camada de dados à implementação com Firebase. */
@Module
@InstallIn(SingletonComponent::class)
abstract class AuthDataSourceModule {

    @Binds
    @Singleton
    abstract fun bindAuthRemoteDataSource(
        impl: FirebaseAuthRemoteDataSource
    ): AuthRemoteDataSource
}