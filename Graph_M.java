import java.util.*;

/**
 * Graph_M.java
 * ─────────────────────────────────────────────────────────────────────────────
 * Core DSA class for the Delhi Metro Route Planner.
 *
 * Data Structure:  Weighted, Undirected Graph using Adjacency List
 *   Storage:       HashMap<String, Vertex>
 *                    key   = station name (e.g. "Rajiv Chowk~BY")
 *                    value = Vertex object containing neighbour map
 *
 * Algorithms implemented:
 *   1. dijkstra()           – shortest distance OR time (Dijkstra + min-heap)
 *   2. Get_Minimum_Distance – path string with minimum distance
 *   3. Get_Minimum_Time     – path string with minimum time
 *   4. get_Interchanges()   – parse path string to list interchange stations
 *   5. hasPath()            – BFS/DFS connectivity check
 *
 * Station naming convention:
 *   "Station Name~LineCodes"   e.g.  "Kashmere Gate~RY"  (Red + Yellow)
 *   The ~suffix is used by get_Interchanges() to detect line changes.
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class Graph_M {

    // ═════════════════════════════════════════════════
    //  INNER / HELPER CLASSES
    // ═════════════════════════════════════════════════

    /**
     * Vertex – represents one metro station node.
     * nbrs maps each directly-connected neighbour station name
     * to the distance (edge weight) in kilometres.
     */
    static class Vertex {
        HashMap<String, Integer> nbrs = new HashMap<>();
    }

    /**
     * DijkstraPair – element type stored inside the min-heap.
     * Wraps the three values that Dijkstra needs to track per node:
     *   vname  = which station this entry is for
     *   psf    = path-so-far (encoded string of stations visited)
     *   cost   = best known total cost (km or seconds) to reach vname
     */
    static class DijkstraPair implements Comparable<DijkstraPair> {
        String vname;
        String psf;
        int    cost;

        @Override
        public int compareTo(DijkstraPair other) {
            return Integer.compare(this.cost, other.cost);
        }
    }

    /**
     * Pair – element type used in the stack-based path traversal
     * inside Get_Minimum_Distance and Get_Minimum_Time.
     */
    private class Pair {
        String vname;
        String psf;
        int    min_dis;
        int    min_time;
    }

    // ═════════════════════════════════════════════════
    //  GRAPH STORAGE
    // ═════════════════════════════════════════════════

    HashMap<String, Vertex> vtces;  // the complete graph: station-name → Vertex

    public Graph_M() {
        vtces = new HashMap<>();
    }

    // ═════════════════════════════════════════════════
    //  BASIC GRAPH OPERATIONS
    // ═════════════════════════════════════════════════

    public int numVertex() {
        return vtces.size();
    }

    public int numEdges() {
        int count = 0;
        for (String key : vtces.keySet()) {
            count += vtces.get(key).nbrs.size();
        }
        return count / 2;  // each undirected edge is stored twice
    }

    public boolean containsVertex(String vname) {
        return vtces.containsKey(vname);
    }

    public void addVertex(String vname) {
        Vertex vtx = new Vertex();
        vtces.put(vname, vtx);
    }

    public void removeVertex(String vname) {
        Vertex vtx = vtces.get(vname);
        if (vtx == null) return;
        for (String nbr : new ArrayList<>(vtx.nbrs.keySet())) {
            vtces.get(nbr).nbrs.remove(vname);
        }
        vtces.remove(vname);
    }

    public boolean containsEdge(String v1, String v2) {
        return vtces.containsKey(v1)
            && vtces.containsKey(v2)
            && vtces.get(v1).nbrs.containsKey(v2);
    }

    /**
     * addEdge – links two stations bidirectionally (undirected graph).
     * Both directions are stored because a train can travel either way
     * on the same track.
     */
    public void addEdge(String v1, String v2, int value) {
        if (!containsVertex(v1) || !containsVertex(v2)) return;
        if (containsEdge(v1, v2)) return;
        vtces.get(v1).nbrs.put(v2, value);
        vtces.get(v2).nbrs.put(v1, value);
    }

    public void removeEdge(String v1, String v2) {
        if (!containsEdge(v1, v2)) return;
        vtces.get(v1).nbrs.remove(v2);
        vtces.get(v2).nbrs.remove(v1);
    }

    // ═════════════════════════════════════════════════
    //  DISPLAY HELPERS
    // ═════════════════════════════════════════════════

    public void display_Map() {
        System.out.println("\n╔══════════════════════════════════╗");
        System.out.println("║         DELHI METRO MAP          ║");
        System.out.println("╚══════════════════════════════════╝");
        for (String key : vtces.keySet()) {
            String stName = key.split("~")[0];
            System.out.println("\n  " + stName + " ──►");
            Vertex vtx = vtces.get(key);
            for (String nbr : vtx.nbrs.keySet()) {
                System.out.printf("      %-35s  %d km%n",
                    nbr.split("~")[0], vtx.nbrs.get(nbr));
            }
        }
        System.out.println("\n  Total Stations : " + numVertex());
        System.out.println("  Total Edges    : " + numEdges());
    }

    public void display_Stations() {
        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║    LIST OF STATIONS IN DELHI METRO MAP       ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");
        ArrayList<String> keys = new ArrayList<>(vtces.keySet());
        Collections.sort(keys);
        int i = 1;
        for (String key : keys) {
            String name = key.split("~")[0];
            String line = key.contains("~") ? "  [Line: " + key.split("~")[1] + "]" : "";
            System.out.printf("  %3d.  %-35s %s%n", i++, name, line);
        }
        System.out.println("\n  Total: " + keys.size() + " stations\n");
    }

    // ═════════════════════════════════════════════════
    //  BFS – CONNECTIVITY CHECK
    // ═════════════════════════════════════════════════

    public boolean hasPath(String src, String dst, HashMap<String, Boolean> processed) {
        if (containsEdge(src, dst)) return true;
        processed.put(src, true);
        Vertex vtx = vtces.get(src);
        for (String nbr : vtx.nbrs.keySet()) {
            if (!processed.containsKey(nbr)) {
                if (hasPath(nbr, dst, processed)) return true;
            }
        }
        return false;
    }

    // ═════════════════════════════════════════════════
    //  DIJKSTRA'S ALGORITHM
    //  ─────────────────────────────────────────────
    //  nan = false  →  Distance mode: edge cost = km
    //  nan = true   →  Time mode:     edge cost = 120 + 40 * km
    //                  (120s fixed boarding/dwell + ~40s/km travel speed)
    //
    //  Time Complexity  : O((V + E) log V)
    //  Space Complexity : O(V + E)
    // ═════════════════════════════════════════════════

    public int dijkstra(String src, String dst, boolean nan) {

        // dist[] – best known cost to reach every station
        HashMap<String, Integer> dist = new HashMap<>();
        for (String key : vtces.keySet()) dist.put(key, Integer.MAX_VALUE);
        dist.put(src, 0);

        // visited[] – stations whose shortest distance is finalised
        HashMap<String, Boolean> visited = new HashMap<>();

        // Min-heap (custom Heap.java) – always pops the cheapest unvisited station
        Heap heap = new Heap();
        DijkstraPair sp = new DijkstraPair();
        sp.vname = src;
        sp.cost  = 0;
        sp.psf   = src;
        heap.add(sp);

        while (!heap.isEmpty()) {
            DijkstraPair rp = heap.remove();           // pop cheapest

            if (visited.containsKey(rp.vname)) continue;
            visited.put(rp.vname, true);               // finalise this vertex

            if (rp.vname.equals(dst)) return rp.cost;  // reached destination

            // ── EDGE RELAXATION ──
            Vertex rpvtx = vtces.get(rp.vname);
            for (String nbr : rpvtx.nbrs.keySet()) {
                if (!visited.containsKey(nbr)) {
                    int ew = rpvtx.nbrs.get(nbr);

                    // Cost formula switches between distance and time modes
                    int newCost = nan
                        ? rp.cost + 120 + 40 * ew   // TIME:     120s fixed + 40s/km
                        : rp.cost + ew;              // DISTANCE: raw km

                    if (newCost < dist.get(nbr)) {
                        dist.put(nbr, newCost);
                        DijkstraPair np = new DijkstraPair();
                        np.vname = nbr;
                        np.cost  = newCost;
                        np.psf   = rp.psf + nbr;
                        heap.add(np);
                    }
                }
            }
        }
        return Integer.MAX_VALUE; // no path found
    }

    // ═════════════════════════════════════════════════
    //  GET MINIMUM DISTANCE – returns path string
    // ═════════════════════════════════════════════════

    public String Get_Minimum_Distance(String src, String dst) {
        int min = Integer.MAX_VALUE;
        HashMap<String, Boolean> processed = new HashMap<>();
        String ans = "";

        Stack<Pair> stack = new Stack<>();
        Pair sp = new Pair();
        sp.vname   = src;
        sp.psf     = src + "  ";
        sp.min_dis = 0;
        sp.min_time = 0;
        stack.push(sp);

        while (!stack.isEmpty()) {
            Pair rp = stack.pop();
            if (processed.containsKey(rp.vname)) continue;
            processed.put(rp.vname, true);

            if (rp.vname.equals(dst)) {
                if (rp.min_dis < min) {
                    min = rp.min_dis;
                    ans = rp.psf;
                }
                continue;
            }

            for (String nbr : vtces.get(rp.vname).nbrs.keySet()) {
                if (!processed.containsKey(nbr)) {
                    Pair np = new Pair();
                    np.vname   = nbr;
                    np.psf     = rp.psf + nbr + "  ";
                    np.min_dis = rp.min_dis + vtces.get(rp.vname).nbrs.get(nbr);
                    stack.push(np);
                }
            }
        }
        return ans + min;
    }

    // ═════════════════════════════════════════════════
    //  GET MINIMUM TIME – returns path string
    // ═════════════════════════════════════════════════

    public String Get_Minimum_Time(String src, String dst) {
        int min = Integer.MAX_VALUE;
        HashMap<String, Boolean> processed = new HashMap<>();
        String ans = "";

        Stack<Pair> stack = new Stack<>();
        Pair sp = new Pair();
        sp.vname    = src;
        sp.psf      = src + "  ";
        sp.min_dis  = 0;
        sp.min_time = 0;
        stack.push(sp);

        while (!stack.isEmpty()) {
            Pair rp = stack.pop();
            if (processed.containsKey(rp.vname)) continue;
            processed.put(rp.vname, true);

            if (rp.vname.equals(dst)) {
                if (rp.min_time < min) {
                    min = rp.min_time;
                    ans = rp.psf;
                }
                continue;
            }

            for (String nbr : vtces.get(rp.vname).nbrs.keySet()) {
                if (!processed.containsKey(nbr)) {
                    int ew = vtces.get(rp.vname).nbrs.get(nbr);
                    Pair np = new Pair();
                    np.vname    = nbr;
                    np.psf      = rp.psf + nbr + "  ";
                    np.min_dis  = rp.min_dis + ew;
                    np.min_time = rp.min_time + 120 + 40 * ew;
                    stack.push(np);
                }
            }
        }
        return ans + (double) min / 60 + " minutes";
    }

    // ═════════════════════════════════════════════════
    //  INTERCHANGE DETECTION
    //  Parses the path string produced by Get_Minimum_Distance
    //  / Get_Minimum_Time and flags stations where the line
    //  code (the ~suffix) changes – those are interchange points.
    // ═════════════════════════════════════════════════

    public ArrayList<String> get_Interchanges(String str) {
        ArrayList<String> arr = new ArrayList<>();
        String[] res = str.split("  ");

        arr.add(res[0]);
        int count = 0;

        for (int i = 1; i < res.length - 1; i++) {
            // Extract line code from suffix, e.g. "Rajiv Chowk~BY" → "BY"
            String[] prev = res[i - 1].split("~");
            String[] curr = res[i].split("~");

            String prevLine = (prev.length > 1) ? prev[1] : "";
            String currLine = (curr.length > 1) ? curr[1] : "";

            if (!prevLine.equals(currLine)) {
                // Line changed – this is an interchange station
                arr.add("==> Change at: " + curr[0]
                    + "  [ " + prevLine + " → " + currLine + " ]");
                count++;
            } else {
                arr.add(res[i]);
            }
        }

        arr.add(res[res.length - 1]);
        arr.add("\nTotal Interchanges: " + count);
        return arr;
    }

    // ═════════════════════════════════════════════════
    //  CREATE METRO MAP – hardcoded station & edge data
    //  Covers all 4 lines: Yellow (Y), Blue (B), Red (R), Violet (V)
    // ═════════════════════════════════════════════════

    public static void Create_Metro_Map(Graph_M g) {

        // ──────────────── YELLOW LINE (Y) ────────────────
        g.addVertex("Samaypur Badli~Y");
        g.addVertex("Rohini Sector 18, 19~Y");
        g.addVertex("Haiderpur Badli Mor~Y");
        g.addVertex("Jahangirpuri~Y");
        g.addVertex("Adarsh Nagar~Y");
        g.addVertex("Azadpur~Y");
        g.addVertex("Model Town~Y");
        g.addVertex("GTB Nagar~Y");
        g.addVertex("Vishwavidyalaya~Y");
        g.addVertex("Vidhan Sabha~Y");
        g.addVertex("Civil Lines~Y");
        g.addVertex("Kashmere Gate~RY");    // interchange: Red + Yellow
        g.addVertex("Chandni Chowk~Y");
        g.addVertex("Chawri Bazar~Y");
        g.addVertex("New Delhi~Y");
        g.addVertex("Rajiv Chowk~BY");      // interchange: Blue + Yellow
        g.addVertex("Patel Chowk~Y");
        g.addVertex("Central Secretariat~YV"); // interchange: Yellow + Violet
        g.addVertex("Udyog Bhawan~Y");
        g.addVertex("Lok Kalyan Marg~Y");
        g.addVertex("Jorbagh~Y");
        g.addVertex("INA~Y");
        g.addVertex("AIIMS~Y");
        g.addVertex("Green Park~Y");
        g.addVertex("Hauz Khas~Y");
        g.addVertex("Malviya Nagar~Y");
        g.addVertex("Saket~Y");
        g.addVertex("Qutab Minar~Y");
        g.addVertex("Chhatarpur~Y");
        g.addVertex("Sultanpur~Y");
        g.addVertex("Ghitorni~Y");
        g.addVertex("Arjan Garh~Y");
        g.addVertex("Guru Dronacharya~Y");
        g.addVertex("Sikandarpur~Y");
        g.addVertex("MG Road~Y");
        g.addVertex("IFFCO Chowk~Y");
        g.addVertex("Huda City Centre~Y");

        g.addEdge("Samaypur Badli~Y",        "Rohini Sector 18, 19~Y",  2);
        g.addEdge("Rohini Sector 18, 19~Y",  "Haiderpur Badli Mor~Y",   2);
        g.addEdge("Haiderpur Badli Mor~Y",   "Jahangirpuri~Y",           2);
        g.addEdge("Jahangirpuri~Y",          "Adarsh Nagar~Y",           2);
        g.addEdge("Adarsh Nagar~Y",          "Azadpur~Y",                2);
        g.addEdge("Azadpur~Y",               "Model Town~Y",             2);
        g.addEdge("Model Town~Y",            "GTB Nagar~Y",              2);
        g.addEdge("GTB Nagar~Y",             "Vishwavidyalaya~Y",        2);
        g.addEdge("Vishwavidyalaya~Y",       "Vidhan Sabha~Y",           2);
        g.addEdge("Vidhan Sabha~Y",          "Civil Lines~Y",            2);
        g.addEdge("Civil Lines~Y",           "Kashmere Gate~RY",         2);
        g.addEdge("Kashmere Gate~RY",        "Chandni Chowk~Y",          2);
        g.addEdge("Chandni Chowk~Y",         "Chawri Bazar~Y",           2);
        g.addEdge("Chawri Bazar~Y",          "New Delhi~Y",              2);
        g.addEdge("New Delhi~Y",             "Rajiv Chowk~BY",           2);
        g.addEdge("Rajiv Chowk~BY",          "Patel Chowk~Y",            2);
        g.addEdge("Patel Chowk~Y",           "Central Secretariat~YV",   2);
        g.addEdge("Central Secretariat~YV",  "Udyog Bhawan~Y",           2);
        g.addEdge("Udyog Bhawan~Y",          "Lok Kalyan Marg~Y",        2);
        g.addEdge("Lok Kalyan Marg~Y",       "Jorbagh~Y",                2);
        g.addEdge("Jorbagh~Y",               "INA~Y",                    2);
        g.addEdge("INA~Y",                   "AIIMS~Y",                  2);
        g.addEdge("AIIMS~Y",                 "Green Park~Y",             2);
        g.addEdge("Green Park~Y",            "Hauz Khas~Y",              2);
        g.addEdge("Hauz Khas~Y",             "Malviya Nagar~Y",          2);
        g.addEdge("Malviya Nagar~Y",         "Saket~Y",                  2);
        g.addEdge("Saket~Y",                 "Qutab Minar~Y",            2);
        g.addEdge("Qutab Minar~Y",           "Chhatarpur~Y",             2);
        g.addEdge("Chhatarpur~Y",            "Sultanpur~Y",              2);
        g.addEdge("Sultanpur~Y",             "Ghitorni~Y",               2);
        g.addEdge("Ghitorni~Y",              "Arjan Garh~Y",             2);
        g.addEdge("Arjan Garh~Y",            "Guru Dronacharya~Y",       2);
        g.addEdge("Guru Dronacharya~Y",      "Sikandarpur~Y",            2);
        g.addEdge("Sikandarpur~Y",           "MG Road~Y",                2);
        g.addEdge("MG Road~Y",               "IFFCO Chowk~Y",            2);
        g.addEdge("IFFCO Chowk~Y",           "Huda City Centre~Y",       2);

        // ──────────────── BLUE LINE (B) ────────────────
        g.addVertex("Dwarka Sector 21~B");
        g.addVertex("Dwarka Sector 8~B");
        g.addVertex("Dwarka Sector 9~B");
        g.addVertex("Dwarka Sector 10~B");
        g.addVertex("Dwarka Sector 11~B");
        g.addVertex("Dwarka Sector 12~B");
        g.addVertex("Dwarka Sector 13~B");
        g.addVertex("Dwarka Sector 14~B");
        g.addVertex("Dwarka~B");
        g.addVertex("Nawada~B");
        g.addVertex("Uttam Nagar West~B");
        g.addVertex("Uttam Nagar East~B");
        g.addVertex("Janakpuri West~B");
        g.addVertex("Janakpuri East~B");
        g.addVertex("Tilak Nagar~B");
        g.addVertex("Subhash Nagar~B");
        g.addVertex("Tagore Garden~B");
        g.addVertex("Rajouri Garden~B");
        g.addVertex("Ramesh Nagar~B");
        g.addVertex("Moti Nagar~B");
        g.addVertex("Kirti Nagar~B");
        g.addVertex("Shadipur~B");
        g.addVertex("Patel Nagar~B");
        g.addVertex("Rajendra Place~B");
        g.addVertex("Karol Bagh~B");
        g.addVertex("Jhandewalan~B");
        g.addVertex("R.K. Ashram Marg~B");
        g.addVertex("Barakhamba Road~B");
        g.addVertex("Mandi House~BV");     // interchange: Blue + Violet
        g.addVertex("Supreme Court~B");
        g.addVertex("Indraprastha~B");
        g.addVertex("Yamuna Bank~B");
        g.addVertex("Akshardham~B");
        g.addVertex("Mayur Vihar Phase 1~B");
        g.addVertex("Mayur Vihar Extension~B");
        g.addVertex("New Ashok Nagar~B");
        g.addVertex("Noida Sector 15~B");
        g.addVertex("Noida Sector 16~B");
        g.addVertex("Noida Sector 18~B");
        g.addVertex("Botanical Garden~B");
        g.addVertex("Golf Course~B");
        g.addVertex("Noida City Centre~B");
        g.addVertex("Noida Sector 34~B");
        g.addVertex("Noida Electronic City~B");

        g.addEdge("Dwarka Sector 21~B",    "Dwarka Sector 8~B",         2);
        g.addEdge("Dwarka Sector 8~B",     "Dwarka Sector 9~B",         2);
        g.addEdge("Dwarka Sector 9~B",     "Dwarka Sector 10~B",        2);
        g.addEdge("Dwarka Sector 10~B",    "Dwarka Sector 11~B",        2);
        g.addEdge("Dwarka Sector 11~B",    "Dwarka Sector 12~B",        2);
        g.addEdge("Dwarka Sector 12~B",    "Dwarka Sector 13~B",        2);
        g.addEdge("Dwarka Sector 13~B",    "Dwarka Sector 14~B",        2);
        g.addEdge("Dwarka Sector 14~B",    "Dwarka~B",                  2);
        g.addEdge("Dwarka~B",              "Nawada~B",                  2);
        g.addEdge("Nawada~B",              "Uttam Nagar West~B",        2);
        g.addEdge("Uttam Nagar West~B",    "Uttam Nagar East~B",        2);
        g.addEdge("Uttam Nagar East~B",    "Janakpuri West~B",          2);
        g.addEdge("Janakpuri West~B",      "Janakpuri East~B",          2);
        g.addEdge("Janakpuri East~B",      "Tilak Nagar~B",             2);
        g.addEdge("Tilak Nagar~B",         "Subhash Nagar~B",           2);
        g.addEdge("Subhash Nagar~B",       "Tagore Garden~B",           2);
        g.addEdge("Tagore Garden~B",       "Rajouri Garden~B",          2);
        g.addEdge("Rajouri Garden~B",      "Ramesh Nagar~B",            2);
        g.addEdge("Ramesh Nagar~B",        "Moti Nagar~B",              2);
        g.addEdge("Moti Nagar~B",          "Kirti Nagar~B",             2);
        g.addEdge("Kirti Nagar~B",         "Shadipur~B",                2);
        g.addEdge("Shadipur~B",            "Patel Nagar~B",             2);
        g.addEdge("Patel Nagar~B",         "Rajendra Place~B",          2);
        g.addEdge("Rajendra Place~B",      "Karol Bagh~B",              2);
        g.addEdge("Karol Bagh~B",          "Jhandewalan~B",             2);
        g.addEdge("Jhandewalan~B",         "R.K. Ashram Marg~B",        2);
        g.addEdge("R.K. Ashram Marg~B",    "Rajiv Chowk~BY",            2);
        g.addEdge("Rajiv Chowk~BY",        "Barakhamba Road~B",         2);
        g.addEdge("Barakhamba Road~B",     "Mandi House~BV",            2);
        g.addEdge("Mandi House~BV",        "Supreme Court~B",           2);
        g.addEdge("Supreme Court~B",       "Indraprastha~B",            2);
        g.addEdge("Indraprastha~B",        "Yamuna Bank~B",             2);
        g.addEdge("Yamuna Bank~B",         "Akshardham~B",              2);
        g.addEdge("Akshardham~B",          "Mayur Vihar Phase 1~B",     2);
        g.addEdge("Mayur Vihar Phase 1~B", "Mayur Vihar Extension~B",   2);
        g.addEdge("Mayur Vihar Extension~B","New Ashok Nagar~B",        2);
        g.addEdge("New Ashok Nagar~B",     "Noida Sector 15~B",         2);
        g.addEdge("Noida Sector 15~B",     "Noida Sector 16~B",         2);
        g.addEdge("Noida Sector 16~B",     "Noida Sector 18~B",         2);
        g.addEdge("Noida Sector 18~B",     "Botanical Garden~B",        2);
        g.addEdge("Botanical Garden~B",    "Golf Course~B",             2);
        g.addEdge("Golf Course~B",         "Noida City Centre~B",       2);
        g.addEdge("Noida City Centre~B",   "Noida Sector 34~B",         2);
        g.addEdge("Noida Sector 34~B",     "Noida Electronic City~B",   2);

        // ──────────────── RED LINE (R) ────────────────
        g.addVertex("Rithala~R");
        g.addVertex("Rohini West~R");
        g.addVertex("Rohini East~R");
        g.addVertex("Pitampura~R");
        g.addVertex("Kohat Enclave~R");
        g.addVertex("Netaji Subhash Place~R");
        g.addVertex("Keshav Puram~R");
        g.addVertex("Kanhaiya Nagar~R");
        g.addVertex("Inderlok~R");
        g.addVertex("Shastri Nagar~R");
        g.addVertex("Pratap Nagar~R");
        g.addVertex("Pulbangash~R");
        g.addVertex("Tis Hazari~R");
        // Kashmere Gate~RY already added under Yellow
        g.addVertex("Lal Qila~R");
        g.addVertex("Jama Masjid~R");
        g.addVertex("Delhi Gate~R");
        g.addVertex("ITO~RV");             // interchange: Red + Violet
        g.addVertex("Pragati Maidan~R");
        g.addVertex("Indraprastha~R");
        g.addVertex("Shastri Park~R");
        g.addVertex("Seelampur~R");
        g.addVertex("Welcome~R");
        g.addVertex("Shahdara~R");
        g.addVertex("Mansarovar Park~R");
        g.addVertex("Jhilmil~R");
        g.addVertex("Dilshad Garden~R");
        g.addVertex("Shaheed Nagar~R");
        g.addVertex("Raj Bagh~R");
        g.addVertex("Vivek Vihar~R");
        g.addVertex("Karkarduma~R");
        g.addVertex("Karkarduma Court~R");
        g.addVertex("Anand Vihar ISBT~R");
        g.addVertex("Vaishali~R");

        g.addEdge("Rithala~R",               "Rohini West~R",          2);
        g.addEdge("Rohini West~R",           "Rohini East~R",          2);
        g.addEdge("Rohini East~R",           "Pitampura~R",            2);
        g.addEdge("Pitampura~R",             "Kohat Enclave~R",        2);
        g.addEdge("Kohat Enclave~R",         "Netaji Subhash Place~R", 2);
        g.addEdge("Netaji Subhash Place~R",  "Keshav Puram~R",         2);
        g.addEdge("Keshav Puram~R",          "Kanhaiya Nagar~R",       2);
        g.addEdge("Kanhaiya Nagar~R",        "Inderlok~R",             2);
        g.addEdge("Inderlok~R",              "Shastri Nagar~R",        2);
        g.addEdge("Shastri Nagar~R",         "Pratap Nagar~R",         2);
        g.addEdge("Pratap Nagar~R",          "Pulbangash~R",           2);
        g.addEdge("Pulbangash~R",            "Tis Hazari~R",           2);
        g.addEdge("Tis Hazari~R",            "Kashmere Gate~RY",       2);
        g.addEdge("Kashmere Gate~RY",        "Lal Qila~R",             2);
        g.addEdge("Lal Qila~R",             "Jama Masjid~R",           2);
        g.addEdge("Jama Masjid~R",          "Delhi Gate~R",            2);
        g.addEdge("Delhi Gate~R",           "ITO~RV",                  2);
        g.addEdge("ITO~RV",                 "Pragati Maidan~R",        2);
        g.addEdge("Pragati Maidan~R",       "Indraprastha~R",          2);
        g.addEdge("Indraprastha~R",         "Shastri Park~R",          2);
        g.addEdge("Shastri Park~R",         "Seelampur~R",             2);
        g.addEdge("Seelampur~R",            "Welcome~R",               2);
        g.addEdge("Welcome~R",              "Shahdara~R",              2);
        g.addEdge("Shahdara~R",             "Mansarovar Park~R",       2);
        g.addEdge("Mansarovar Park~R",      "Jhilmil~R",               2);
        g.addEdge("Jhilmil~R",             "Dilshad Garden~R",         2);
        g.addEdge("Dilshad Garden~R",      "Shaheed Nagar~R",          2);
        g.addEdge("Shaheed Nagar~R",       "Raj Bagh~R",               2);
        g.addEdge("Raj Bagh~R",            "Vivek Vihar~R",            2);
        g.addEdge("Vivek Vihar~R",         "Karkarduma~R",             2);
        g.addEdge("Karkarduma~R",          "Karkarduma Court~R",       2);
        g.addEdge("Karkarduma Court~R",    "Anand Vihar ISBT~R",       2);
        g.addEdge("Anand Vihar ISBT~R",    "Vaishali~R",               2);

        // ──────────────── VIOLET LINE (V) ────────────────
        g.addVertex("Escorts Mujesar~V");
        g.addVertex("Raja Nahar Singh~V");
        g.addVertex("Ballabhgarh~V");
        g.addVertex("Old Faridabad~V");
        g.addVertex("Neelam Chowk Ajronda~V");
        g.addVertex("Bata Chowk~V");
        g.addVertex("Noida Mor~V");
        g.addVertex("Faridabad~V");
        g.addVertex("Sarai~V");
        g.addVertex("NIT Faridabad~V");
        g.addVertex("Badkhal Mor~V");
        g.addVertex("Mewala Maharajpur~V");
        g.addVertex("Sector 28~V");
        g.addVertex("Badarpur Border~V");
        g.addVertex("Sarita Vihar~V");
        g.addVertex("Mohan Estate~V");
        g.addVertex("Tughlakabad~V");
        g.addVertex("Govind Puri~V");
        g.addVertex("Harkesh Nagar Okhla~V");
        g.addVertex("Jasola Apollo~V");
        g.addVertex("Okhla Vihar~V");
        g.addVertex("Jamia Millia Islamia~V");
        g.addVertex("Sukhdev Vihar~V");
        g.addVertex("Okhla NSIC~V");
        g.addVertex("Kalkaji Mandir~YV");   // interchange: Yellow + Violet
        g.addVertex("Nehru Place~V");
        g.addVertex("Kailash Colony~V");
        g.addVertex("Moolchand~V");
        g.addVertex("Lajpat Nagar~V");
        g.addVertex("Vinobapuri~V");
        g.addVertex("Ashram~V");
        g.addVertex("Hazrat Nizamuddin~V");
        g.addVertex("Janpath~V");
        // Mandi House~BV and Central Secretariat~YV and ITO~RV already added

        g.addEdge("Escorts Mujesar~V",       "Raja Nahar Singh~V",       2);
        g.addEdge("Raja Nahar Singh~V",      "Ballabhgarh~V",            2);
        g.addEdge("Ballabhgarh~V",           "Old Faridabad~V",          2);
        g.addEdge("Old Faridabad~V",         "Neelam Chowk Ajronda~V",   2);
        g.addEdge("Neelam Chowk Ajronda~V", "Bata Chowk~V",             2);
        g.addEdge("Bata Chowk~V",           "Noida Mor~V",              2);
        g.addEdge("Noida Mor~V",            "Faridabad~V",              2);
        g.addEdge("Faridabad~V",            "Sarai~V",                  2);
        g.addEdge("Sarai~V",                "NIT Faridabad~V",          2);
        g.addEdge("NIT Faridabad~V",        "Badkhal Mor~V",            2);
        g.addEdge("Badkhal Mor~V",          "Mewala Maharajpur~V",      2);
        g.addEdge("Mewala Maharajpur~V",    "Sector 28~V",              2);
        g.addEdge("Sector 28~V",            "Badarpur Border~V",        2);
        g.addEdge("Badarpur Border~V",      "Sarita Vihar~V",           2);
        g.addEdge("Sarita Vihar~V",         "Mohan Estate~V",           2);
        g.addEdge("Mohan Estate~V",         "Tughlakabad~V",            2);
        g.addEdge("Tughlakabad~V",          "Govind Puri~V",            2);
        g.addEdge("Govind Puri~V",          "Harkesh Nagar Okhla~V",    2);
        g.addEdge("Harkesh Nagar Okhla~V", "Jasola Apollo~V",           2);
        g.addEdge("Jasola Apollo~V",        "Okhla Vihar~V",            2);
        g.addEdge("Okhla Vihar~V",          "Jamia Millia Islamia~V",   2);
        g.addEdge("Jamia Millia Islamia~V", "Sukhdev Vihar~V",          2);
        g.addEdge("Sukhdev Vihar~V",        "Okhla NSIC~V",             2);
        g.addEdge("Okhla NSIC~V",           "Kalkaji Mandir~YV",        2);
        g.addEdge("Kalkaji Mandir~YV",      "Nehru Place~V",            2);
        g.addEdge("Nehru Place~V",          "Kailash Colony~V",         2);
        g.addEdge("Kailash Colony~V",       "Moolchand~V",              2);
        g.addEdge("Moolchand~V",            "Lajpat Nagar~V",           2);
        g.addEdge("Lajpat Nagar~V",         "Vinobapuri~V",             2);
        g.addEdge("Vinobapuri~V",           "Ashram~V",                 2);
        g.addEdge("Ashram~V",               "Hazrat Nizamuddin~V",      2);
        g.addEdge("Hazrat Nizamuddin~V",    "Mandi House~BV",           2);
        g.addEdge("Mandi House~BV",         "Janpath~V",                2);
        g.addEdge("Janpath~V",              "Central Secretariat~YV",   2);
        g.addEdge("Central Secretariat~YV", "ITO~RV",                   2);
    }

    // ═════════════════════════════════════════════════
    //  MAIN – Console Menu Driver
    // ═════════════════════════════════════════════════

    public static void main(String[] args) {
        Graph_M g = new Graph_M();
        Create_Metro_Map(g);
        Scanner sc = new Scanner(System.in);

        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║       WELCOME TO DELHI METRO ROUTE PLANNER       ║");
        System.out.println("║        Powered by Dijkstra's Algorithm           ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        while (true) {
            System.out.println("\n─────────────────────────────────────────────────");
            System.out.println("  1.  List all the stations in the map");
            System.out.println("  2.  Show the metro map");
            System.out.println("  3.  Get shortest distance (source → destination)");
            System.out.println("  4.  Get shortest time    (source → destination)");
            System.out.println("  5.  Get shortest path — distance-wise");
            System.out.println("  6.  Get shortest path — time-wise");
            System.out.println("  7.  Exit");
            System.out.println("─────────────────────────────────────────────────");
            System.out.print("  Enter your choice: ");

            int ch;
            try { ch = Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("  Invalid input."); continue; }

            if (ch == 7) {
                System.out.println("\n  Thank you for using Delhi Metro Route Planner!\n");
                break;
            }
            if (ch == 1) { g.display_Stations(); continue; }
            if (ch == 2) { g.display_Map();      continue; }
            if (ch < 3 || ch > 6) { System.out.println("  Invalid choice."); continue; }

            System.out.print("  Enter source station (exact name with ~line code): ");
            String src = sc.nextLine().trim();
            System.out.print("  Enter destination station (exact name with ~line code): ");
            String dst = sc.nextLine().trim();

            if (!g.containsVertex(src)) { System.out.println("  Source station not found."); continue; }
            if (!g.containsVertex(dst)) { System.out.println("  Destination station not found."); continue; }
            if (src.equals(dst))        { System.out.println("  Source and destination are the same."); continue; }

            switch (ch) {
                case 3:
                    int dist = g.dijkstra(src, dst, false);
                    System.out.println("\n  ✔ Shortest Distance: " + dist + " km");
                    break;

                case 4:
                    int timeSec = g.dijkstra(src, dst, true);
                    System.out.printf("%n  ✔ Shortest Time: %.1f minutes%n", timeSec / 60.0);
                    break;

                case 5:
                    System.out.println("\n  ──── Shortest Path (Distance-wise) ────");
                    String dPath = g.Get_Minimum_Distance(src, dst);
                    for (String s : g.get_Interchanges(dPath)) System.out.println("    " + s);
                    break;

                case 6:
                    System.out.println("\n  ──── Shortest Path (Time-wise) ────");
                    String tPath = g.Get_Minimum_Time(src, dst);
                    for (String s : g.get_Interchanges(tPath)) System.out.println("    " + s);
                    break;
            }
        }
        sc.close();
    }
}
