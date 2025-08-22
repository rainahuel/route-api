FROM openjdk:17-jdk-slim

LABEL maintainer="Route API"
LABEL description="API REST para calcular rutas más rápidas entre ubicaciones"

WORKDIR /app

COPY target/route-api-1.0.0.jar app.jar

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:8080/api/status || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]