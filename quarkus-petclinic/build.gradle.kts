plugins {
    java
    id("io.quarkus")
}

group = "com.quasient.pal.examples"
version = "0.1.0"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenLocal()
    mavenCentral()
}

val quarkusPlatformGroupId: String by project
val quarkusPlatformArtifactId: String by project
val quarkusPlatformVersion: String by project

configurations {
    create("aspectjTools")
    create("aspect")
}

dependencies {
    implementation(enforcedPlatform("${quarkusPlatformGroupId}:${quarkusPlatformArtifactId}:${quarkusPlatformVersion}"))
    implementation("io.quarkus:quarkus-rest-jackson")
    implementation("io.quarkus:quarkus-hibernate-orm-panache")
    implementation("io.quarkus:quarkus-jdbc-h2")
    implementation("io.quarkus:quarkus-hibernate-validator")
    implementation("org.aspectj:aspectjrt:1.9.24")
    implementation("io.quasient.pal:pal-weave:1.0.0")

    testImplementation("io.quarkus:quarkus-junit5")
    testImplementation("io.rest-assured:rest-assured")

    add("aspectjTools", "org.aspectj:aspectjtools:1.9.24")
    add("aspect", "io.quasient.pal:pal-weave:1.0.0")
}

// PAL AspectJ weaving — runs after tests so unit tests use unwoven classes.
// To skip weaving: ./gradlew build -x weaveClasses
tasks.register<JavaExec>("weaveClasses") {
    dependsOn("classes")
    mustRunAfter("test")
    mainClass.set("org.aspectj.tools.ajc.Main")
    classpath = configurations["aspectjTools"]
    args = listOf(
        "-inpath", sourceSets["main"].output.classesDirs.asPath,
        "-aspectpath", configurations["aspect"].asPath,
        "-d", sourceSets["main"].java.destinationDirectory.get().asFile.path,
        "-classpath", sourceSets["main"].compileClasspath.asPath,
        "-source", "17",
        "-target", "17",
    )
}

tasks.named("quarkusBuild") {
    dependsOn("weaveClasses")
}
