# ---- Stage 1: Build ----
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline -DskipTests

COPY src ./src
RUN mvn -B clean package -DskipTests

# ---- Stage 2: Runtime ----
FROM eclipse-temurin:17-jre-jammy

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

RUN groupadd -r liquorlux && useradd -r -g liquorlux liquorlux

COPY --from=builder /app/target/alcohol-ecommerce-*.jar app.jar

RUN chown -R liquorlux:liquorlux /app
USER liquorlux

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD curl -fsS http://localhost:8080/api/categories/meta || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
