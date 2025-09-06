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
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}