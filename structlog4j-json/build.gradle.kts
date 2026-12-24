plugins {
    id("structlog4j.java-library-convention")
}

val jsonVersion = providers.gradleProperty("jsonVersion")
val parssonVersion = providers.gradleProperty("parssonVersion")

dependencies {
    api(project(":structlog4j-api"))
    api(jsonVersion.map { "jakarta.json:jakarta.json-api:$it" })
    implementation(parssonVersion.map { "org.eclipse.parsson:parsson:$it" })
    testImplementation(project(":structlog4j-test"))
}
