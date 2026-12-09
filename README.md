# Case Study No. 97: Electricity Consumption Monitoring

**Subject:** Data Structures & Algorithms III (CO4)  
**Data Structure:** Lazy Segment Tree (`O(N)` build, `O(log N)` range update & range query, `O(N)` space)

---

## Project Structure

```text
dsa_mega_project/
├── .gitignore
├── README.md
├── case_study_97_report.md               # Algorithm design, complexity, assumptions & test report
├── lazy_segment_tree_hinglish.excalidraw # Hinglish step-by-step visual guide
├── input_folder/
│   └── readings.txt                      # Daily electricity readings (1 day per line, ';' inline comment)
├── source/
│   ├── electricity_monitoring.c          # Pure C implementation
│   ├── electricity_monitoring.cpp        # C++ implementation
│   └── ElectricityMonitoring.java        # Java implementation
└── build/                                # Compiled binaries & .class files (gitignored)
```

---

## Input File Format (`input_folder/readings.txt`)

- **One day per line**, containing **one integer** (daily consumption in kWh).
- **`;` starts an inline comment** — anything after `;` on a line is ignored.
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

### C
```bash
gcc -std=c11 -Wall -Wextra -O2 source/electricity_monitoring.c -o build/electricity_monitoring_c
./build/electricity_monitoring_c
```

### C++
```bash
g++ -std=c++17 -Wall -Wextra -O2 source/electricity_monitoring.cpp -o build/electricity_monitoring_cpp
./build/electricity_monitoring_cpp
```

### Java
```bash
javac -d build source/ElectricityMonitoring.java
java -cp build ElectricityMonitoring
```

*(Optional: pass a custom readings file path as the first CLI argument, e.g. `./build/electricity_monitoring_c path/to/file.txt`.)*


Time Complexity
Operation	Time Complexity
Build	O(n)
Range Update	O(log n)
Range Query	O(log n)
Total Consumption	O(1)
Space	O(n)