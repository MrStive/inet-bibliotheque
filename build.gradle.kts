import org.openapitools.generator.gradle.plugin.tasks.GenerateTask
import org.gradle.process.ExecOperations
import javax.inject.Inject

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
    create("cucumberRuntime") {
        extendsFrom(
                configurations.testImplementation.get(),
                configurations.testRuntimeOnly.get(),
                configurations.runtimeOnly.get())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.mapstruct:mapstruct:$mapstructVersion")

    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.openapitools:jackson-databind-nullable:0.2.3")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.0.2")

    annotationProcessor("org.mapstruct:mapstruct-processor:$mapstructVersion")

    runtimeOnly("com.h2database:h2")
    runtimeOnly("com.mysql:mysql-connector-j")

    testImplementation("io.cucumber:cucumber-core:7.12.1")
    testImplementation("io.cucumber:cucumber-java:7.12.1")
    testImplementation("io.cucumber:cucumber-java8:7.12.1")
    testImplementation("io.cucumber:cucumber-spring:7.12.1")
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

tasks.register("e2eTest") {
    dependsOn("assemble", "testClasses")
    val injected = project.objects.newInstance<InjectedExecOps>()
    doLast {
        injected.execOps.javaexec {
            mainClass.set("io.cucumber.core.cli.Main")
            classpath =
                    configurations["cucumberRuntime"] +
                            sourceSets.main.get().output +
                            sourceSets.test.get().output
            args =
                    listOf(
                            "--plugin",
                            "html:build/cucumber-reports/html/index.html",
                            "--plugin",
                            "json:build/cucumber-reports/json/cucumber.json",
                            "--plugin",
                            "junit:build/cucumber-reports/json/cucumber.xml",
                            "--tags",
                            "not @Disabled",
                            "--glue",
                            "inet.bibliotheque.e2e",
                            "src/test/resources/inet/bibliotheque/e2e/features")
        }
    }
}

interface InjectedExecOps {
    @get:Inject val execOps: ExecOperations
}
