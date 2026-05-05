import java.util.*;

/**
 * The Graph class represents an undirected weighted graph and provides functionality
 * to compute shortest paths using Dijkstra's algorithm.
 */
public class Graph {

    // Inner class representing an edge to a target node
    public static class Edge {
        public final String targetNode;
        public final double weight;

        public Edge(String targetNode, double weight) {
            this.targetNode = targetNode;
            this.weight = weight;
        }
    }

    // Inner class to encapsulate the result of a pathfinding query
    public static class PathResult {
        public final List<String> path;
        public final double totalCost;

        public PathResult(List<String> path, double totalCost) {
            this.path = path;
            this.totalCost = totalCost;
        }
    }

    // Inner class used for priority queue ordering during Dijkstra's algorithm
    private static class NodeDistance {
        String node;
        double distance;

        NodeDistance(String node, double distance) {
            this.node = node;
            this.distance = distance;
        }
    }

    // Adjacency list: Uses a HashMap to map each node to a list of its connected edges
    private final Map<String, List<Edge>> adjacencyList = new HashMap<>();

    /**
     * Adds an undirected edge between two nodes.
     * @param from Start node
     * @param to End node
     * @param weight Edge distance/cost
     */
    public void addEdge(String from, String to, double weight) {
        adjacencyList.putIfAbsent(from, new ArrayList<>());
        adjacencyList.putIfAbsent(to, new ArrayList<>());

        // Add edge in both directions for an undirected graph
        adjacencyList.get(from).add(new Edge(to, weight));
        adjacencyList.get(to).add(new Edge(from, weight));
    }

    /**
     * Finds the shortest path between a start node and an end node using Dijkstra's Algorithm.
     */
    public PathResult findShortestPath(String start, String end) {
        // Return empty path if nodes don't exist in the graph
        if (!adjacencyList.containsKey(start) || !adjacencyList.containsKey(end)) {
            return new PathResult(Collections.emptyList(), Double.POSITIVE_INFINITY);
        }

        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previousNodes = new HashMap<>();
        PriorityQueue<NodeDistance> pq = new PriorityQueue<>(Comparator.comparingDouble(nd -> nd.distance));

        // Initialize distances to infinity
        for (String node : adjacencyList.keySet()) {
            distances.put(node, Double.POSITIVE_INFINITY);
        }

        distances.put(start, 0.0);
        pq.add(new NodeDistance(start, 0.0));

        while (!pq.isEmpty()) {
            NodeDistance current = pq.poll();
            String currentNode = current.node;

            // Optimization: Stop if we have reached the destination
            if (currentNode.equals(end)) {
                break;
            }

            // Skip outdated distance records in the priority queue
            if (current.distance > distances.get(currentNode)) {
                continue;
            }

            // Iterate through neighbors
            for (Edge edge : adjacencyList.get(currentNode)) {
                String neighborNode = edge.targetNode;
                double newDistance = distances.get(currentNode) + edge.weight;

                // Relaxation step: Update if a shorter path is found
                if (newDistance < distances.get(neighborNode)) {
                    distances.put(neighborNode, newDistance);
                    previousNodes.put(neighborNode, currentNode);
                    pq.add(new NodeDistance(neighborNode, newDistance));
                }
            }
        }

        // Reconstruct the path backwards from the destination
        List<String> path = new ArrayList<>();
        String curr = end;

        if (distances.get(curr) == Double.POSITIVE_INFINITY) {
            return new PathResult(Collections.emptyList(), Double.POSITIVE_INFINITY);
        }

        while (curr != null) {
            path.add(curr);
            curr = previousNodes.get(curr);
        }

        Collections.reverse(path);
        return new PathResult(path, distances.get(end));
    }
}