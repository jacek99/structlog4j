plugins {
    id("structlog4j.java-library-convention")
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
    // deterministic binding: the harness provider wins over the Logback provider on the test classpath
    systemProperty("slf4j.provider", "org.slf4j.impl.TestSLF4JServiceProvider")
}
