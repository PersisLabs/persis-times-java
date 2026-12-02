import java.net.URI
import javax.inject.Inject
import java.security.MessageDigest

import com.vanniktech.maven.publish.JavaLibrary
import com.vanniktech.maven.publish.JavadocJar

plugins {
    `java-library`
    checkstyle
    id("com.vanniktech.maven.publish") version "0.37.0"
}

checkstyle {
    toolVersion = "14.5.0"
    maxWarnings = 0
}

java {
    // Kompilasi dengan JDK 25, tetapi bytecode & API dibatasi ke Java 17 (options.release) agar bisa dipakai di
    // Android, Spring Boot 3, dan server lama. Runtime test bisa diganti: ./gradlew test -PtestJava=17
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 17
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all,-serial,-dangling-doc-comments", "-Werror"))
}

tasks.withType<Javadoc>().configureEach {
    (options as StandardJavadocDocletOptions).apply {
        encoding = "UTF-8"
        addStringOption("Xdoclint:none", "-quiet")
    }
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("com.fasterxml.jackson.core:jackson-databind:2.23.0")
}

// Publikasi ke Maven Central (Central Portal): ./gradlew publishToMavenCentral
// Kredensial & kunci GPG dari env/properti: ORG_GRADLE_PROJECT_mavenCentralUsername, ..._mavenCentralPassword,
// ..._signingInMemoryKey (armored), ..._signingInMemoryKeyPassword. Tanpa kunci, artefak tidak ditandatangani
// (cukup untuk ./gradlew publishToMavenLocal).
mavenPublishing {
    publishToMavenCentral()
    if (providers.gradleProperty("signingInMemoryKey").isPresent) {
        signAllPublications()
    }
    configure(JavaLibrary(javadocJar = JavadocJar.Javadoc(), sourcesJar = true))
    coordinates(group.toString(), "persis-times", version.toString())
    pom {
        name = "persis-times"
        description = "Library hisab PERSIS TIMES untuk Java 17+ (juga Kotlin & Android): waktu salat, arah kiblat, " +
            "kalender Hijriah (MABIMS/WH/UQ/KHGT), hisab awal bulan, visibilitas hilal, gerhana Bulan & Matahari. " +
            "VSOP87D + ELPMPP02, paritas dengan package Dart persis_times."
        url = "https://github.com/PersisLabs/persis-times-java"
        inceptionYear = "2026"
        licenses {
            license {
                name = "MIT License"
                url = "https://opensource.org/licenses/MIT"
                distribution = "repo"
            }
        }
        developers {
            developer {
                id = "persislabs"
                name = "PersisLabs"
                url = "https://github.com/PersisLabs"
                organization = "PersisLabs"
                organizationUrl = "https://github.com/PersisLabs"
            }
            developer {
                id = "hendisantika"
                name = "Hendi Santika"
                email = "hendisantika@gmail.com"
                url = "https://github.com/hendisantika"
                organization = "PersisLabs"
                organizationUrl = "https://github.com/PersisLabs"
            }
        }
        scm {
            url = "https://github.com/PersisLabs/persis-times-java"
            connection = "scm:git:https://github.com/PersisLabs/persis-times-java.git"
            developerConnection = "scm:git:ssh://git@github.com/PersisLabs/persis-times-java.git"
        }
        issueManagement {
            system = "GitHub"
            url = "https://github.com/PersisLabs/persis-times-java/issues"
        }
    }
}

// Contoh README siap jalan (src/examples): tidak ikut jar library.
val examples: SourceSet = sourceSets.create("examples") {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

fun registerExamples(name: String, desc: String, vararg extra: String) = tasks.register<JavaExec>(name) {
    group = "documentation"
    description = desc
    classpath = examples.runtimeClasspath
    mainClass = "io.github.persislabs.persistimes.examples.ReadmeExamples"
    args(*extra)
    systemProperty("persis.projectDir", layout.projectDirectory.asFile.absolutePath)
    environment("TZ", "UTC")
    jvmArgs("-Duser.timezone=UTC", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8")
}

registerExamples("examples", "Jalankan src/examples dan perbarui blok Hasil di README.md")
val examplesCheck = registerExamples(
    "examplesCheck", "Pastikan README.md sinkron dengan output src/examples", "--check",
)
tasks.check { dependsOn(examplesCheck) }

// Fixture paritas dari https://github.com/PersisLabs/persis-times-fixtures, versi + sha256 dipin di
// src/test/fixtures.lock.json. Diunduh sekali ke build/fixtures/<versi>.
val fixturesLock = layout.projectDirectory.file("src/test/fixtures.lock.json")
val fixturesDir = layout.buildDirectory.dir("fixtures")

interface FileOps {
    @get:Inject
    val fs: FileSystemOperations

    @get:Inject
    val archives: ArchiveOperations
}

val fileOps = objects.newInstance<FileOps>()

val fetchFixtures = tasks.register("fetchFixtures") {
    group = "verification"
    description = "Unduh fixture paritas (versi + sha256 dipin di src/test/fixtures.lock.json)"
    inputs.file(fixturesLock)
    outputs.dir(fixturesDir)
    doLast {
        @Suppress("UNCHECKED_CAST")
        val lock = groovy.json.JsonSlurper().parse(fixturesLock.asFile) as Map<String, String>
        val out = fixturesDir.get().asFile
        val marker = out.resolve(".version")
        val want = "${lock["version"]} ${lock["sha256"]}"
        if (marker.isFile && marker.readText().trim() == want) {
            logger.lifecycle("Fixture ${lock["version"]} sudah terpasang di build/fixtures.")
            return@doLast
        }
        val url = "https://github.com/${lock["repo"]}/releases/download/${lock["version"]}/${lock["asset"]}"
        logger.lifecycle("Mengunduh $url")
        val bytes = URI(url).toURL().openStream().use { it.readBytes() }
        val sha = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        check(sha == lock["sha256"]) { "sha256 fixture tidak cocok: $sha (diharapkan ${lock["sha256"]})" }
        out.deleteRecursively()
        out.mkdirs()
        val tgz = temporaryDir.resolve(lock["asset"]!!)
        tgz.writeBytes(bytes)
        fileOps.fs.copy {
            from(fileOps.archives.tarTree(fileOps.archives.gzip(tgz))) { include("**/*.json") }
            into(out)
        }
        marker.writeText(want + "\n")
        logger.lifecycle("Fixture ${lock["version"]} → build/fixtures")
    }
}

tasks.test {
    dependsOn(fetchFixtures)
    providers.gradleProperty("testJava").orNull?.let { v ->
        javaLauncher = javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(v.toInt()) }
    }
    useJUnitPlatform()
    inputs.dir(fixturesDir).withPropertyName("fixtures")
    maxHeapSize = "1g"
    systemProperty("persis.fixtures", fixturesDir.get().asFile.absolutePath)
    systemProperty("persis.projectDir", layout.projectDirectory.asFile.absolutePath)
    environment("TZ", "UTC")
    testLogging {
        events("passed", "failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}
