plugins {
    kotlin("jvm")
    kotlin("plugin.serialization")
    id("com.google.devtools.ksp")
    application
}

application {
    mainClass.set("MainKt")
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":json-schema-annotations"))
    implementation("io.ktor:ktor-client-core:3.6.1")
    implementation("io.ktor:ktor-client-java:3.6.1")
    // Builds the Gemini request and decodes the reply in Main.kt; the tests also parse the generated schemas with it.
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    // Only for the library types in the fixtures, supported (LibraryEnums) or not (fixtures/unsupported).
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.8.0")

    ksp(project(":json-schema-ksp"))
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(17)
}

tasks.test {
    useJUnitPlatform()
}