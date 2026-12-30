package io.avy.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.avy.data.AuthRepositoryImpl
import io.avy.domain.auth.port.AuthRepositoryPort
import javax.inject.Singleton

/**
 * Módulo de Injeção de Dependência (Hilt) confinado à camada de Gerenciamento de Dados (Data).
 *
 * Padrão de Engenharia de Nível Industrial:
 * - Ocultação de Implementação (Information Hiding): Garante que a classe concreta
 *   [AuthRepositoryImpl] permaneça invisível para as camadas superiores (App e UI).
 * - Inversão de Dependência (DIP - SOLID): Ensina o grafo de injeção a fornecer a
 *   porta abstrata [AuthRepositoryPort] toda vez que um Caso de Uso do Domínio solicitar.
 * - Zero Overhead: A utilização de [abstract class] com [@Binds] impede a geração de
 *   classes Factory adicionais durante a compilação, otimizando o tamanho do APK final.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataAuthModule {

    /**
     * Vincula a implementação do Repositório (Adaptador) à Porta de Saída do Domínio.
     *
     * @param impl A implementação concreta do repositório, cujas próprias dependências
     *             (como AuthRemoteDataSource) já foram resolvidas pelo módulo de Infra.
     * @return O contrato puro de repositório exigido pelas regras de agronegócio[cite: 5].
     */
    @Binds
    @Singleton
    abstract fun bindAuthRepositoryPort(
        impl: AuthRepositoryImpl
    ): AuthRepositoryPort
}