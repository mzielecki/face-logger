plugins {
    application
    java
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.openpnp:opencv:4.9.0-0")
}

application {
    mainClass.set("com.capture.Main")
}
