plugins {
    id("structlog4j.java-library-convention")
}

val slf4jVersion = providers.gradleProperty("slf4jVersion")

dependencies {
    api(slf4jVersion.map { "org.slf4j:slf4j-api:$it" })
    testImplementation(project(":structlog4j-test"))
}
