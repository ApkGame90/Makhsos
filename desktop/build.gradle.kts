plugins {
    id("org.jetbrains.kotlin.jvm")
    application
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    kotlinOptions.jvmTarget = "17"
}

sourceSets["main"].resources.srcDir("../assets")

application {
    mainClass.set("com.lastwitness.desktop.MainKt")
}

dependencies {
    implementation(project(":core"))
}

// Fat jar used by the Windows distribution (shared game logic + Java2D front-end)
tasks.register<Jar>("fatJar") {
    archiveBaseName.set("TheLastWitness")
    archiveClassifier.set("")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    manifest { attributes["Main-Class"] = "com.lastwitness.desktop.MainKt" }
    from(sourceSets["main"].output)
    dependsOn(configurations.runtimeClasspath)
    from({ configurations.runtimeClasspath.get().filter { it.name.endsWith("jar") }.map { zipTree(it) } })
}
