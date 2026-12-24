plugins {
    id("structlog4j.java-library-convention")
}

val yamlVersion = providers.gradleProperty("yamlVersion")

dependencies {
    api(project(":structlog4j-api"))
    implementation(yamlVersion.map { "org.yaml:snakeyaml:$it" })
    testImplementation(project(":structlog4j-test"))
}
