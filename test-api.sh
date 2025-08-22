#!/bin/bash

echo "=== ROUTE API - DEMO COMPLETO ==="
echo

echo "1. Verificando estado de la API..."
curl -s http://localhost:8080/api/status | jq '.'
echo

echo "2. Cargando datos de conexiones desde archivo CSV..."
curl -s -X POST -F "file=@sample-data.csv" http://localhost:8080/api/load-connections/file | jq '.'
echo

echo "3. Verificando estado después de la carga..."
curl -s http://localhost:8080/api/status | jq '.'
echo

echo "4. Calculando ruta CP1 -> R20..."
curl -s "http://localhost:8080/api/route?origin=CP1&destination=R20" | jq '.'
echo

echo "5. Calculando ruta R11 -> R13..."
curl -s "http://localhost:8080/api/route?origin=R11&destination=R13" | jq '.'
echo

echo "6. Probando manejo de errores - ubicación inválida..."
curl -s "http://localhost:8080/api/route?origin=INVALID&destination=R20" | jq '.'
echo

echo "7. Probando carga de datos vía JSON..."
curl -s -X POST -H "Content-Type: application/json" \
  -d '[{"startLocation":"A","endLocation":"B","travelTime":10},{"startLocation":"B","endLocation":"C","travelTime":15}]' \
  http://localhost:8080/api/load-connections/json | jq '.'
echo

echo "8. Calculando ruta A -> C con nuevos datos..."
curl -s "http://localhost:8080/api/route?origin=A&destination=C" | jq '.'
echo

echo "=== DEMO COMPLETADO ==="