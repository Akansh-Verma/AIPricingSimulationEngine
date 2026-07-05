# Multi-stage build for Railway / Docker deployment
FROM maven:3.9-eclipse-temurin-21-alpine AS build

WORKDIR /app

# Cache dependencies
COPY pom.xml .
COPY common/pom.xml common/
COPY pricing-ingestion-service/pom.xml pricing-ingestion-service/
COPY pricing-comparison-service/pom.xml pricing-comparison-service/
RUN mvn -pl pricing-ingestion-service -am dependency:go-offline -B

COPY common/src common/src
COPY pricing-ingestion-service/src pricing-ingestion-service/src

RUN mvn -pl pricing-ingestion-service -am package -DskipTests -B

# Runtime image
FROM eclipse-temurin:21-jre-alpine

RUN apk add --no-cache wget \
    && addgroup -S spring && adduser -S spring -G spring \
    && mkdir -p /data/uploads \
    && chown -R spring:spring /data/uploads

WORKDIR /app

COPY --from=build /app/pricing-ingestion-service/target/pricing-ingestion-service-*.jar app.jar
RUN chown spring:spring app.jar

USER spring

ENV SPRING_PROFILES_ACTIVE=prod
ENV PRICING_STORAGE_BASE_PATH=/data/uploads

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:${PORT:-8080}/actuator/health || exit 1

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
