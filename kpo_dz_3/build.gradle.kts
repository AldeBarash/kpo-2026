plugins {
    base
}

tasks.named("check") {
    dependsOn(subprojects.map { "${it.path}:check" })
}