package com.challenge.routeapi.service;

import com.challenge.routeapi.model.Connection;
import com.challenge.routeapi.model.Graph;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class CsvLoaderService {
    
    public List<Connection> loadConnectionsFromFile(MultipartFile file) throws IOException {
        log.info("Loading connections from file: {}", file.getOriginalFilename());
        
        List<Connection> connections = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            
            CSVFormat csvFormat = CSVFormat.DEFAULT
                    .builder()
                    .setDelimiter(';')
                    .setSkipHeaderRecord(false)
                    .build();
            
            CSVParser csvParser = csvFormat.parse(reader);
            
            for (CSVRecord record : csvParser) {
                if (record.size() >= 3) {
                    try {
                        String startLocation = record.get(0).trim();
                        String endLocation = record.get(1).trim();
                        int travelTime = Integer.parseInt(record.get(2).trim());
                        
                        connections.add(new Connection(startLocation, endLocation, travelTime));
                    } catch (NumberFormatException e) {
                        log.warn("Invalid travel time in record: {}", record);
                    }
                } else {
                    log.warn("Invalid record format: {}", record);
                }
            }
        }
        
        log.info("Loaded {} connections from file", connections.size());
        return connections;
    }
    
    public List<Connection> loadConnectionsFromCsvContent(String csvContent) {
        log.info("Loading connections from CSV content");
        
        List<Connection> connections = new ArrayList<>();
        String[] lines = csvContent.split("\n");
        
        for (String line : lines) {
            line = line.trim();
            if (!line.isEmpty()) {
                String[] parts = line.split(";");
                if (parts.length >= 3) {
                    try {
                        String startLocation = parts[0].trim();
                        String endLocation = parts[1].trim();
                        int travelTime = Integer.parseInt(parts[2].trim());
                        
                        connections.add(new Connection(startLocation, endLocation, travelTime));
                    } catch (NumberFormatException e) {
                        log.warn("Invalid travel time in line: {}", line);
                    }
                } else {
                    log.warn("Invalid line format: {}", line);
                }
            }
        }
        
        log.info("Loaded {} connections from CSV content", connections.size());
        return connections;
    }
}