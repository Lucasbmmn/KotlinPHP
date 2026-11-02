plugins {
    kotlin("jvm") version "2.4.20"
    application
}

group = "fr.lucasbmmn.kotlinphp"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("fr.lucasbmmn.kotlinphp.MainKt")
}

tasks.test {
    useJUnitPlatform()
}