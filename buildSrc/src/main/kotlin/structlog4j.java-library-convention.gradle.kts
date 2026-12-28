import com.github.spotbugs.snom.Confidence
import com.github.spotbugs.snom.Effort
import com.github.spotbugs.snom.SpotBugsTask
import org.gradle.external.javadoc.StandardJavadocDocletOptions

plugins {
    `java-library`
    id("com.github.spotbugs")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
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
