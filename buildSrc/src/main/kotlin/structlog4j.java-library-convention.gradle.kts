import com.github.spotbugs.snom.Confidence
import com.github.spotbugs.snom.Effort
import com.github.spotbugs.snom.SpotBugsTask
import org.gradle.external.javadoc.StandardJavadocDocletOptions
import java.util.zip.ZipFile

plugins {
    `java-library`
    id("com.github.spotbugs")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
    // sources/javadoc jars are owned by the publishing plugin (applied in structlog4j-api) —
    // withSourcesJar()/withJavadocJar() here would produce the same archives twice
}

val lombokVersion = providers.gradleProperty("lombokVersion")

dependencies {
    compileOnly(lombokVersion.map { "org.projectlombok:lombok:$it" })
    annotationProcessor(lombokVersion.map { "org.projectlombok:lombok:$it" })
    testCompileOnly(lombokVersion.map { "org.projectlombok:lombok:$it" })
    testAnnotationProcessor(lombokVersion.map { "org.projectlombok:lombok:$it" })
    spotbugsPlugins("com.h3xstream.findsecbugs:findsecbugs-plugin:1.14.0")
}

spotbugs {
    effort = Effort.MAX
    reportLevel = Confidence.LOW
    includeFilter = rootProject.file("findBugsIncludeFilter.xml")
    excludeFilter = rootProject.file("findBugsExcludeFilter.xml")
}

tasks.withType<SpotBugsTask>().configureEach {
    reports {
        create("xml") { required = true }
        create("html") { required = true }
    }
}

tasks.withType<Javadoc>().configureEach {
    (options as StandardJavadocDocletOptions).addStringOption("Xdoclint:all,-missing", "-quiet")
}

// guards the toolchain pin above: the published jar must stay Java 17 bytecode (major version 61)
val verifyJava17Bytecode = tasks.register("verifyJava17Bytecode") {
    val jarFile = tasks.named<Jar>("jar").flatMap { it.archiveFile }
    inputs.file(jarFile)
    doLast {
        val major = ZipFile(jarFile.get().asFile).use { zip ->
            val classEntry = zip.entries().asSequence().first { it.name.endsWith(".class") }
            val header = zip.getInputStream(classEntry).use { it.readNBytes(8) }
            ((header[6].toInt() and 0xFF) shl 8) or (header[7].toInt() and 0xFF)
        }
        check(major == 61) { "Expected Java 17 bytecode (major version 61), found major version $major" }
    }
}

tasks.named("check") { dependsOn(verifyJava17Bytecode) }
