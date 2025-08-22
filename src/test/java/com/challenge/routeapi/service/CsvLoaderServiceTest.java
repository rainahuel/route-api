package com.challenge.routeapi.service;

import com.challenge.routeapi.model.Connection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvLoaderServiceTest {
    
    private CsvLoaderService csvLoaderService;
    
    @BeforeEach
    void setUp() {
        csvLoaderService = new CsvLoaderService();
    }
    
    @Test
    void testLoadConnectionsFromFile() throws IOException {
        String csvContent = "R11;R12;20\nR12;R13;9\nCP1;CP2;7";
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.csv", "text/csv", csvContent.getBytes());
        
        List<Connection> connections = csvLoaderService.loadConnectionsFromFile(file);
        
        assertEquals(3, connections.size());
        
        assertEquals("R11", connections.get(0).getStartLocation());
        assertEquals("R12", connections.get(0).getEndLocation());
        assertEquals(20, connections.get(0).getTravelTime());
        
        assertEquals("R12", connections.get(1).getStartLocation());
        assertEquals("R13", connections.get(1).getEndLocation());
        assertEquals(9, connections.get(1).getTravelTime());
        
        assertEquals("CP1", connections.get(2).getStartLocation());
        assertEquals("CP2", connections.get(2).getEndLocation());
        assertEquals(7, connections.get(2).getTravelTime());
    }
    
    @Test
    void testLoadConnectionsFromCsvContent() {
        String csvContent = "R11;R12;20\nR12;R13;9\nCP1;CP2;7";
        
        List<Connection> connections = csvLoaderService.loadConnectionsFromCsvContent(csvContent);
        
        assertEquals(3, connections.size());
        
        assertEquals("R11", connections.get(0).getStartLocation());
        assertEquals("R12", connections.get(0).getEndLocation());
        assertEquals(20, connections.get(0).getTravelTime());
    }
    
    @Test
    void testLoadConnectionsFromCsvContent_WithEmptyLines() {
        String csvContent = "R11;R12;20\n\nR12;R13;9\n\nCP1;CP2;7\n";
        
        List<Connection> connections = csvLoaderService.loadConnectionsFromCsvContent(csvContent);
        
        assertEquals(3, connections.size());
    }
    
    @Test
    void testLoadConnectionsFromCsvContent_WithInvalidLines() {
        String csvContent = "R11;R12;20\nINVALID_LINE\nR12;R13;9\nR11;INVALID_TIME\nCP1;CP2;7";
        
        List<Connection> connections = csvLoaderService.loadConnectionsFromCsvContent(csvContent);
        
        assertEquals(3, connections.size());
    }
    
    @Test
    void testLoadConnectionsFromFile_EmptyFile() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.csv", "text/csv", "".getBytes());
        
        List<Connection> connections = csvLoaderService.loadConnectionsFromFile(file);
        
        assertTrue(connections.isEmpty());
    }
}