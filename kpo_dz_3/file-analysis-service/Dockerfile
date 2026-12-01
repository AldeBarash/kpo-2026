FROM eclipse-temurin:25-jdk AS builder

WORKDIR /workspace
COPY . .
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :kpo_dz_3:file-analysis-service:bootJar --no-daemon \
    && cp kpo_dz_3/file-analysis-service/build/libs/file-analysis-service.jar /tmp/application.jar

FROM eclipse-temurin:25-jre

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=builder /tmp/application.jar application.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "application.jar"]