FROM eclipse-temurin:25-jdk AS builder

WORKDIR /workspace
COPY . .
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew
RUN --mount=type=cache,id=gradle-payments,target=/root/.gradle \
    ./gradlew :kpo_dz_4:payments-service:bootJar --no-daemon \
    && cp kpo_dz_4/payments-service/build/libs/payments-service.jar /tmp/application.jar

FROM eclipse-temurin:25-jre

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=builder /tmp/application.jar application.jar

EXPOSE 8083
ENTRYPOINT ["java", "-jar", "application.jar"]
