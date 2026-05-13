plugins {
	java
	war
	id("org.springframework.boot") version "3.5.14"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "ru.ifmo.se"
version = "0.0.1-SNAPSHOT"
description = "Demo project for Spring Boot"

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
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("dev.snowdrop:narayana-spring-boot-starter:3.5.0")
	implementation("io.jsonwebtoken:jjwt-api:0.13.0")
	runtimeOnly("io.jsonwebtoken:jjwt-impl:0.13.0")
	runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.13.0")
	compileOnly("org.projectlombok:lombok")
	implementation("org.postgresql:postgresql")
	providedRuntime("org.springframework.boot:spring-boot-starter-tomcat")
	annotationProcessor("org.projectlombok:lombok")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
	archiveFileName.set("lab.jar")
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootWar>("bootWar") {
	archiveFileName.set("lab.war")
}

tasks.register<Copy>("deployWarToWildfly") {
	dependsOn(tasks.named("bootWar"))
	doFirst {
		delete(
			layout.projectDirectory.file("wildfly/deployments/lab.war.failed"),
			layout.projectDirectory.file("wildfly/deployments/lab.war.deployed"),
			layout.projectDirectory.file("wildfly/deployments/lab.war.isdeploying"),
			layout.projectDirectory.file("wildfly/deployments/lab.war.pending"),
			layout.projectDirectory.file("wildfly/deployments/lab.war.undeployed"),
		)
	}
	from(layout.buildDirectory.file("libs/lab.war"))
	into(layout.projectDirectory.dir("wildfly/deployments"))
}

tasks.register("assembleAndDeployWildfly") {
	group = "deployment"
	description = "Builds lab.war and copies it to wildfly/deployments for the dev WildFly container."
	dependsOn(tasks.named("deployWarToWildfly"))
}

tasks.withType<Test> {
	useJUnitPlatform()
}
