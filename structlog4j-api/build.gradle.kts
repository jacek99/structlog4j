plugins {
    id("structlog4j.java-library-convention")
    id("com.vanniktech.maven.publish") version "0.37.0"
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    pom {
        name = "StructLog4J"
        description = "Structured logging for Java, on top of the SLF4J API. Designed to generate easily parsable log messages for consumption in services such as LogStash, Splunk, ElasticSearch, etc."
        url = "https://github.com/jacek99/structlog4j"
        licenses {
            license {
                name = "MIT License"
                url = "https://opensource.org/licenses/MIT"
            }
        }
        developers {
            developer {
                id = "jacek99"
                name = "Jacek Furmankiewicz"
                email = "jacek99@gmail.com"
                url = "https://github.com/jacek99"
            }
        }
        scm {
            url = "https://github.com/jacek99/structlog4j"
            connection = "scm:git:git://github.com/jacek99/structlog4j.git"
            developerConnection = "scm:git:ssh://git@github.com/jacek99/structlog4j.git"
        }
    }
}

val slf4jVersion = providers.gradleProperty("slf4jVersion")
val junitVersion = providers.gradleProperty("junitVersion")
val logbackVersion = providers.gradleProperty("logbackVersion")
val logstashEncoderVersion = providers.gradleProperty("logstashEncoderVersion")
val yamlVersion = providers.gradleProperty("yamlVersion")

dependencies {
    api(slf4jVersion.map { "org.slf4j:slf4j-api:$it" })
    testImplementation(junitVersion.map { "junit:junit:$it" })
    // test scope only: the published artifact must not depend on a logging backend
    testImplementation(logbackVersion.map { "ch.qos.logback:logback-classic:$it" })
    testImplementation(logstashEncoderVersion.map { "net.logstash.logback:logstash-logback-encoder:$it" })
    testImplementation(yamlVersion.map { "org.yaml:snakeyaml:$it" })
}

tasks.test {
    // deterministic binding: the harness provider wins over the Logback provider on the test classpath;
    // the ClassNotFoundException stack trace from Gradle's own test-worker bootstrap is expected noise —
    // that classloader cannot see the test classpath, while the tests below bind the harness provider and pass
    systemProperty("slf4j.provider", "org.slf4j.impl.TestSLF4JServiceProvider")
}
