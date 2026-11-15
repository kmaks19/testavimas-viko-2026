plugins {
    id("org.springframework.boot")
}

springBoot {
    mainClass.set("lt.viko.eif.kmakselis.finalproject.FinalprojectApplication")
}

dependencies {
    implementation(project(":modules:game"))
    implementation(project(":modules:user"))
    implementation(project(":modules:order"))
    implementation(project(":modules:cart"))

    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    // Swagger UI
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.3")

    implementation("org.springframework.boot:spring-boot-starter-security")
}
