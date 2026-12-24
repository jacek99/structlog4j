rootProject.name = "structlog4j"

include("structlog4j-api", "structlog4j-json", "structlog4j-yaml", "structlog4j-test")

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}
