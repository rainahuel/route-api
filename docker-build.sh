#!/bin/bash

echo "Building Route API application..."

mvn clean package -DskipTests

if [ $? -eq 0 ]; then
    echo "Building Docker image..."
    docker build -t route-api:latest .
    
    if [ $? -eq 0 ]; then
        echo "Docker image built successfully!"
        echo "To run the application:"
        echo "docker run -p 8080:8080 route-api:latest"
    else
        echo "Docker build failed!"
        exit 1
    fi
else
    echo "Maven build failed!"
    exit 1
fi