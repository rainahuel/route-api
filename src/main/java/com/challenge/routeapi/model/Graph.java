package com.challenge.routeapi.model;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Graph {
    private final Map<String, Map<String, Integer>> adjacencyList;
    
    public Graph() {
        this.adjacencyList = new ConcurrentHashMap<>();
    }
    
    public void addConnection(String start, String end, int time) {
        adjacencyList.computeIfAbsent(start, k -> new ConcurrentHashMap<>()).put(end, time);
        adjacencyList.putIfAbsent(end, new ConcurrentHashMap<>());
    }
    
    public Set<String> getNeighbors(String location) {
        return adjacencyList.getOrDefault(location, Collections.emptyMap()).keySet();
    }
    
    public int getTravelTime(String start, String end) {
        return adjacencyList.getOrDefault(start, Collections.emptyMap()).getOrDefault(end, Integer.MAX_VALUE);
    }
    
    public Set<String> getAllLocations() {
        return adjacencyList.keySet();
    }
    
    public boolean containsLocation(String location) {
        return adjacencyList.containsKey(location);
    }
    
    public void clear() {
        adjacencyList.clear();
    }
    
    public int size() {
        return adjacencyList.size();
    }
}