import java.net.URI
import javax.inject.Inject
import java.security.MessageDigest

plugins {
    `java-library`
    checkstyle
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
    withSourcesJar()
    withJavadocJar()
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
