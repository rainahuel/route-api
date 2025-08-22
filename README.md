# Route API - Desafío Técnico

API REST desarrollada en Java 17 con Spring Boot para calcular la ruta más rápida entre ubicaciones.

## Características

- **Carga de datos flexible**: Soporta archivos CSV, contenido CSV plano y JSON
- **Algoritmo optimizado**: Implementa Dijkstra para encontrar rutas más rápidas
- **Alta performance**: Cálculos en menos de 300ms
- **Escalable**: Soporta hasta 10,000 conexiones sin degradación
- **Robusta**: Incluye validaciones, manejo de errores y logs
- **Dockerizada**: Imagen Docker lista para producción

## API Endpoints

### 1. Cargar conexiones desde archivo CSV
```bash
POST /api/load-connections/file
Content-Type: multipart/form-data

curl -X POST -F "file=@sample-data.csv" http://localhost:8080/api/load-connections/file
```

### 2. Cargar conexiones desde contenido CSV
```bash
POST /api/load-connections/csv
Content-Type: text/plain

curl -X POST -H "Content-Type: text/plain" \
  -d "R11;R12;20
R12;R13;9
CP1;CP2;7" \
  http://localhost:8080/api/load-connections/csv
```

### 3. Cargar conexiones desde JSON
```bash
POST /api/load-connections/json
Content-Type: application/json

curl -X POST -H "Content-Type: application/json" \
  -d '[{"startLocation":"R11","endLocation":"R12","travelTime":20}]' \
  http://localhost:8080/api/load-connections/json
```

### 4. Calcular ruta más rápida
```bash
GET /api/route?origin=CP1&destination=R20

curl "http://localhost:8080/api/route?origin=CP1&destination=R20"
```

**Respuesta esperada:**
```json
{
  "ruta": ["CP1", "CP2", "R20"],
  "tiempoTotal": 74
}
```

### 5. Estado del servicio
```bash
GET /api/status

curl http://localhost:8080/api/status
```

## Ejecución

### Requisitos
- Java 17+
- Maven 3.6+
- Docker (opcional)

### Ejecutar localmente
```bash
mvn spring-boot:run

mvn clean package
java -jar target/route-api-1.0.0.jar
```

### Ejecutar con Docker
```bash
./docker-build.sh

mvn clean package -DskipTests
docker build -t route-api:latest .
docker run -p 8080:8080 route-api:latest
```

## Pruebas

```bash
mvn test

mvn test jacoco:report
```

## Ejemplo de uso completo

1. **Cargar datos de ejemplo:**
```bash
curl -X POST -F "file=@sample-data.csv" http://localhost:8080/api/load-connections/file
```

2. **Calcular rutas:**
```bash
curl "http://localhost:8080/api/route?origin=CP1&destination=R20"

curl "http://localhost:8080/api/route?origin=R11&destination=R13"
```

## Estructura del proyecto

```
src/
├── main/java/com/challenge/routeapi/
│   ├── RouteApiApplication.java
│   ├── controller/
│   │   └── RouteController.java
│   ├── service/
│   │   ├── RouteService.java
│   │   └── CsvLoaderService.java
│   └── model/
│       ├── Connection.java
│       ├── RouteResult.java
│       └── Graph.java
└── test/
```

## Tecnologías utilizadas

- **Java 17**: Lenguaje principal
- **Spring Boot 3.2**: Framework web
- **Apache Commons CSV**: Procesamiento de archivos CSV
- **JUnit 5**: Framework de pruebas
- **Lombok**: Reducción de código boilerplate
- **Maven**: Gestión de dependencias
- **Docker**: Containerización

## Consideraciones de rendimiento

- **Estructura de datos eficiente**: Usa ConcurrentHashMap para thread-safety
- **Algoritmo optimizado**: Dijkstra con PriorityQueue para O(V log V + E)
- **Carga rápida**: Parser CSV optimizado con Apache Commons
- **Memoria eficiente**: Grafo implementado con listas de adyacencia