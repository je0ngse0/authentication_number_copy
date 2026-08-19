plugins {
    kotlin("jvm") version "2.1.21"
    application
}

group = "kr.co.codeclip"
version = "1.0.0"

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

val packageOutput = layout.buildDirectory.dir("package")
val installedDistribution = layout.buildDirectory.dir("install/codeclip")

tasks.register<Exec>("packageApp") {
    group = "distribution"
    description = "IntelliJ 없이 실행할 수 있는 macOS CodeClip.app을 만듭니다."
    dependsOn(tasks.named("installDist"))

    doFirst {
        delete(packageOutput.map { it.dir("CodeClip.app") })
    }

    commandLine(
        "jpackage",
        "--type", "app-image",
        "--name", "CodeClip",
        "--app-version", project.version.toString(),
        "--vendor", "CodeClip",
        "--input", installedDistribution.map { it.dir("lib").asFile.absolutePath }.get(),
        "--main-jar", "codeclip-${project.version}.jar",
        "--main-class", "kr.co.codeclip.CodeClipAppKt",
        "--dest", packageOutput.get().asFile.absolutePath,
        "--java-options", "-Dapple.awt.UIElement=true",
        "--mac-package-identifier", "kr.co.codeclip"
    )
}
