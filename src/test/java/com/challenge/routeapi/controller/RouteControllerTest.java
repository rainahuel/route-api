package com.challenge.routeapi.controller;

import com.challenge.routeapi.model.Connection;
import com.challenge.routeapi.model.RouteResult;
import com.challenge.routeapi.service.CsvLoaderService;
import com.challenge.routeapi.service.RouteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RouteController.class)
class RouteControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private RouteService routeService;
    
    @MockBean
    private CsvLoaderService csvLoaderService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void testLoadConnectionsFromFile_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.csv", "text/csv", "R11;R12;20\nR12;R13;9".getBytes());
        
        List<Connection> connections = Arrays.asList(
            new Connection("R11", "R12", 20),
            new Connection("R12", "R13", 9)
        );
        
        when(csvLoaderService.loadConnectionsFromFile(any())).thenReturn(connections);
        when(routeService.getGraphSize()).thenReturn(3);
        
        mockMvc.perform(multipart("/api/load-connections/file")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Connections loaded successfully"))
                .andExpect(jsonPath("$.connectionsCount").value(2))
                .andExpect(jsonPath("$.locationsCount").value(3));
    }
    
    @Test
    void testLoadConnectionsFromFile_EmptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.csv", "text/csv", "".getBytes());
        
        mockMvc.perform(multipart("/api/load-connections/file")
                .file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("File is empty"));
    }
    
    @Test
    void testLoadConnectionsFromCsv_Success() throws Exception {
        String csvContent = "R11;R12;20\nR12;R13;9";
        
        List<Connection> connections = Arrays.asList(
            new Connection("R11", "R12", 20),
            new Connection("R12", "R13", 9)
        );
        
        when(csvLoaderService.loadConnectionsFromCsvContent(anyString())).thenReturn(connections);
        when(routeService.getGraphSize()).thenReturn(3);
        
        mockMvc.perform(post("/api/load-connections/csv")
                .contentType(MediaType.TEXT_PLAIN)
                .content(csvContent))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Connections loaded successfully"))
                .andExpect(jsonPath("$.connectionsCount").value(2));
    }
    
    @Test
    void testLoadConnectionsFromJson_Success() throws Exception {
        List<Connection> connections = Arrays.asList(
            new Connection("R11", "R12", 20),
            new Connection("R12", "R13", 9)
        );
        
        when(routeService.getGraphSize()).thenReturn(3);
        
        mockMvc.perform(post("/api/load-connections/json")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(connections)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Connections loaded successfully"))
                .andExpect(jsonPath("$.connectionsCount").value(2));
    }
    
    @Test
    void testFindFastestRoute_Success() throws Exception {
        RouteResult routeResult = new RouteResult(Arrays.asList("CP1", "CP2", "R20"), 74);
        
        when(routeService.findFastestRoute("CP1", "R20")).thenReturn(routeResult);
        
        mockMvc.perform(get("/api/route")
                .param("origin", "CP1")
                .param("destination", "R20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ruta").isArray())
                .andExpect(jsonPath("$.ruta[0]").value("CP1"))
                .andExpect(jsonPath("$.ruta[1]").value("CP2"))
                .andExpect(jsonPath("$.ruta[2]").value("R20"))
                .andExpect(jsonPath("$.tiempoTotal").value(74));
    }
    
    @Test
    void testFindFastestRoute_MissingOrigin() throws Exception {
        mockMvc.perform(get("/api/route")
                .param("destination", "R20"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Origin parameter is required"));
    }
    
    @Test
    void testFindFastestRoute_MissingDestination() throws Exception {
        mockMvc.perform(get("/api/route")
                .param("origin", "CP1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Destination parameter is required"));
    }
    
    @Test
    void testFindFastestRoute_LocationNotFound() throws Exception {
        when(routeService.findFastestRoute("INVALID", "R20"))
                .thenThrow(new IllegalArgumentException("Origin location not found: INVALID"));
        
        mockMvc.perform(get("/api/route")
                .param("origin", "INVALID")
                .param("destination", "R20"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Origin location not found: INVALID"));
    }
    
    @Test
    void testGetStatus() throws Exception {
        when(routeService.getGraphSize()).thenReturn(5);
        
        mockMvc.perform(get("/api/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("running"))
                .andExpect(jsonPath("$.locationsCount").value(5));
    }
}