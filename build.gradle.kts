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
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:1.7.3") // Para CompletableFuture
    
    // HTTP Client
    implementation("io.ktor:ktor-client-core:2.3.6")
    implementation("io.ktor:ktor-client-cio:2.3.6")
    implementation("io.ktor:ktor-client-content-negotiation:2.3.6")
    implementation("io.ktor:ktor-client-logging:2.3.6")
    
    // Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.6")
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.5.0")
    
    // Logging
    implementation("ch.qos.logback:logback-classic:1.4.11")
    
    // Testing
    testImplementation("org.jetbrains.kotlin:kotlin-test")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("io.ktor:ktor-client-mock:2.3.6")
    testImplementation("io.mockk:mockk:1.13.8")
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(11)
    
    // Configuración para interoperabilidad con Java
    explicitApi() // Hace que las declaraciones de API sean explícitas (public, internal, etc.)
}

java {
    withJavadocJar()
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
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