plugins {
    kotlin("jvm") version "2.2.10"
}

group = "com.github.davenathanael.meterlog"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.7.1")
    implementation("org.apache.commons:commons-csv:1.5")

    // SQL/database
    implementation("com.h2database:h2:2.2.224")
    implementation("org.jetbrains.exposed:exposed-core:1.0.0-rc-1")
    implementation("org.jetbrains.exposed:exposed-jdbc:1.0.0-rc-1")
    implementation("org.jetbrains.exposed:exposed-kotlin-datetime:1.0.0-rc-1")
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}