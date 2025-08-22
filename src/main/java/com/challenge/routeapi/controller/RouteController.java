package com.challenge.routeapi.controller;

import com.challenge.routeapi.model.Connection;
import com.challenge.routeapi.model.RouteResult;
import com.challenge.routeapi.service.CsvLoaderService;
import com.challenge.routeapi.service.RouteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RouteController {
    
    private final RouteService routeService;
    private final CsvLoaderService csvLoaderService;
    
    @PostMapping("/load-connections/file")
    public ResponseEntity<Map<String, Object>> loadConnectionsFromFile(
            @RequestParam("file") MultipartFile file) {
        
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "File is empty"));
            }
            
            if (!file.getOriginalFilename().toLowerCase().endsWith(".csv")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "File must be a CSV file"));
            }
            
            List<Connection> connections = csvLoaderService.loadConnectionsFromFile(file);
            routeService.loadConnections(connections);
            
            return ResponseEntity.ok(Map.of(
                    "message", "Connections loaded successfully",
                    "connectionsCount", connections.size(),
                    "locationsCount", routeService.getGraphSize()
            ));
            
        } catch (IOException e) {
            log.error("Error loading connections from file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error reading file: " + e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error loading connections", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Unexpected error: " + e.getMessage()));
        }
    }
    
    @PostMapping("/load-connections/csv")
    public ResponseEntity<Map<String, Object>> loadConnectionsFromCsv(
            @RequestBody String csvContent) {
        
        try {
            if (csvContent == null || csvContent.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "CSV content is empty"));
            }
            
            List<Connection> connections = csvLoaderService.loadConnectionsFromCsvContent(csvContent);
            routeService.loadConnections(connections);
            
            return ResponseEntity.ok(Map.of(
                    "message", "Connections loaded successfully",
                    "connectionsCount", connections.size(),
                    "locationsCount", routeService.getGraphSize()
            ));
            
        } catch (Exception e) {
            log.error("Error loading connections from CSV content", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error processing CSV: " + e.getMessage()));
        }
    }
    
    @PostMapping("/load-connections/json")
    public ResponseEntity<Map<String, Object>> loadConnectionsFromJson(
            @RequestBody List<Connection> connections) {
        
        try {
            if (connections == null || connections.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Connections list is empty"));
            }
            
            routeService.loadConnections(connections);
            
            return ResponseEntity.ok(Map.of(
                    "message", "Connections loaded successfully",
                    "connectionsCount", connections.size(),
                    "locationsCount", routeService.getGraphSize()
            ));
            
        } catch (Exception e) {
            log.error("Error loading connections from JSON", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error processing connections: " + e.getMessage()));
        }
    }
    
    @GetMapping("/route")
    public ResponseEntity<?> findFastestRoute(
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination) {
        
        try {
            if (origin == null || origin.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Origin parameter is required"));
            }
            
            if (destination == null || destination.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Destination parameter is required"));
            }
            
            RouteResult result = routeService.findFastestRoute(
                    origin.trim(), destination.trim());
            
            return ResponseEntity.ok(result);
            
        } catch (IllegalArgumentException e) {
            log.warn("Route calculation error: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error calculating route", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error calculating route: " + e.getMessage()));
        }
    }
    
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        return ResponseEntity.ok(Map.of(
                "status", "running",
                "locationsCount", routeService.getGraphSize()
        ));
    }
}