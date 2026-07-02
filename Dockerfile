# ============================================================
# Stage 1 : Build
# ============================================================
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app

COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn

RUN ./mvnw dependency:go-offline -B

COPY src ./src

RUN ./mvnw package -DskipTests -B

# ============================================================
# Stage 2 : Runtime
# ============================================================
FROM eclipse-temurin:17-jre-alpine AS runtime

WORKDIR /app

RUN addgroup -S artis && adduser -S artis -G artis

COPY --from=builder /app/target/*.jar app.jar

RUN chown artis:artis app.jar

USER artis

EXPOSE 8082

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8082/actuator/health/liveness || exit 1

# Le profil est injecte au runtime par le Deployment via SPRING_PROFILES_ACTIVE
# Cette image ne connait pas le profil — c'est le Deployment qui decide
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]