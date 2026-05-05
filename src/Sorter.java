import java.util.ArrayList;
import java.util.List;

/**
 * The Sorter class provides static methods to perform different sorting algorithms
 * on a list of Location objects.
 */
public class Sorter {

    /**
     * 1. Bubble Sort
     * Time Complexity: O(n^2), Space Complexity: O(1)
     */
    public static void bubbleSort(List<Location> list) {
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                // If the current element is "greater" than the next (based on compareTo rules), swap them
                if (list.get(j).compareTo(list.get(j + 1)) > 0) {
                    Location temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                    swapped = true;
                }
            }
            // If no elements were swapped during a pass, the list is already sorted
            if (!swapped) break;
        }
    }

    /**
     * 2. Merge Sort
     * Time Complexity: O(n log n), Space Complexity: O(n)
     */
    public static void mergeSort(List<Location> list) {
        if (list.size() <= 1) return;

        int mid = list.size() / 2;

        // Split into left and right sublists
        List<Location> left = new ArrayList<>(list.subList(0, mid));
        List<Location> right = new ArrayList<>(list.subList(mid, list.size()));

        // Recursively sort both halves
        mergeSort(left);
        mergeSort(right);

        // Merge the sorted halves
        merge(list, left, right);
    }

    private static void merge(List<Location> list, List<Location> left, List<Location> right) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            if (left.get(i).compareTo(right.get(j)) <= 0) {
                list.set(k++, left.get(i++));
            } else {
                list.set(k++, right.get(j++));
            }
        }
        // Process remaining elements
        while (i < left.size()) {
            list.set(k++, left.get(i++));
        }
        while (j < right.size()) {
            list.set(k++, right.get(j++));
        }
    }

    /**
     * 3. Quick Sort
     * Average Time Complexity: O(n log n), Space Complexity: O(log n)
     */
    public static void quickSort(List<Location> list) {
        quickSortHelper(list, 0, list.size() - 1);
    }

    private static void quickSortHelper(List<Location> list, int low, int high) {
        if (low < high) {
            int pivotIndex = partition(list, low, high);
            // Recursively sort elements before and after partition
            quickSortHelper(list, low, pivotIndex - 1);
            quickSortHelper(list, pivotIndex + 1, high);
        }
    }

    private static int partition(List<Location> list, int low, int high) {
        Location pivot = list.get(high); // Choose the last element as pivot
        int i = (low - 1);

        for (int j = low; j < high; j++) {
            if (list.get(j).compareTo(pivot) <= 0) {
                i++;
                // Swap list[i] and list[j]
                Location temp = list.get(i);
                list.set(i, list.get(j));
                list.set(j, temp);
            }
        }
        // Place the pivot element in the correct position
        Location temp = list.get(i + 1);
        list.set(i + 1, list.get(high));
        list.set(high, temp);

        return i + 1;
    }
}