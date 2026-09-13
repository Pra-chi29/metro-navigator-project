# Metro Navigator — Delhi Metro Route Planner
### Graph-Based Shortest Path System using Dijkstra's Algorithm
**Summer Training Project | Data Structures & Algorithms | B.Tech CSE**

---

## Project Structure

```
metro-navigator-project/
│
├── Graph_M.java              ← CORE DSA FILE: Graph model + Dijkstra algorithm
├── Heap.java                 ← Custom binary min-heap (used inside Dijkstra)
│
├── server/
│   └── MetroServer.java      ← HTTP server: exposes graph as REST API on port 8080
│
├── frontend/
│   └── index.html            ← Animated web dashboard (HTML + CSS + JS)
│
├── run.bat                   ← Windows: compile + run (console mode)
├── run_web.bat               ← Windows: compile + run (web mode with browser)
├── run.sh                    ← Linux/Mac: compile + run (console mode)
├── run_web.sh                ← Linux/Mac: compile + run (web mode with browser)
└── README.md                 ← This file
```

---

## How to Run

### Prerequisites
- Java JDK 11 or higher installed
- `java` and `javac` available in your system PATH

### Option A — Console Mode (menu-driven, no browser needed)
**Windows:**
```
Double-click run.bat
```
**Linux / Mac:**
```bash
chmod +x run.sh
./run.sh
```

### Option B — Web Mode (animated dashboard in browser)
**Windows:**
```
Double-click run_web.bat
```
**Linux / Mac:**
```bash
chmod +x run_web.sh
./run_web.sh
```
Then open **http://localhost:8080** in your browser.

### Option C — Open frontend directly (no Java server, JS-only demo)
Just open `frontend/index.html` in any browser. The page contains its own
JavaScript copy of the Dijkstra algorithm, so it works fully offline without
the Java backend.

---

## What the Project Does (6 Operations)

| # | Operation | Algorithm |
|---|-----------|-----------|
| 1 | List all stations in the metro graph | Iterates HashMap keys |
| 2 | Show the metro map (all connections) | Iterates adjacency list |
| 3 | Shortest **distance** (source → destination) | Dijkstra, edge weight = km |
| 4 | Shortest **time** (source → destination) | Dijkstra, edge weight = 120 + 40×km |
| 5 | Shortest **path** — distance-wise (full itinerary) | Dijkstra + path reconstruction |
| 6 | Shortest **path** — time-wise (full itinerary) | Dijkstra + path reconstruction |

---

## Key DSA Concepts Used

| Concept | Where used |
|---------|-----------|
| **Weighted Undirected Graph** | Metro network in Graph_M.java |
| **Adjacency List** | `HashMap<String, Vertex>` + `HashMap<String, Integer>` |
| **Dijkstra's Algorithm** | `dijkstra()` method in Graph_M.java |
| **Binary Min-Heap** | `Heap.java` — custom priority queue for Dijkstra |
| **Stack-based DFS traversal** | `Get_Minimum_Distance()` / `Get_Minimum_Time()` |
| **String-encoded path + Interchange detection** | `get_Interchanges()` |

---

## Station Naming Convention

Each station is stored as `"Station Name~LineCodes"`:
- `"Rajiv Chowk~BY"` — on Blue and Yellow lines (interchange)
- `"Kashmere Gate~RY"` — on Red and Yellow lines (interchange)
- `"AIIMS~Y"` — only on Yellow line

The `~LineCodes` suffix is used by `get_Interchanges()` to detect where a
commuter must change trains.

---

## Time Complexity

| Operation | Complexity |
|-----------|-----------|
| Add vertex / edge | O(1) average |
| **Dijkstra (heap-based)** | **O((V + E) log V)** |
| Path reconstruction | O(V) |
| Graph storage | O(V + E) space |

---

## Lines Covered

| Line | Colour | Terminus A | Terminus B | Stations |
|------|--------|-----------|-----------|---------|
| Yellow | 🟡 | Samaypur Badli | Huda City Centre | 37 |
| Blue | 🔵 | Dwarka Sector 21 | Noida Electronic City | 44 |
| Red | 🔴 | Rithala | Vaishali | 34 |
| Violet | 🟣 | Escorts Mujesar | Central Secretariat | 35 |

---

*Built by Prachi Sharma, 3rd Year B.Tech CSE*
