
#include <iostream>
#include <fstream>
#include <sstream>
#include <string>
#include <vector>

using namespace std;

class LazySegmentTree
{
private:
    int number_of_readings;
    vector<long long> tree;
    vector<long long> lazy;

    /**
     * Recursively builds the sum segment tree from the initial daily readings.
     * Leaf nodes store individual day readings; internal nodes store the sum of their children.
     * Time Complexity: O(N)
     */
    void build(vector<long long>& values, int node, int start, int end)
    {
        if (start == end)
        {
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
    void pushDown(int node, int start, int end)
    {
        if (lazy[node] == 0 || start == end)
        {
            return;
        }

        int mid = start + (end - start) / 2;
        long long value = lazy[node];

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
    void update(int node, int start, int end, int left, int right, long long delta)
    {
        // Case 1: No Partition (No Overlap) — [start, end] is completely outside [left, right]
        if (right < start || end < left)
        {
            return;
        }

        // Case 2: Full Partition (Full Overlap) — [start, end] is completely inside [left, right]
        if (left <= start && end <= right)
        {
            tree[node] += (end - start + 1) * delta;
            lazy[node] += delta;
            return;
        }

        // Case 3: Partial Partition (Partial Overlap) — push lazy tag down and recurse into both children
        pushDown(node, start, end);

        int mid = (start + end) / 2;

        update(2 * node, start, mid, left, right, delta);
        update(2 * node + 1, mid + 1, end, left, right, delta);

        tree[node] = tree[2 * node] + tree[2 * node + 1];
    }

    /**
     * Computes the total consumption sum over the target range [left, right].
     * Time Complexity: O(log N)
     */
    long long query(int node, int start, int end, int left, int right)
    {
        // Case 1: No Partition (No Overlap) — [start, end] is completely outside [left, right]
        if (right < start || end < left)
        {
            return 0;
        }

        // Case 2: Full Partition (Full Overlap) — [start, end] is completely inside [left, right]
        if (left <= start && end <= right)
        {
            return tree[node];
        }

        // Case 3: Partial Partition (Partial Overlap) — push lazy tag down and combine both children
        pushDown(node, start, end);

        int mid = (start + end) / 2;

        return query(2 * node, start, mid, left, right)
             + query(2 * node + 1, mid + 1, end, left, right);
    }

public:
    /**
     * Constructs the Lazy Segment Tree from the given 0-indexed daily readings.
     */
    LazySegmentTree(vector<long long>& values)
    {
        number_of_readings = values.size();

        tree.resize(4 * number_of_readings + 1, 0);
        lazy.resize(4 * number_of_readings + 1, 0);

        build(values, 1, 0, number_of_readings - 1);
    }

    /**
     * Applies a range-add correction 'delta' across indices [left, right].
     */
    void applyCorrection(int left, int right, long long delta)
    {
        update(1, 0, number_of_readings - 1, left, right, delta);
    }

    /**
     * Returns the total consumption sum across indices [left, right].
     */
    long long queryConsumption(int left, int right)
    {
        return query(1, 0, number_of_readings - 1, left, right);
    }

    /**
     * Returns the overall total consumption across all days in O(1) time.
     */
    long long getTotalConsumption()
    {
        return tree[1];
    }
};

/**
 * Reads daily consumption values from the input file (one integer per line).
 * Anything after ';' on a line is treated as an inline comment and ignored.
 */
bool loadReadings(string filePath, vector<long long>& readings)
{
    ifstream file(filePath);

    if (!file.is_open())
    {
        cout << "Error: Cannot open file " << filePath << endl;
        return false;
    }

    string line;
    int lineNumber = 0;

    while (getline(file, line))
    {
        lineNumber++;

        // Ignore everything after ';'
        size_t position = line.find(';');

        if (position != string::npos)
        {
            line.erase(position);
        }

        stringstream ss(line);
        long long value;

        if (!(ss >> value))
        {
            cout << "Error: Invalid reading on line " << lineNumber << endl;
            return false;
        }

        string extra;

        if (ss >> extra)
        {
            cout << "Error: Extra value on line " << lineNumber << endl;
            return false;
        }

        readings.push_back(value);
    }

    if (readings.empty())
    {
        cout << "Error: No readings found in file." << endl;
        return false;
    }

    return true;
}

/**
 * Displays the interactive console menu options to the user.
 */
void showMenu()
{
    cout << "\n--- Electricity Consumption Monitoring ---\n";
    cout << "1. Apply Range Correction\n";
    cout << "2. Query Range Consumption\n";
    cout << "3. Display Total Consumption\n";
    cout << "4. Display Daily Readings\n";
    cout << "5. Exit\n";
    cout << "Enter choice: ";
}

/**
 * Entry point: loads daily readings from file, builds the Lazy Segment Tree,
 * and processes user menu commands for updates and queries.
 */
int main(int argc, char* argv[])
{
    string filePath = "input_folder/readings.txt";

    if (argc > 1)
    {
        filePath = argv[1];
    }

    vector<long long> readings;

    if (!loadReadings(filePath, readings))
    {
        return 1;
    }

    int n = readings.size();

    LazySegmentTree segTree(readings);

    cout << "\nLoaded " << n << " daily readings.\n";
    cout << "Initial total consumption: "
         << segTree.getTotalConsumption() << " kWh\n";

    int choice;

    while (true)
    {
        showMenu();
        cin >> choice;

        switch (choice)
        {
            case 1:
            {
                int left, right;
                long long delta;

                cout << "Enter L, R and correction value: ";
                if (!(cin >> left >> right >> delta))
                {
                    cout << "Invalid input.\n";
                    return 0;
                }

                if (left < 1 || right > n || left > right)
                {
                    cout << "Invalid range.\n";
                    continue;
                }

                segTree.applyCorrection(left - 1, right - 1, delta);

                cout << "Correction applied successfully.\n";
                cout << "Updated total: "
                     << segTree.getTotalConsumption() << " kWh\n";

                break;
            }

            case 2:
            {
                int left, right;

                cout << "Enter L and R: ";
                if (!(cin >> left >> right))
                {
                    cout << "Invalid input.\n";
                    return 0;
                }

                if (left < 1 || right > n || left > right)
                {
                    cout << "Invalid range.\n";
                    continue;
                }

                cout << "Total consumption: "
                     << segTree.queryConsumption(left - 1, right - 1)
                     << " kWh\n";

                break;
            }

            case 3:
                cout << "Total consumption: "
                     << segTree.getTotalConsumption() << " kWh\n";
                break;

            case 4:
                cout << "\nDaily Readings:\n";

                for (int i = 0; i < n; i++)
                {
                    cout << "Day " << i + 1 << ": "
                         << segTree.queryConsumption(i, i) << " kWh\n";
                }

                break;

            case 5:
                cout << "Exiting...\n";
                return 0;

            default:
                cout << "Invalid choice. Select 1-5.\n";
        }
    }

    return 0;
}
