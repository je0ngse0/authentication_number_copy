plugins {
    kotlin("jvm") version "2.1.21"
    application
}

group = "kr.co.codeclip"
version = "0.1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.xerial:sqlite-jdbc:3.50.3.0")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("kr.co.codeclip.CodeClipAppKt")
}

tasks.test {
    useJUnitPlatform()
}

