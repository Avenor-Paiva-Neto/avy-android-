plugins {
    id("java-library")
    alias(libs.plugins.jetbrains.kotlin.jvm)
}
java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}
kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
    }
}

dependencies {

    // JSR-330: Permite usar @Inject nas classes de domínio sem acoplar ao Dagger/Hilt do Android
    implementation("javax.inject:javax.inject:1")

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

}