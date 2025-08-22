package com.challenge.routeapi.service;

import com.challenge.routeapi.model.Connection;
import com.challenge.routeapi.model.RouteResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RouteServiceTest {
    
    private RouteService routeService;
    
    @BeforeEach
    void setUp() {
        routeService = new RouteService();
        
        List<Connection> connections = Arrays.asList(
            new Connection("R11", "R12", 20),
            new Connection("R12", "R13", 9),
            new Connection("R13", "R12", 11),
            new Connection("R13", "R20", 9),
            new Connection("R20", "R13", 11),
            new Connection("CP1", "R11", 84),
            new Connection("R11", "CP1", 92),
            new Connection("CP1", "CP2", 7),
            new Connection("CP2", "CP1", 10),
            new Connection("CP2", "R20", 67),
            new Connection("R20", "CP2", 60)
        );
        
        routeService.loadConnections(connections);
    }
    
    @Test
    void testFindFastestRoute_CP1_to_R20() {
        RouteResult result = routeService.findFastestRoute("CP1", "R20");
        
        assertEquals(Arrays.asList("CP1", "CP2", "R20"), result.getRuta());
        assertEquals(74, result.getTiempoTotal());
    }
    
    @Test
    void testFindFastestRoute_R11_to_R13() {
        RouteResult result = routeService.findFastestRoute("R11", "R13");
        
        assertEquals(Arrays.asList("R11", "R12", "R13"), result.getRuta());
        assertEquals(29, result.getTiempoTotal());
    }
    
    @Test
    void testFindFastestRoute_SameLocation() {
        RouteResult result = routeService.findFastestRoute("CP1", "CP1");
        
        assertEquals(Arrays.asList("CP1"), result.getRuta());
        assertEquals(0, result.getTiempoTotal());
    }
    
    @Test
    void testFindFastestRoute_InvalidOrigin() {
        assertThrows(IllegalArgumentException.class, 
            () -> routeService.findFastestRoute("INVALID", "CP1"));
    }
    
    @Test
    void testFindFastestRoute_InvalidDestination() {
        assertThrows(IllegalArgumentException.class, 
            () -> routeService.findFastestRoute("CP1", "INVALID"));
    }
    
    @Test
    void testFindFastestRoute_Performance() {
        long startTime = System.currentTimeMillis();
        
        RouteResult result = routeService.findFastestRoute("CP1", "R20");
        
        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;
        
        assertNotNull(result);
        assertTrue(executionTime < 300, 
            "Route calculation should complete in less than 300ms, took: " + executionTime + "ms");
    }
    
    @Test
    void testLoadConnections() {
        List<Connection> newConnections = Arrays.asList(
            new Connection("A", "B", 10),
            new Connection("B", "C", 15)
        );
        
        routeService.loadConnections(newConnections);
        
        assertEquals(3, routeService.getGraphSize());
        
        RouteResult result = routeService.findFastestRoute("A", "C");
        assertEquals(Arrays.asList("A", "B", "C"), result.getRuta());
        assertEquals(25, result.getTiempoTotal());
    }
}