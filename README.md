# S-Map: A Campus Navigation and Service Request Management System

S-Map is a Java Swing desktop application for the University of Negros Occidental–Recoletos (UNO-R). It helps students and visitors find buildings and offices on campus, and it lets students submit service requests (Registrar, Clinic, Guidance, and other offices) that are served in a fair first-come, first-served order.

Every feature runs on data structures and algorithms that the group wrote itself. The program does not use Java Collections for its application data.

| | |
|---|---|
| **Course** | CIT10333P – Data Structures and Algorithms |
| **Instructor** | Mr. Maxil S. Urocay, MSCS candidate |
| **Group** | Group 3, Section K22 |
| **Members** | John Lloyd B. Pardillo · Lexis Louie F. Zapanza |
| **Version** | Final Term build (December 2026) |

---

## Table of contents

1. [Features](#features)
2. [Data structures and algorithms](#data-structures-and-algorithms)
3. [System architecture](#system-architecture)
4. [Project structure](#project-structure)
5. [Requirements and dependencies](#requirements-and-dependencies)
6. [How to run the system](#how-to-run-the-system)
7. [Configuration and data files](#configuration-and-data-files)
8. [Sample test accounts](#sample-test-accounts)
9. [Trying the features](#trying-the-features)
10. [Tests and benchmarks](#tests-and-benchmarks)
11. [System resources](#system-resources)
12. [Security and privacy](#security-and-privacy)
13. [Known limitations](#known-limitations)

---

## Features

| Screen | What it does |
|---|---|
| **Login** | Checks for empty fields, then finds the account. There are two roles: Student and Office Staff. |
| **Main menu** | Opens each screen. The Back button returns to the previous screen. |
| **Campus Map** | Draws the UNO-R campus. It finds the shortest walking route (Dijkstra) or the route with the fewest stops (BFS), can avoid a closed area, shows step-by-step directions with Next and Previous, and lists up to three alternative routes. |
| **Campus Directory** | Searches buildings and offices by exact name and suggests matches as you type. It shows the location path (building → floor → office) and keeps the 10 most recent searches. |
| **Service Request** | Validates the request (a department must be chosen; details must be 5 to 300 characters), rejects duplicate pending requests, and gives each request a ticket number (R-0001, R-0002, …). |
| **Request Logs** | Students see their own requests and their place in line, and can track a ticket number. Office staff see every pending request, can sort the displayed list, and can serve the next request in line. |

### Screenshots

| Campus Map (shortest route) | Campus Directory (autocomplete) | Request Logs (staff view) |
|---|---|---|
| ![Campus map](screens/04_map_route.png) | ![Directory autocomplete](screens/13_directory_autocomplete.png) | ![Staff request logs](screens/12_log_staff.png) |

More screenshots are in the [`screens/`](screens) folder.

---

## Data structures and algorithms

### Data structures (package `smap.ds`)

| Data structure | File | Where it is used | Main operations |
|---|---|---|---|
| Dynamic array | `DynamicArray.java` | General lists, recent searches, request lists | get O(1), add O(1) amortized |
| Doubly linked list | `DoublyLinkedList.java` | Step-by-step route (Next / Previous Step) | add at either end O(1), move one step O(1) |
| Stack | `HistoryStack.java` | Back button (screen history) | push / pop O(1) |
| Linked queue (FIFO) | `LinkedQueue.java` | Service request line; BFS | enqueue / dequeue O(1) |
| Hash table (separate chaining) | `HashTable.java` | Directory search by exact name; duplicate request check | put / get O(1) expected; rehash at load factor 0.75 |
| General tree | `CampusTree.java` | Building → floor → office hierarchy | path lookup O(depth), traversal O(n) |
| Weighted graph (adjacency list) | `CampusGraph.java` | Campus map: 66 vertices (37 places, 29 walkway junctions) and 70 walkways weighted in meters | neighbors of a vertex O(degree) |
| Binary min-heap (priority queue) | `BinaryHeap.java` | Dijkstra's algorithm | insert / extractMin O(log n) |
| Prefix tree (trie) | `PrefixTree.java` | Autocomplete while typing in the directory | insert / prefix lookup O(m) for m characters |

### Algorithms (package `smap.algo` and `smap.service`)

| Algorithm | File | Purpose | Time complexity |
|---|---|---|---|
| Dijkstra with a binary heap | `RouteFinder.java` | Shortest walking distance; can skip an avoided area | O((V + E) log V) |
| Dijkstra with an array (kept for comparison) | `RouteFinder.java` | Benchmark baseline | O(V²) |
| Breadth-first search | `RouteFinder.java` | Route with the fewest stops | O(V + E) |
| Recursive backtracking | `AlternativeRouteFinder.java` | Up to three alternative routes, shortest first; long branches are cut early | exponential in the worst case, limited by pruning |
| Merge sort (stable) | `Sorting.java` | Sorting the staff's displayed request list (sorts a copy, so the queue order never changes); sorting suggestions | O(n log n) |
| Insertion sort (kept for comparison) | `Sorting.java` | Benchmark baseline | O(n²) |
| Binary search | `Searching.java` | Ticket tracking (tickets are stored in increasing order) | O(log n) |
| Linear search (kept for comparison) | `Searching.java` | Benchmark baseline | O(n) |
| Sequential search | `AuthService.java` | Finding the login account | O(n) |

---

## System architecture

The program has four layers. Swing screens never contain algorithm code; they only read input and show results.

```mermaid
flowchart TD
    A["GUI layer (smap.gui)<br/>Login · Dashboard · Menu · Map · Directory · Service · Log"]
    B["Service layer (smap.service)<br/>AuthService · CampusService · RequestService · CampusDataLoader"]
    C["Algorithm layer (smap.algo)<br/>RouteFinder · AlternativeRouteFinder · Sorting · Searching"]
    D["Data structures (smap.ds)<br/>DynamicArray · DoublyLinkedList · HistoryStack · LinkedQueue · HashTable<br/>CampusTree · CampusGraph · BinaryHeap · PrefixTree"]
    E[("Campus data (data/)<br/>locations.csv · paths.csv · directory.csv")]
    A --> B --> C --> D
    E --> B
```

Example: when a user clicks **Get Directions**, the Map screen calls `CampusService`, which validates the input and calls `RouteFinder`. `RouteFinder` runs Dijkstra on the `CampusGraph` using the `BinaryHeap`. The resulting path is stored in a `DoublyLinkedList` and drawn on the map.

---

## Project structure

```
smap/
├── src/smap/
│   ├── Main.java                  Program entry point
│   ├── gui/                       Swing screens
│   │   ├── Login.java             Login window
│   │   ├── Dashboard.java         Main window and screen switching (history stack)
│   │   ├── Menu.java              Main menu
│   │   ├── Map.java               Campus map and directions
│   │   ├── CampusMapCanvas.java   Draws the campus map and the route
│   │   ├── Directory.java         Campus directory and autocomplete
│   │   ├── Service.java           Service request form
│   │   ├── Log.java               Request logs, sorting, ticket tracking, Serve Next
│   │   ├── ScreenPanel.java       Shared screen layout
│   │   ├── Theme.java             Colors and fonts
│   │   └── AppContext.java        Shared services passed to every screen
│   ├── service/                   Application logic
│   │   ├── AuthService.java       Login checking
│   │   ├── CampusService.java     Routes, directory search, recent searches
│   │   ├── RequestService.java    Request validation, duplicate check, queue, tickets
│   │   ├── CampusDataLoader.java  Reads and validates the CSV files
│   │   ├── Notifier.java          Message interface
│   │   └── DialogNotifier.java    Shows messages in dialog boxes
│   ├── algo/                      Algorithms
│   │   ├── RouteFinder.java
│   │   ├── AlternativeRouteFinder.java
│   │   ├── Sorting.java
│   │   └── Searching.java
│   ├── ds/                        Custom data structures
│   │   ├── DynamicArray.java
│   │   ├── DoublyLinkedList.java
│   │   ├── HistoryStack.java
│   │   ├── LinkedQueue.java
│   │   ├── HashTable.java
│   │   ├── CampusTree.java
│   │   ├── CampusGraph.java
│   │   ├── BinaryHeap.java
│   │   └── PrefixTree.java
│   └── model/                     Data classes
│       ├── Location.java · Edge.java · RouteResult.java
│       ├── DirectoryEntry.java · Request.java · UserAccount.java
├── test/smap/
│   ├── test/                      Logic tests (TestRunner, LogicTests, FinalTests, TestRecorder)
│   └── gui/                       GUI tests, benchmarks, screenshot tool
├── data/                          Campus data (CSV files)
├── screens/                       Screenshots of the system
├── build.bat · run.bat            Build and run on Windows
├── build.sh · run.sh              Build and run on macOS / Linux
├── test-results.tsv               Results of the 90 automated tests
└── benchmark-results.tsv          Timing results of the performance tests
```

---

## Requirements and dependencies

| Requirement | Details |
|---|---|
| Java | **JDK 17 or later.** The code is compiled for Java 17 and was tested with OpenJDK 21. A JRE alone cannot compile the code. |
| External libraries | **None.** The program uses only the standard Java library (Swing for the interface). |
| Build tool | None needed. Plain `javac` is used through the included scripts. Maven and Gradle are not required. |
| Operating system | Windows, macOS, or Linux with a desktop display. |
| Text encoding | Source and data files are UTF-8 (needed for the letter ñ). The build scripts pass `-encoding UTF-8`. |

Check your Java version first:

```bash
java -version
javac -version
```

Both should show version 17 or higher.

---

## How to run the system

First, download the repository: click **Code → Download ZIP** on GitHub and extract it, or run:

```bash
git clone <this repository's URL>
```

Then open a terminal inside the project folder (the folder that contains `src`, `test`, and `data`).

### Windows (Command Prompt)

```bat
build.bat
run.bat
```

### macOS / Linux (Terminal)

```bash
chmod +x build.sh run.sh
./build.sh
./run.sh
```

### Manual commands (any system)

```bash
# Compile all source and test files into the "out" folder
javac --release 17 -encoding UTF-8 -d out $(find src test -name "*.java")

# Run the program; "data" is the folder with the campus CSV files
java -cp out smap.Main data
```

On Windows without the script, list the files first: `dir /s /b src\*.java test\*.java > sources.txt`, then run `javac --release 17 -encoding UTF-8 -d out @sources.txt`.

### IntelliJ IDEA

1. Choose **File → Open** and select the project folder.
2. Go to **File → Project Structure → Project** and set the SDK to JDK 17 or later.
3. Right-click the `src` folder and choose **Mark Directory as → Sources Root**. Mark `test` as **Test Sources Root**.
4. Open `src/smap/Main.java` and click the green Run button beside `main`.
5. If the program cannot find the campus data, open **Run → Edit Configurations**. Set **Program arguments** to `data` and **Working directory** to the project folder.

---

## Configuration and data files

The program reads the campus data from the folder given as the first program argument. If no argument is given, it uses `data`. No other settings, environment variables, or keys are needed.

| File | Contents | Columns |
|---|---|---|
| `data/locations.csv` | 66 graph vertices: 23 buildings, 13 facilities, 1 gate, 29 walkway junctions | `id, code, name, kind, x, y, width, height` |
| `data/paths.csv` | 70 walkways (undirected weighted edges) | `fromId, toId, meters` |
| `data/directory.csv` | 13 offices in the building → floor → office tree, with search aliases | `buildingId, floor, office, category, aliases` (aliases separated by `;`) |

Lines starting with `#` are comments. Invalid rows (wrong number of columns, unknown places, duplicate IDs, self-loops, zero or negative distances) are skipped and reported as warnings in the console, so the program still starts. If a whole data file is missing, the program shows a startup error and closes.

---

## Sample test accounts

The prototype has four built-in accounts for testing. They are **fictional sample accounts**, not real student or staff accounts.

| Username | Password | Role |
|---|---|---|
| `louie01` | `Louie123` | Student |
| `ana02` | `Ana123` | Student |
| `mark03` | `Mark123` | Student |
| `staff01` | `Staff123` | Office Staff |

Usernames and passwords are case-sensitive.

---

## Trying the features

| Feature | Steps | Expected result |
|---|---|---|
| Login validation | Click **Log In** with empty fields | Message: "Please enter your username and password." |
| Shortest route | Map: Main Gate → 10. Fray Luis de Leon Library, **Shortest distance**, **Get Directions** | Route of about 235 m with step-by-step directions |
| Fewest stops | Same places, choose **Fewest stops (BFS)** | Route with the fewest walkway segments |
| Avoided area | Main Gate → Library, avoid **South Walkway Junction** | "No route available" message |
| Alternative routes | Main Gate → 13. Our Lady of Consolation Hall, **Alternative Routes** | Up to three routes, shortest first |
| Autocomplete | Directory: type `gui` or `st` | Matching offices appear as suggestions |
| Exact search | Directory: search `Registrar's Office` | Building, floor, and office path |
| Service request | Service: Registrar, "Request a certificate of enrollment." | Ticket R-0001 is added to the queue |
| Duplicate check | Submit the same request again | Duplicate warning; nothing is added |
| Ticket tracking | Request Logs: type `R-0001`, click **Track Ticket** | Shows the request's place in line |
| Staff sorting | Log in as `staff01`, sort by **Department (A-Z), then queue order** | Display is sorted; queue order is unchanged |
| Serve next | As `staff01`, click **Serve Next Request** | The request at the front is moved to the served list |

---

## Tests and benchmarks

The project includes 90 automated test cases. Logic tests call the data structures and services directly. GUI tests open the real Swing screens, type values, and click buttons.

```bash
# Run all 90 tests (writes test-results.tsv)
java -cp out smap.test.TestRunner data

# Run the performance benchmarks (writes benchmark-results.tsv)
java -cp out smap.gui.Benchmark
```

| Test category | Count |
|---|---|
| Normal and correctness | 19 |
| Invalid input | 15 |
| Boundary and special data (empty, duplicate, collision, disconnected, unavailable, resize) | 25 |
| Individual data structure operations | 13 |
| Integration | 14 |
| Recovery and regression | 4 |
| **Total** | **90 (all passed on the final build)** |

Each test's input, expected result, actual result, and status are listed in `test-results.tsv`.

The GUI tests open windows, so they need a desktop display. Benchmark times depend on the computer that runs them.

---

## System resources

| Resource | Minimum |
|---|---|
| Processor | Any processor that runs JDK 17 |
| Memory | About 128 MB of free RAM (the program used about 70 MB at startup on our test computer) |
| Disk space | About 3 MB for the project, plus the JDK |
| Display | 1280 × 800 or larger (the main window is 1100 × 720) |
| Network | Not required. The program runs offline on one computer. |
| Files | The `data/` folder with the three CSV files must be present |

---

## Security and privacy

- The repository contains **no real passwords, API keys, access tokens, database credentials, or personal information**.
- The four login accounts above are fictional sample accounts written into `AuthService.java` for classroom testing only. They do not give access to any real system.
- Student names shown in the program ("Louie", "Ana", "Mark") are sample display names.
- The program does not connect to the internet and does not save any data to disk.

---

## Known limitations

- Building positions follow the UNO-R campus map, but walking distances are **estimates** from the map scale, and most office placements are sample data.
- Requests and recent searches are kept in memory only and are lost when the program closes. The program runs on one computer (no network sharing).
- The login accounts are fixed in the code and the passwords are stored as plain text. This is acceptable only for a classroom prototype.
- There is no GPS, and floors and stairs are not part of the route computation.
- The problem validation survey and the usability evaluation were not conducted yet.
- The prefix tree only finds words that **start** with the typed letters. It does not correct spelling.

---

*S-Map was developed as the final project for CIT10333P – Data Structures and Algorithms, University of Negros Occidental–Recoletos, December 2026.*
