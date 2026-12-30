package io.avy.gerp.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import io.avy.domain.auth.port.AuthRepositoryPort
import io.avy.domain.auth.usecase.LoginWithEmailUseCase
import io.avy.domain.auth.usecase.LogoutUseCase
import io.avy.domain.auth.usecase.ObserveAuthStatusUseCase
import io.avy.domain.auth.usecase.RegisterWithEmailUseCase
import io.avy.domain.auth.usecase.ReloadAndCheckEmailVerificationUseCase
import io.avy.domain.auth.usecase.SendEmailVerificationUseCase

/**
 * Módulo de Injeção de Dependência (Hilt) do Maestro Root, focado nos Casos de Uso de Autenticação.
 *
 * Padrão de Engenharia de Nível Industrial:
 * - Proteção do Núcleo (Hexagonal Pura): Permite que a camada de Domínio permaneça 100%
 *   agnóstica, sem nenhuma anotação de injeção de dependência (@Inject) no seu código-fonte.
 * - Escopo Otimizado (ViewModelComponent): Os casos de uso são sem estado (stateless).
 *   Ao instalá-los no escopo do ViewModel, eles são destruídos pelo Garbage Collector
 *   assim que a tela de login sai da memória, economizando RAM do dispositivo.
 */
@Module
@InstallIn(ViewModelComponent::class)
object AppAuthUseCaseModule {

    // =========================================================================
    // FORNECIMENTO DE CASOS DE USO (NÍVEL 1: DOMÍNIO)
    // =========================================================================
    // O Hilt automaticamente busca o [AuthRepositoryPort] que nós ensinamos
    // a fabricar lá no módulo `data` (DataAuthModule.kt).

    @Provides
    fun provideRegisterWithEmailUseCase(
        repository: AuthRepositoryPort
    ): RegisterWithEmailUseCase {
        return RegisterWithEmailUseCase(repository)
    }

    @Provides
    fun provideLoginWithEmailUseCase(
        repository: AuthRepositoryPort
    ): LoginWithEmailUseCase {
        return LoginWithEmailUseCase(repository)
    }

    @Provides
    fun provideSendEmailVerificationUseCase(
        repository: AuthRepositoryPort
    ): SendEmailVerificationUseCase {
        return SendEmailVerificationUseCase(repository)
    }

    @Provides
    fun provideReloadAndCheckEmailVerificationUseCase(
        repository: AuthRepositoryPort
    ): ReloadAndCheckEmailVerificationUseCase {
        return ReloadAndCheckEmailVerificationUseCase(repository)
    }

    @Provides
    fun provideObserveAuthStatusUseCase(
        repository: AuthRepositoryPort
    ): ObserveAuthStatusUseCase {
        return ObserveAuthStatusUseCase(repository)
    }

    @Provides
    fun provideLogoutUseCase(
        repository: AuthRepositoryPort
    ): LogoutUseCase {
        return LogoutUseCase(repository)
    }
}