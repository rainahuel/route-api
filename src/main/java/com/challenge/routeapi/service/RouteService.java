package com.challenge.routeapi.service;

import com.challenge.routeapi.model.Connection;
import com.challenge.routeapi.model.Graph;
import com.challenge.routeapi.model.RouteResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class RouteService {
    
    private final Graph graph;
    
    public RouteService() {
        this.graph = new Graph();
    }
    
    public void loadConnections(List<Connection> connections) {
        log.info("Loading {} connections into graph", connections.size());
        graph.clear();
        
        for (Connection connection : connections) {
            graph.addConnection(
                connection.getStartLocation(),
                connection.getEndLocation(),
                connection.getTravelTime()
            );
        }
        
        log.info("Graph loaded with {} locations", graph.size());
    }
    
    public RouteResult findFastestRoute(String origin, String destination) {
        long startTime = System.currentTimeMillis();
        
        if (!graph.containsLocation(origin)) {
            throw new IllegalArgumentException("Origin location not found: " + origin);
        }
        
        if (!graph.containsLocation(destination)) {
            throw new IllegalArgumentException("Destination location not found: " + destination);
        }
        
        if (origin.equals(destination)) {
            return new RouteResult(List.of(origin), 0);
        }
        
        RouteResult result = dijkstra(origin, destination);
        
        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;
        
        log.info("Route calculation completed in {}ms for {} -> {}", 
                executionTime, origin, destination);
        
        if (executionTime > 300) {
            log.warn("Route calculation exceeded 300ms threshold: {}ms", executionTime);
        }
        
        return result;
    }
    
    private RouteResult dijkstra(String origin, String destination) {
        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<Node> priorityQueue = new PriorityQueue<>(Comparator.comparingInt(Node::getDistance));
        Set<String> visited = new HashSet<>();
        
        for (String location : graph.getAllLocations()) {
            distances.put(location, Integer.MAX_VALUE);
        }
        distances.put(origin, 0);
        priorityQueue.offer(new Node(origin, 0));
        
        while (!priorityQueue.isEmpty()) {
            Node current = priorityQueue.poll();
            String currentLocation = current.getLocation();
            
            if (visited.contains(currentLocation)) {
                continue;
            }
            
            visited.add(currentLocation);
            
            if (currentLocation.equals(destination)) {
                break;
            }
            
            for (String neighbor : graph.getNeighbors(currentLocation)) {
                if (!visited.contains(neighbor)) {
                    int travelTime = graph.getTravelTime(currentLocation, neighbor);
                    int newDistance = distances.get(currentLocation) + travelTime;
                    
                    if (newDistance < distances.get(neighbor)) {
                        distances.put(neighbor, newDistance);
                        previous.put(neighbor, currentLocation);
                        priorityQueue.offer(new Node(neighbor, newDistance));
                    }
                }
            }
        }
        
        if (distances.get(destination) == Integer.MAX_VALUE) {
            throw new IllegalArgumentException("No route found from " + origin + " to " + destination);
        }
        
        List<String> path = reconstructPath(previous, origin, destination);
        int totalTime = distances.get(destination);
        
        return new RouteResult(path, totalTime);
    }
    
    private List<String> reconstructPath(Map<String, String> previous, String origin, String destination) {
        List<String> path = new ArrayList<>();
        String current = destination;
        
        while (current != null) {
            path.add(current);
            current = previous.get(current);
        }
        
        Collections.reverse(path);
        
        if (!path.get(0).equals(origin)) {
            throw new IllegalStateException("Path reconstruction failed");
        }
        
        return path;
    }
    
    public int getGraphSize() {
        return graph.size();
    }
    
    private static class Node {
        private final String location;
        private final int distance;
        
        public Node(String location, int distance) {
            this.location = location;
            this.distance = distance;
        }
        
        public String getLocation() {
            return location;
        }
        
        public int getDistance() {
            return distance;
        }
    }
}