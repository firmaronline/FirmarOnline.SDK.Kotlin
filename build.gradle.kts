plugins {
    kotlin("jvm") version "1.9.20"
    kotlin("plugin.serialization") version "1.9.20"
    application
    `maven-publish`
    `java-library`
    id("org.jetbrains.dokka") version "1.9.10"
}

group = "com.firmar.online"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    // Kotlin
    implementation("org.jetbrains.kotlin:kotlin-stdlib")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.6.4") // Compatible con Java 8
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:1.6.4") // Para CompletableFuture
    
    // HTTP Client
    implementation("io.ktor:ktor-client-core:2.0.3") // Versión compatible con Java 8
    implementation("io.ktor:ktor-client-cio:2.0.3")
    implementation("io.ktor:ktor-client-content-negotiation:2.0.3")
    implementation("io.ktor:ktor-client-logging:2.0.3")
    
    // Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.3.3") // Compatible con Java 8
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.0.3")
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.3.3") // Compatible con Java 8
    
    // Logging
    implementation("ch.qos.logback:logback-classic:1.2.11") // Compatible con Java 8
    
    // Testing
    testImplementation("org.jetbrains.kotlin:kotlin-test")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.6.4")
    testImplementation("io.ktor:ktor-client-mock:2.0.3")
    testImplementation("io.mockk:mockk:1.12.5") // Compatible con Java 8
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(8)
    
    // Configuración para interoperabilidad con Java
    // Comentado temporalmente para permitir la compilación
    // explicitApi() // Hace que las declaraciones de API sean explícitas (public, internal, etc.)
}

java {
    withJavadocJar()
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

application {
    mainClass.set("com.firmar.online.psc.example.PscSdkExampleKt")
}

// Tarea para ejecutar el ejemplo Java
tasks.register<JavaExec>("runJavaExample") {
    group = "application"
    description = "Ejecuta el ejemplo de uso del SDK desde Java"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.firmar.online.psc.example.PscSdkJavaExample")
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            
            pom {
                name.set("PSC SDK Kotlin")
                description.set("Kotlin SDK para la API REST de Firmar Online PSC - Compatible con Java")
                url.set("https://firmar.online")
                
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }
                
                developers {
                    developer {
                        id.set("firmar-online")
                        name.set("Firmar Online Team")
                        email.set("support@firmar.online")
                    }
                }
            }
        }
    }
}