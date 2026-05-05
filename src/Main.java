import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        // ========== Task A: Algorithm Evaluation (Sorting) ==========
        String[] candidateFiles = {"candidates_A.csv", "candidates_B.csv", "candidates_C.csv"};

        for (String file : candidateFiles) {
            System.out.println("======================================");
            System.out.println("Processing dataset: " + file);

            List<Location> originalData = readCandidates(file);

            if (originalData.isEmpty()) {
                System.out.println("Failed to read data or data is empty. Skipping this file.");
                continue;
            }
            testSortingAlgorithms(originalData);
        }

        // ========== Retrieve Top 10 Targets for Task B ==========
        List<Location> topA = getTop10FromDataset("candidates_A.csv");
        List<Location> topB = getTop10FromDataset("candidates_B.csv");
        List<Location> topC = getTop10FromDataset("candidates_C.csv");

        if (topA.isEmpty() || topB.isEmpty() || topC.isEmpty()) {
            System.out.println("Data retrieval failed. Cannot proceed with path computation.");
            return;
        }

        // ========== Task B: Algorithm Evaluation (Graph) ==========
        System.out.println("======================================");
        Graph graph = buildGraph("paths.csv");
        System.out.println("Graph structure loaded successfully.");
        System.out.println("--------------------------------------");

        // Extract required location IDs (0-indexed: 1st is index 0, 5th is index 4, 10th is index 9)
        String a1 = topA.get(0).getLocationId();
        String a10 = topA.get(9).getLocationId();
        String b1 = topB.get(0).getLocationId();
        String b5 = topB.get(4).getLocationId();
        String c1 = topC.get(0).getLocationId();
        String c5 = topC.get(4).getLocationId();

        // Execute Path Queries
        System.out.println("Case 1: From " + a1 + " to itself");
        findAndPrintMultiWaypointPath(graph, a1);

        System.out.println("Case 2: From " + a1 + " to " + a10);
        findAndPrintMultiWaypointPath(graph, a1, a10);

        System.out.println("Case 3: From " + a1 + " via " + b5 + " to " + b1);
        findAndPrintMultiWaypointPath(graph, a1, b5, b1);

        System.out.println("Case 4: From " + a1 + " via " + b5 + " and " + c5 + " to " + c1);
        findAndPrintMultiWaypointPath(graph, a1, b5, c5, c1);
    }

    /**
     * Evaluates sorting algorithms, measures execution time, and prints top 10 locations.
     */
    public static void testSortingAlgorithms(List<Location> originalData) {
        // 1. Bubble Sort Test
        List<Location> bubbleList = new ArrayList<>(originalData);
        long startBubble = System.nanoTime();
        Sorter.bubbleSort(bubbleList);
        long endBubble = System.nanoTime();
        System.out.printf("Bubble Sort execution time: %.3f ms%n", (endBubble - startBubble) / 1_000_000.0);

        // 2. Quick Sort Test
        List<Location> quickList = new ArrayList<>(originalData);
        long startQuick = System.nanoTime();
        Sorter.quickSort(quickList);
        long endQuick = System.nanoTime();
        System.out.printf("Quick Sort  execution time: %.3f ms%n", (endQuick - startQuick) / 1_000_000.0);

        // 3. Merge Sort Test
        List<Location> mergeList = new ArrayList<>(originalData);
        long startMerge = System.nanoTime();
        Sorter.mergeSort(mergeList);
        long endMerge = System.nanoTime();
        System.out.printf("Merge Sort  execution time: %.3f ms%n", (endMerge - startMerge) / 1_000_000.0);

        System.out.println("\nTop 10 Selected Locations:");
        for (int i = 0; i < 10 && i < mergeList.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + mergeList.get(i).toString());
        }
        System.out.println();
    }

    /**
     * Helper method to read a candidate file, sort it, and return the top 10 elements.
     */
    private static List<Location> getTop10FromDataset(String filePath) {
        List<Location> data = readCandidates(filePath);
        if (!data.isEmpty()) {
            Sorter.mergeSort(data);
            return data.subList(0, Math.min(10, data.size()));
        }
        return new ArrayList<>();
    }

    /**
     * Reads the paths.csv file and constructs the Graph structure.
     */
    public static Graph buildGraph(String filePath) {
        Graph graph = new Graph();
        String line;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            line = br.readLine();
            // Skip the header line if present
            if (line != null && line.contains("from_location")) {
                line = br.readLine();
            }
            while (line != null) {
                String[] data = line.split(",");
                if (data.length >= 3) {
                    String from = data[0].trim();
                    String to = data[1].trim();
                    double weight = Double.parseDouble(data[2].trim());
                    graph.addEdge(from, to, weight);
                }
                line = br.readLine();
            }
        } catch (IOException e) {
            System.out.println("Error reading graph data file: " + filePath);
            e.printStackTrace();
        }
        return graph;
    }

    /**
     * Reads candidate location data from a CSV file.
     */
    public static List<Location> readCandidates(String filePath) {
        List<Location> locations = new ArrayList<>();
        String line;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            line = br.readLine();
            // Skip the header line if present
            if (line != null && line.contains("location_id")) {
                line = br.readLine();
            }
            while (line != null) {
                String[] data = line.split(",");
                locations.add(new Location(data[0].trim(), Double.parseDouble(data[1].trim())));
                line = br.readLine();
            }
        } catch (IOException e) {
            System.out.println("Error reading candidate file: " + filePath);
            e.printStackTrace();
        }
        return locations;
    }

    /**
     * Computes and prints a multi-waypoint path by chaining standard Dijkstra queries.
     */
    public static void findAndPrintMultiWaypointPath(Graph graph, String... nodes) {
        if (nodes.length == 0) return;

        // Edge case: Same start and end node
        if (nodes.length == 1) {
            System.out.println("  Start Node: " + nodes[0]);
            System.out.println("  Destination Node: " + nodes[0]);
            System.out.println("  Complete Path: " + nodes[0]);
            System.out.println("  Total Cost (Distance): 0.0");
            System.out.println("--------------------------------------");
            return;
        }

        List<String> fullPath = new ArrayList<>();
        double totalCost = 0.0;

        // Calculate path segments between consecutive nodes
        for (int i = 0; i < nodes.length - 1; i++) {
            Graph.PathResult result = graph.findShortestPath(nodes[i], nodes[i + 1]);

            if (result.path.isEmpty()) {
                System.out.println("  Error: Cannot find a connected path from " + nodes[i] + " to " + nodes[i+1]);
                return;
            }

            // Append segment to the full path
            if (i == 0) {
                fullPath.addAll(result.path);
            } else {
                // Avoid duplicating the waypoint node in the string concatenation
                fullPath.addAll(result.path.subList(1, result.path.size()));
            }
            totalCost += result.totalCost;
        }

        System.out.println("  Start Node: " + nodes[0]);
        System.out.println("  Destination Node: " + nodes[nodes.length - 1]);
        System.out.println("  Complete Path: " + String.join(" -> ", fullPath));
        System.out.println("  Total Cost (Distance): " + totalCost);
        System.out.println("--------------------------------------");
    }
}