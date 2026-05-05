/**
 * The Location class represents a candidate location in the Urban Infrastructure Inspection System.
 * It implements the Comparable interface to facilitate priority-based sorting.
 */
public class Location implements Comparable<Location> {
    private String locationId;
    private double priorityScore;

    // Constructor
    public Location(String locationId, double priorityScore) {
        this.locationId = locationId;
        this.priorityScore = priorityScore;
    }

    // Getter for Location ID
    public String getLocationId() {
        return locationId;
    }

    // Getter for Priority Score
    public double getPriorityScore() {
        return priorityScore;
    }

    /**
     * Defines the sorting rules required by Task A:
     * 1. Sort by priority_score in descending order.
     * 2. If priority_score is the same, sort by location_id in ascending order.
     */
    @Override
    public int compareTo(Location other) {
        // Compare priority score (Descending)
        int scoreComparison = Double.compare(other.priorityScore, this.priorityScore);

        if (scoreComparison != 0) {
            return scoreComparison;
        }

        // If scores are identical, compare locationId (Ascending)
        return this.locationId.compareTo(other.locationId);
    }

    // Formats the object for console output
    @Override
    public String toString() {
        return "Location{" +
                "ID='" + locationId + '\'' +
                ", Score=" + priorityScore +
                '}';
    }
}