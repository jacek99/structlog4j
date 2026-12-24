plugins {
    id("structlog4j.java-library-convention")
}

val junitVersion = providers.gradleProperty("junitVersion")

dependencies {
    api(project(":structlog4j-api"))
    api(project(":structlog4j-json"))
    api(junitVersion.map { "junit:junit:$it" })
}
