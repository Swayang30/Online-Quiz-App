
plugins {
    id("java")
    id("application")
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "com.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

javafx {
    version = "21"
    modules = listOf("javafx.controls", "javafx.fxml")
}

application {
    mainClass.set("com.example.onlinequizapp.Main")
}

dependencies {
    // MySQL JDBC Driver
    implementation("mysql:mysql-connector-java:8.0.33")

    // BCrypt for password hashing
    implementation("org.mindrot:jbcrypt:0.4")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}
