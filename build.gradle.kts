buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        //Actualizo Kotlin para que sea compatible con las librerías de Firebase
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.20")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false

    //Añado el plugin necesario para conectar la aplicación con Firebase
    id("com.google.gms.google-services") version "4.6.0" apply false
}
