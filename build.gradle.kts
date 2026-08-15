plugins {
	kotlin("jvm") version "2.4.10"
	`java-library`
	`maven-publish`
}

group = "dev.lyric.ktorm"
version = "1.0.0"

repositories {
	mavenCentral()
}

dependencies {
	api("org.ktorm:ktorm-core:4.2.1")
	compileOnly("org.xerial:sqlite-jdbc:3.53.2.1")
	compileOnly(kotlin("reflect"))
}

kotlin {
	jvmToolchain(25)
}

publishing {
	publications {
		create<MavenPublication>("maven") {
			from(components["java"])
		}
	}
}
