package io.avy.gerp
import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Classe base da aplicação Avy.
 * A anotação @HiltAndroidApp aciona a geração de código do Hilt, incluindo
 * uma classe base que serve como o contêiner de dependência no nível do aplicativo.
 */
@HiltAndroidApp
class AvyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

    }
}