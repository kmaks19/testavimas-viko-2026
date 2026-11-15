dependencies {
    implementation(project(":modules:user"))
    implementation(project(":modules:game"))
    implementation(project(":modules:cart"))

    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-hateoas")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.mapstruct:mapstruct:1.7.0.Beta1")

    runtimeOnly("org.postgresql:postgresql")
}