plugins {
  java
}

group = "com.juliewoolie"

repositories {
  mavenCentral()
  maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
  compileOnly("io.papermc.paper:paper-api:1.21.7-R0.1-SNAPSHOT")
  testImplementation("io.papermc.paper:paper-api:1.21.7-R0.1-SNAPSHOT")

  // Test dependencies
  testImplementation("org.junit.jupiter:junit-jupiter-api:5.10.3")
  testImplementation("org.junit.jupiter:junit-jupiter-engine:5.10.3")

  testRuntimeOnly("org.junit.platform:junit-platform-launcher")

  testImplementation("org.slf4j:slf4j-api:2.0.13")
  testImplementation("org.slf4j:slf4j-simple:2.0.13")
}


tasks {
  test {
    useJUnitPlatform()
    systemProperty("org.slf4j.simpleLogger.defaultLogLevel", "trace")
    systemProperty("joml.format", "false")
  }
  compileJava {
    options.release = 21
    options.encoding = Charsets.UTF_8.name()
  }
  javadoc {
    options.encoding = Charsets.UTF_8.name()
  }
}