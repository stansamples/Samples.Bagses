repositories.mavenCentral()

plugins {
    kotlin("jvm")
}

tasks.register<JavaExec>("run") {
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "org.stansamples.bagses.AppKt"
}

dependencies {
    implementation("io.github.stanjavax:Javax.Bytes:0.3.4")
}
