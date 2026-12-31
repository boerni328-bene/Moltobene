buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        // Seit AGP 9 übersetzt das Android-Bauwerkzeug Kotlin selbst (eingebautes Kotlin) und bringt dafür
        // eine eigene, ältere Kotlin-Version mit. Diese Zeile hebt sie auf die Version aus libs.versions.toml,
        // passend zu den Kotlin-Plugins für Compose und Serialisierung.
        classpath(libs.kotlin.gradle.plugin)
        // Guava kommt nur über die Bauwerkzeuge mit (nicht in die App). Mindestens 33.7.2 wegen einer
        // Sicherheitslücke beim Einlesen gespeicherter Daten (Dependabot #10).
        // Ebenso Bouncy Castle (Signieren der APK, Robolectric): mindestens 1.85 (Dependabot #11).
        constraints {
            classpath(libs.guava)
            classpath(libs.bouncycastle.prov)
            classpath(libs.bouncycastle.pkix)
            classpath(libs.bouncycastle.util)
        }
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
}

// Ältere Versionen von Guava und Bouncy Castle kommen außerdem über Werkzeuge im App-Modul mit (Room-Compiler, Lint,
// Robolectric), nicht in die App selbst. Alles unter der Version aus libs.versions.toml wird angehoben (Dependabot #10
// und #11); neuere Versionen bleiben, bei Guava auch die Variante (-jre/-android).
subprojects {
    val guavaFixed = rootProject.libs.versions.guava.get() // z. B. "33.7.2-jre"
    val bouncyCastleFixed = rootProject.libs.versions.bouncycastle.get()
    fun numbers(version: String) = version.substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
    fun older(version: String, fixed: String): Boolean {
        val a = numbers(version)
        val b = numbers(fixed)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x < y
        }
        return false
    }
    configurations.configureEach {
        resolutionStrategy.eachDependency {
            val version = requested.version
            if (requested.group == "com.google.guava" && requested.name == "guava" &&
                version != null && older(version, guavaFixed)
            ) {
                val variant = if (version.endsWith("-android")) "android" else "jre"
                useVersion(guavaFixed.substringBefore('-') + "-" + variant)
                because("Sicherheitslücke in älteren Guava-Versionen (Dependabot #10)")
            }
            if (requested.group == "org.bouncycastle" && requested.name.endsWith("-jdk18on") &&
                version != null && older(version, bouncyCastleFixed)
            ) {
                useVersion(bouncyCastleFixed)
                because("Sicherheitslücke in älteren Versionen von Bouncy Castle (Dependabot #11)")
            }
        }
    }
}
