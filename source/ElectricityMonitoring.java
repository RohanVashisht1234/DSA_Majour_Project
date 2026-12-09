
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

class LazySegmentTree {
    private int numberOfReadings;
    private long[] tree;
    private long[] lazy;

    /**
     * Recursively builds the sum segment tree from the initial daily readings.
     * Leaf nodes store individual day readings; internal nodes store the sum of their children.
     * Time Complexity: O(N)
     */
    void build(long[] values, int node, int start, int end) {
        if (start == end) {
            tree[node] = values[start];
            return;
        }

        int mid = start + (end - start) / 2;

        build(values, 2 * node, start, mid);
        build(values, 2 * node + 1, mid + 1, end);

        tree[node] = tree[2 * node] + tree[2 * node + 1];
    }

    /**
     * Propagates any pending lazy increment from the current node to its left and right children,
     * updating their range sums and clearing the current node's lazy tag.
     * Time Complexity: O(1)
     */
    void pushDown(int node, int start, int end) {
        if (lazy[node] == 0 || start == end) {
            return;
        }

        int mid = start + (end - start) / 2;
        long value = lazy[node];

        tree[2 * node] += (mid - start + 1) * value;
        tree[2 * node + 1] += (end - mid) * value;

        lazy[2 * node] += value;
        lazy[2 * node + 1] += value;

        lazy[node] = 0;
    }

    /**
     * Adds 'delta' to every element in the target range [left, right] using lazy propagation.
     * Time Complexity: O(log N)
     */
    void update(int node, int start, int end, int left, int right, long delta) {
        // Case 1: No Partition (No Overlap) — [start, end] is completely outside [left, right]
        if (right < start || end < left) {
            return;
        }

        // Case 2: Full Partition (Full Overlap) — [start, end] is completely inside [left, right]
        if (left <= start && end <= right) {
            tree[node] += (end - start + 1) * delta;
            lazy[node] += delta;
            return;
        }

        // Case 3: Partial Partition (Partial Overlap) — push lazy tag down and recurse into both children
        pushDown(node, start, end);

        int mid = start + (end - start) / 2;

        update(2 * node, start, mid, left, right, delta);
        update(2 * node + 1, mid + 1, end, left, right, delta);

        tree[node] = tree[2 * node] + tree[2 * node + 1];
    }

    /**
     * Computes the total consumption sum over the target range [left, right].
     * Time Complexity: O(log N)
     */
    long query(int node, int start, int end, int left, int right) {
        // Case 1: No Partition (No Overlap) — [start, end] is completely outside [left, right]
        if (right < start || end < left) {
            return 0;
        }

        // Case 2: Full Partition (Full Overlap) — [start, end] is completely inside [left, right]
        if (left <= start && end <= right) {
            return tree[node];
        }

        // Case 3: Partial Partition (Partial Overlap) — push lazy tag down and combine both children
        pushDown(node, start, end);

        int mid = start + (end - start) / 2;

        return query(2 * node, start, mid, left, right)
                + query(2 * node + 1, mid + 1, end, left, right);
    }

    /**
     * Constructs the Lazy Segment Tree from the given 0-indexed daily readings.
     */
    LazySegmentTree(long[] values) {
        numberOfReadings = values.length;

        tree = new long[4 * numberOfReadings + 1];
        lazy = new long[4 * numberOfReadings + 1];

        build(values, 1, 0, numberOfReadings - 1);
    }

    /**
     * Applies a range-add correction 'delta' across indices [left, right].
     */
    void applyCorrection(int left, int right, long delta) {
        update(1, 0, numberOfReadings - 1, left, right, delta);
    }

    /**
     * Returns the total consumption sum across indices [left, right].
     */
    long queryConsumption(int left, int right) {
        return query(1, 0, numberOfReadings - 1, left, right);
    }

    /**
     * Returns the overall total consumption across all days in O(1) time.
     */
    long getTotalConsumption() {
        return tree[1];
    }
}

class ElectricityConsumptionMonitoring {
    /**
     * Reads daily consumption values from the input file (one integer per line).
     * Anything after ';' on a line is treated as an inline comment and ignored.
     */
    static long[] loadReadings(String filePath) {
        ArrayList<Long> readings = new ArrayList<>();

        try (BufferedReader file = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;

            while ((line = file.readLine()) != null) {
                lineNumber++;

                // Ignore everything after ';'
                int position = line.indexOf(';');

                if (position != -1) {
                    line = line.substring(0, position);
                }

                line = line.trim();

                String[] parts = line.isEmpty() ? new String[0] : line.split("\\s+");

                if (parts.length == 0) {
                    System.out.println("Error: Invalid reading on line " + lineNumber);
                    return null;
                }

                if (parts.length > 1) {
                    System.out.println("Error: Extra value on line " + lineNumber);
                    return null;
                }

                try {
                    long value = Long.parseLong(parts[0]);
                    readings.add(value);
                } catch (NumberFormatException e) {
                    System.out.println("Error: Invalid reading on line " + lineNumber);
                    return null;
                }
            }
        } catch (IOException e) {
            System.out.println("Error: Cannot open file " + filePath);
            return null;
        }

        if (readings.isEmpty()) {
            System.out.println("Error: No readings found in file.");
            return null;
        }

        long[] values = new long[readings.size()];

        for (int i = 0; i < readings.size(); i++) {
            values[i] = readings.get(i);
        }

        return values;
    }

    /**
     * Displays the interactive console menu options to the user.
     */
    static void showMenu() {
        System.out.println("\n--- Electricity Consumption Monitoring ---");
        System.out.println("1. Apply Range Correction");
        System.out.println("2. Query Range Consumption");
        System.out.println("3. Display Total Consumption");
        System.out.println("4. Display Daily Readings");
        System.out.println("5. Exit");
        System.out.print("Enter choice: ");
    }

    /**
     * Entry point: loads daily readings from file, builds the Lazy Segment Tree,
     * and processes user menu commands for updates and queries.
     */
    public static void main(String[] args) {
        String filePath = "input_folder/readings.txt";

        if (args.length > 0) {
            filePath = args[0];
        }

        long[] readings = loadReadings(filePath);

        if (readings == null) {
            return;
        }

        int n = readings.length;

        LazySegmentTree segTree = new LazySegmentTree(readings);

        System.out.println("\nLoaded " + n + " daily readings.");
        System.out.println("Initial total consumption: "
                + segTree.getTotalConsumption() + " kWh");

        Scanner scanner = new Scanner(System.in);

        while (true) {
            showMenu();

            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input.");
                break;
            }

            int choice = scanner.nextInt();

            switch (choice) {
                case 1: {
                    int left, right;
                    long delta;

                    System.out.print("Enter L, R and correction value: ");

                    if (!scanner.hasNextInt()) {
                        System.out.println("Invalid input.");
                        scanner.close();
                        return;
                    }

                    left = scanner.nextInt();

                    if (!scanner.hasNextInt()) {
                        System.out.println("Invalid input.");
                        scanner.close();
                        return;
                    }

                    right = scanner.nextInt();

                    if (!scanner.hasNextLong()) {
                        System.out.println("Invalid input.");
                        scanner.close();
                        return;
                    }

                    delta = scanner.nextLong();

                    if (left < 1 || right > n || left > right) {
                        System.out.println("Invalid range.");
                        break;
                    }

                    segTree.applyCorrection(left - 1, right - 1, delta);

                    System.out.println("Correction applied successfully.");
                    System.out.println("Updated total: "
                            + segTree.getTotalConsumption() + " kWh");

                    break;
                }

                case 2: {
                    int left, right;

                    System.out.print("Enter L and R: ");

                    if (!scanner.hasNextInt()) {
                        System.out.println("Invalid input.");
                        scanner.close();
                        return;
                    }

                    left = scanner.nextInt();

                    if (!scanner.hasNextInt()) {
                        System.out.println("Invalid input.");
                        scanner.close();
                        return;
                    }

                    right = scanner.nextInt();

                    if (left < 1 || right > n || left > right) {
                        System.out.println("Invalid range.");
                        break;
                    }

                    System.out.println("Total consumption: "
                            + segTree.queryConsumption(left - 1, right - 1)
                            + " kWh");

                    break;
                }

                case 3:
                    System.out.println("Total consumption: "
                            + segTree.getTotalConsumption() + " kWh");
                    break;

                case 4:
                    System.out.println("\nDaily Readings:");

                    for (int i = 0; i < n; i++) {
                        System.out.println("Day " + (i + 1) + ": "
                                + segTree.queryConsumption(i, i) + " kWh");
                    }

                    break;

                case 5:
                    System.out.println("Exiting...");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid choice. Select 1-5.");
            }
        }

        scanner.close();
    }
}
