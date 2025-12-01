package sort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Simple stable merge sort implementation.
 *
 * Key properties:
 *   • Does NOT mutate the original list — always works on copies.
 *   • Stable ordering — equal elements preserve their original
 *     left-to-right order.
 *   • Uses recursion to split the list, then merges sorted halves.
 */
public final class MergeSort {

    private MergeSort() {
        // Utility class — prevent instantiation
    }

    /**
     * Public entry point for merge sort.
     *
     * Steps:
     *  1. Validate inputs.
     *  2. Create a defensive copy of the input (preserve caller’s list).
     *  3. Recursively divide and merge using mergeSortRecursive().
     *
     * @param items      input list (not modified)
     * @param comparator comparator defining sort order
     * @param <T>        element type
     * @return a NEW sorted list
     */
    public static <T> List<T> mergeSort(List<T> items, Comparator<T> comparator) {
        if (items == null) {
            throw new IllegalArgumentException("items must not be null");
        }
        if (comparator == null) {
            throw new IllegalArgumentException("comparator must not be null");
        }

        if (items.size() <= 1) {
            // Single-element or empty lists are already sorted
            return new ArrayList<>(items);
        }

        // Work on a separate copy — never mutate the original
        List<T> copy = new ArrayList<>(items);
        return mergeSortRecursive(copy, comparator);
    }

    /**
     * Recursively splits the list into halves until size ≤ 1,
     * then merges the results.
     *
     * Core merge-sort logic:
     *   - Divide the list into left and right halves
     *   - Sort each half recursively
     *   - Merge the sorted halves together
     */
    private static <T> List<T> mergeSortRecursive(List<T> list, Comparator<T> comparator) {
        int size = list.size();
        if (size <= 1) {
            return list; // Base case: already sorted
        }

        int mid = size / 2;

        // Split into sublists
        List<T> left = new ArrayList<>(list.subList(0, mid));
        List<T> right = new ArrayList<>(list.subList(mid, size));

        // Recursively sort each half
        left = mergeSortRecursive(left, comparator);
        right = mergeSortRecursive(right, comparator);

        // Merge two sorted halves into a combined sorted list
        return merge(left, right, comparator);
    }

    /**
     * Merges two sorted lists into one sorted list.
     *
     * Stability note:
     *   Using <= when comparing leftItem and rightItem ensures that
     *   items from the left list are preserved first when values tie.
     *   This means the algorithm is *stable*:
     *     • equal items keep their original relative order
     *     • useful for multi-key sorting (e.g., sort by VIN then by price)
     */
    private static <T> List<T> merge(List<T> left, List<T> right, Comparator<T> comparator) {
        List<T> result = new ArrayList<>(left.size() + right.size());
        int i = 0;
        int j = 0;

        // Walk both lists until one is exhausted
        while (i < left.size() && j < right.size()) {
            T leftItem = left.get(i);
            T rightItem = right.get(j);

            // <= maintains stability: left items come first if equal
            if (comparator.compare(leftItem, rightItem) <= 0) {
                result.add(leftItem);
                i++;
            } else {
                result.add(rightItem);
                j++;
            }
        }

        // Append any leftovers (only one of these loops will run)
        while (i < left.size()) {
            result.add(left.get(i++));
        }
        while (j < right.size()) {
            result.add(right.get(j++));
        }

        return result;
    }
}
