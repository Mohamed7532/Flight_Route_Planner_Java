package algorithms;

import graph.FlightGraph;
import model.Flight;

import java.util.*;

/**
 * Enhanced DFSTraversal.java
 * 
 * Improved DFS with detailed output metrics:
 *   - Visit order with timestamps
 *   - Connected components detection
 *   - Reachability statistics
 *   - Path finding
 *   - Edge classification (tree/back edges)
 */
public class Dfstraversal {

    private int nodesExplored;
    private int discoveryTime = 0;
    private Map<String, Integer> discoveryTimes;
    private Map<String, Integer> finishTimes;
    private Map<String, String> parentMap;
    private List<String> visitOrder;

    public Dfstraversal() {
        this.discoveryTimes = new HashMap<>();
        this.finishTimes = new HashMap<>();
        this.parentMap = new HashMap<>();
        this.visitOrder = new ArrayList<>();
    }

    /**
     * Performs DFS traversal from source with detailed metrics.
     * Returns comprehensive information about the traversal.
     */
public DFSResult traverseWithMetrics(FlightGraph graph, String source) {
    nodesExplored = 0;
    discoveryTime = 0;
    discoveryTimes.clear();
    finishTimes.clear();
    parentMap.clear();
    visitOrder.clear();

    Map<String, Boolean> visited = new HashMap<>();
    Map<String, String> color = new HashMap<>();  // WHITE, GRAY, BLACK
    
    for (String code : graph.getAllAirportCodes()) {
        visited.put(code, false);
        color.put(code, "WHITE");
    }

    List<String> treeEdges = new ArrayList<>();
    List<String> backEdges = new ArrayList<>();
    
    // ONLY EXPLORE FROM SOURCE (not all nodes)
    if (graph.getAllAirportCodes().contains(source)) {
        dfsExplore(graph, source, visited, color, treeEdges, backEdges, discoveryTimes, finishTimes, parentMap, visitOrder);
    }

    // Count unreachable nodes
    int unreachable = graph.getAirportCount() - nodesExplored;

    return new DFSResult(
        visitOrder,
        nodesExplored,
        unreachable,
        discoveryTimes,
        finishTimes,
        treeEdges,
        backEdges,
        graph.getAirportCount()
    );
}
/**
 * Helper method for DFS exploration
 */
private void dfsExplore(FlightGraph graph, String u, Map<String, Boolean> visited,
                       Map<String, String> color, List<String> treeEdges, List<String> backEdges,
                       Map<String, Integer> discoveryTimes, Map<String, Integer> finishTimes,
                       Map<String, String> parentMap, List<String> visitOrder) {
    
    visited.put(u, true);
    color.put(u, "GRAY");
    visitOrder.add(u);
    discoveryTimes.put(u, discoveryTime++);
    nodesExplored++;

    // Process all neighbors
    for (Flight flight : graph.getFlightsFrom(u)) {
        String v = flight.getDestination();
        
        if (color.get(v).equals("WHITE")) {
            // Tree edge
            parentMap.put(v, u);
            treeEdges.add(u + " → " + v);
            dfsExplore(graph, v, visited, color, treeEdges, backEdges, discoveryTimes, finishTimes, parentMap, visitOrder);
        } else if (color.get(v).equals("GRAY")) {
            // Back edge (cycle detected)
            backEdges.add(u + " → " + v + " (back edge - cycle)");
        }
    }
    
    color.put(u, "BLACK");
    finishTimes.put(u, discoveryTime++);
}
/**
 * Checks reachability with detailed explanation and correct path.
 */
public ReachabilityResult isReachableDetailed(FlightGraph graph, String source, String destination) {
    List<String> path = new ArrayList<>();
    Map<String, String> parent = new HashMap<>();
    Map<String, Boolean> visited = new HashMap<>();
    
    // Initialize
    for (String code : graph.getAllAirportCodes()) {
        visited.put(code, false);
        parent.put(code, null);
    }
    
    // BFS to find shortest path and parent links
    Queue<String> queue = new LinkedList<>();
    queue.add(source);
    visited.put(source, true);
    int nodesExplored = 0;
    
    while (!queue.isEmpty()) {
        String u = queue.poll();
        nodesExplored++;
        
        if (u.equals(destination)) {
            break;
        }
        
        // Explore neighbors
        for (Flight flight : graph.getFlightsFrom(u)) {
            String v = flight.getDestination();
            if (!visited.get(v)) {
                visited.put(v, true);
                parent.put(v, u);
                queue.add(v);
            }
        }
    }
    
    boolean reachable = visited.get(destination);
    
    // Reconstruct path
    if (reachable) {
        String current = destination;
        while (current != null) {
            path.add(0, current);
            current = parent.get(current);
        }
    }
    
    return new ReachabilityResult(reachable, path, nodesExplored, destination);
}
    /**
     * Reconstructs path from discovery/finish times.
     */
    private List<String> reconstructPath(String node) {
        List<String> path = new ArrayList<>();
        path.add(node);
        String current = parentMap.get(node);
        while (current != null) {
            path.add(0, current);
            current = parentMap.get(current);
        }
        return path;
    }

    public boolean isReachable(FlightGraph graph, String source, String destination) {
        List<String> visited = traverseFromSource(graph, source);
        return visited.contains(destination);
    }

    public List<String> traverseFromSource(FlightGraph graph, String source) {
        nodesExplored = 0;
        List<String> visitOrder = new ArrayList<>();
        Map<String, Boolean> visited = new HashMap<>();
        
        for (String code : graph.getAllAirportCodes()) {
            visited.put(code, false);
        }

        Stack<String> stack = new Stack<>();
        stack.push(source);

        while (!stack.isEmpty()) {
            String u = stack.pop();

            if (visited.containsKey(u) && visited.get(u)) {
                continue;
            }

            visited.put(u, true);
            visitOrder.add(u);
            nodesExplored++;

            LinkedList<Flight> flights = graph.getFlightsFrom(u);
            List<Flight> flightList = new ArrayList<>(flights);

            for (int i = flightList.size() - 1; i >= 0; i--) {
                String v = flightList.get(i).getDestination();
                if (visited.containsKey(v) && !visited.get(v)) {
                    stack.push(v);
                }
            }
        }

        return visitOrder;
    }

    public List<List<String>> findAllPaths(FlightGraph graph, String source,
                                           String destination, int maxDepth) {
        List<List<String>> allPaths = new ArrayList<>();
        List<String> currentPath = new ArrayList<>();
        Map<String, Boolean> visitedInPath = new HashMap<>();

        currentPath.add(source);
        visitedInPath.put(source, true);

        dfsHelper(graph, source, destination, currentPath, visitedInPath, allPaths, maxDepth);

        return allPaths;
    }

    private void dfsHelper(FlightGraph graph, String current, String destination,
                            List<String> currentPath, Map<String, Boolean> visitedInPath,
                            List<List<String>> allPaths, int maxDepth) {

        if (current.equals(destination)) {
            allPaths.add(new ArrayList<>(currentPath));
            return;
        }

        if (currentPath.size() >= maxDepth) {
            return;
        }

        for (Flight flight : graph.getFlightsFrom(current)) {
            String next = flight.getDestination();

            if (visitedInPath.containsKey(next) && visitedInPath.get(next)) {
                continue;
            }

            currentPath.add(next);
            visitedInPath.put(next, true);

            dfsHelper(graph, next, destination, currentPath, visitedInPath, allPaths, maxDepth);

            currentPath.remove(currentPath.size() - 1);
            visitedInPath.put(next, false);
        }
    }

    public int getNodesExplored() {
        return nodesExplored;
    }

    // ════════════════════════════════════════════
    //   RESULT CLASSES
    // ════════════════════════════════════════════

    public static class DFSResult {
        public List<String> visitOrder;
        public int nodesExplored;
        public int unreachable;
        public Map<String, Integer> discoveryTimes;
        public Map<String, Integer> finishTimes;
        public List<String> treeEdges;
        public List<String> backEdges;
        public int totalNodes;

        public DFSResult(List<String> visitOrder, int nodesExplored, int unreachable,
                        Map<String, Integer> discoveryTimes, Map<String, Integer> finishTimes,
                        List<String> treeEdges, List<String> backEdges, int totalNodes) {
            this.visitOrder = visitOrder;
            this.nodesExplored = nodesExplored;
            this.unreachable = unreachable;
            this.discoveryTimes = discoveryTimes;
            this.finishTimes = finishTimes;
            this.treeEdges = treeEdges;
            this.backEdges = backEdges;
            this.totalNodes = totalNodes;
        }

        public boolean hasCycles() {
            return !backEdges.isEmpty();
        }

        public boolean isConnected() {
            return unreachable == 0;
        }
    }

    public static class ReachabilityResult {
        public boolean reachable;
        public List<String> path;
        public int nodesExplored;
        public String destination;

        public ReachabilityResult(boolean reachable, List<String> path, int nodesExplored, String destination) {
            this.reachable = reachable;
            this.path = path;
            this.nodesExplored = nodesExplored;
            this.destination = destination;
        }
    }
}