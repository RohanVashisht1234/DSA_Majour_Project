# Case Study No. 97: Electricity Consumption Monitoring

**Student:** Rohan Vashisht | **Cohort:** Jensen Huang | **Roll No:** 150096724132  
**Subject:** Data Structures & Algorithms III (CO4)  
**Data Structure:** Lazy Segment Tree (`O(N)` build, `O(log N)` range update & range query, `O(N)` space)

---

## Project Structure

```text
dsa_mega_project/
├── .gitignore
├── README.md
├── Rohan_Vashisht_150096724132.pdf       # Final Case Study 97 report with workflow diagrams & test screenshots
├── input_folder/
│   ├── readings.txt                      # Default 6-day readings (1 day per line, ';' inline comment)
│   ├── boundary_test.txt                 # Boundary test input (N = 1)
│   └── dry_run_test.txt                  # Manual dry-run test input (N = 4)
├── screenshots/
│   ├── tc1_normal_part1.jpg              # Test Case 1 execution (Normal case)
│   ├── tc1_normal_part2.jpg
│   ├── tc1_normal_part3.png
│   ├── tc2_boundary_part1.jpg            # Test Case 2 execution (Boundary case)
│   ├── tc2_boundary_part2.jpg
│   ├── tc3_dry_run_part1.png             # Test Case 3 execution (Manual dry run)
│   └── tc3_dry_run_part2.jpg
├── source/
│   ├── electricity_monitoring.cpp        # C++ implementation
│   └── ElectricityMonitoring.java        # Java implementation
└── build/                                # Compiled binaries & .class files (gitignored)
```

---

## Input File Format (`input_folder/readings.txt`)

- **One day per line**, containing **one integer** (daily consumption in kWh).
- **`;` starts an inline comment** - anything after `;` on a line is ignored.
- **No standalone comment lines or multiline comments** are allowed (every line must contain a number before `;`).

Example:
```text
120 ; Day 1 reading (kWh)
150 ; Day 2 reading (kWh)
130 ; Day 3 reading (kWh)
```

---

## Build & Run

Run all commands from the project root (`dsa_mega_project/`):

### C++
```bash
g++ -std=c++17 -Wall -Wextra -O2 source/electricity_monitoring.cpp -o build/electricity_monitoring_cpp
./build/electricity_monitoring_cpp
```

### Java
```bash
javac -d build source/ElectricityMonitoring.java
java -cp build ElectricityConsumptionMonitoring
```

*(Optional: pass a custom readings file path as the first CLI argument, e.g. `./build/electricity_monitoring_cpp input_folder/dry_run_test.txt`.)*

---

## Time & Space Complexity

| Operation | Time Complexity |
| :--- | :---: |
| **Build** | `O(N)` |
| **Range Update (`[L, R]`)** | `O(log N)` |
| **Range Sum Query (`[L, R]`)** | `O(log N)` |
| **Total Consumption** | `O(1)` |
| **Auxiliary Space** | `O(N)` |
