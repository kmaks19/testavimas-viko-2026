# syntax=docker/dockerfile:1

# ---- Build stage: sukompiliuoja Spring Boot jar su Gradle wrapper ----
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

# Pirma tik build failai, kad Gradle distribucija ir priklausomybės būtų kešuojamos
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
COPY app/build.gradle.kts app/
COPY modules/game/build.gradle.kts modules/game/
COPY modules/user/build.gradle.kts modules/user/
COPY modules/order/build.gradle.kts modules/order/
COPY modules/cart/build.gradle.kts modules/cart/
RUN chmod +x gradlew

# Tada išeities kodas
COPY app/src app/src
COPY modules/game/src modules/game/src
COPY modules/user/src modules/user/src
COPY modules/order/src modules/order/src
COPY modules/cart/src modules/cart/src

RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :app:bootJar --no-daemon -x test

# ---- Runtime stage: tik JRE ir jar ----
FROM eclipse-temurin:25-jre
WORKDIR /app

RUN groupadd --system spring && useradd --system --gid spring spring
COPY --from=build /workspace/app/build/libs/app.jar app.jar
USER spring

EXPOSE 9015
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
