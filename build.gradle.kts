import org.openapitools.generator.gradle.plugin.tasks.GenerateTask
plugins {
    java
    id("org.springframework.boot") version "3.4.2"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.openapi.generator") version "7.11.0"
}

group = "inet"
version = "0.1.0-SNAPSHOT"
val mapstructVersion = "1.6.3"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.mapstruct:mapstruct:$mapstructVersion")
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.openapitools:jackson-databind-nullable:0.2.3")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.0.2")

    annotationProcessor("org.mapstruct:mapstruct-processor:$mapstructVersion")

    runtimeOnly("com.h2database:h2")
    runtimeOnly("com.mysql:mysql-connector-j")

    testImplementation("io.rest-assured:spring-mock-mvc:5.5.0")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testAnnotationProcessor("org.mapstruct:mapstruct-processor:$mapstructVersion")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}

fun registerOpenApiGenerateTask(
        taskName: String,
        specFile: String,
        outputDirName: String,
        taskApiPackage: String,
        taskModelPackage: String,
        libraryName: String = "spring-boot",
        extraConfigOptions: Map<String, String> = emptyMap()) {
    tasks.register<GenerateTask>(taskName) {
        generatorName.set("spring")
        templateDir.set("$rootDir/specs/openapi/templates/$libraryName")
        inputSpec.set(specFile)
        outputDir.set(
                layout.buildDirectory
                        .dir("generated/sources/openapi/$outputDirName")
                        .get()
                        .asFile
                        .path)
        apiPackage.set(taskApiPackage)
        modelPackage.set(taskModelPackage)
        configOptions.set(
                mutableMapOf(
                                "dateLibrary" to "java8-localdatetime",
                                "library" to libraryName,
                                "interfaceOnly" to "true",
                                "useTags" to "true")
                        .apply { putAll(extraConfigOptions) })
        typeMappings.set(mapOf("time" to "java.time.LocalTime"))
        inputs.file(inputSpec)
        inputs.dir(templateDir)
        outputs.dir(outputDir)
        doFirst {
            delete(outputDir)
        }
    }
}

registerOpenApiGenerateTask(
        taskName = "mainOpenApiGenerate",
        specFile = "$rootDir/specs/openapi/inbound/main.yaml",
        outputDirName = "main",
        taskApiPackage = "inet.generated.bibliotheque.adapter.inbound.rest.api",
        taskModelPackage = "inet.generated.bibliotheque.adapter.inbound.rest.dto",
        extraConfigOptions =
                mapOf(
                        "skipDefaultInterface" to "true",
                        "useSpringBoot3" to "true"))

tasks.compileJava.get().dependsOn(tasks["mainOpenApiGenerate"])

sourceSets.main.get().java.srcDir(
        layout.buildDirectory
                .dir("generated/sources/openapi/main/src/main/java")
                .get()
                .asFile
                .path)
