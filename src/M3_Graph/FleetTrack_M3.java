// FleetTrack — M3 CO3: Graph Algorithms for Fleet Networks
// BFS, DFS, Prim's MST, Kruskal's MST
// Compile: javac FleetTrack_M3.java  |  Run: java FleetTrack_M3
package M3_Graph;
import java.util.*;

// ── Weighted Graph (cities + routes) ─────────────────────────
class Graph {
    int V;
    List<int[]>[] adj;  // adj[u] = list of {v, weight}
    String[] cityNames;

    @SuppressWarnings("unchecked")
    Graph(int v, String[] names) {
        V = v; cityNames = names;
        adj = new List[V];
        for (int i = 0; i < V; i++) adj[i] = new ArrayList<>();
    }

    void addEdge(int u, int v, int w) {
        adj[u].add(new int[]{v, w});
        adj[v].add(new int[]{u, w});
    }

    // ── BFS — Route Connectivity ──────────────────────────────
    void bfs(int src) {
        boolean[] visited = new boolean[V];
        Queue<Integer> queue = new LinkedList<>();
        visited[src] = true; queue.add(src);
        System.out.print("  BFS from " + cityNames[src] + ": ");
        while (!queue.isEmpty()) {
            int u = queue.poll();
            System.out.print(cityNames[u] + " ");
            for (int[] nb : adj[u]) {
                if (!visited[nb[0]]) { visited[nb[0]] = true; queue.add(nb[0]); }
            }
        }
        System.out.println();
    }

    // ── DFS — Loop / Cycle Detection ─────────────────────────
    boolean hasCycle() {
        boolean[] visited = new boolean[V];
        for (int i = 0; i < V; i++)
            if (!visited[i] && dfsUtil(i, visited, -1)) return true;
        return false;
    }

    boolean dfsUtil(int u, boolean[] visited, int parent) {
        visited[u] = true;
        for (int[] nb : adj[u]) {
            if (!visited[nb[0]]) {
                if (dfsUtil(nb[0], visited, u)) return true;
            } else if (nb[0] != parent) return true;
        }
        return false;
    }

    void dfs(int src) {
        boolean[] visited = new boolean[V];
        System.out.print("  DFS from " + cityNames[src] + ": ");
        dfsHelper(src, visited);
        System.out.println();
    }

    void dfsHelper(int u, boolean[] visited) {
        visited[u] = true;
        System.out.print(cityNames[u] + " ");
        for (int[] nb : adj[u])
            if (!visited[nb[0]]) dfsHelper(nb[0], visited);
    }

    // ── Prim's MST ────────────────────────────────────────────
    void primMST() {
        int[] key    = new int[V];
        int[] parent = new int[V];
        boolean[] inMST = new boolean[V];
        Arrays.fill(key, Integer.MAX_VALUE);
        key[0] = 0; parent[0] = -1;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.add(new int[]{0, 0});

        while (!pq.isEmpty()) {
            int u = pq.poll()[0];
            inMST[u] = true;
            for (int[] nb : adj[u]) {
                int v = nb[0], w = nb[1];
                if (!inMST[v] && w < key[v]) {
                    key[v] = w; parent[v] = u;
                    pq.add(new int[]{v, key[v]});
                }
            }
        }

        System.out.println("  Prim's MST edges (optimal fleet network):");
        int total = 0;
        for (int i = 1; i < V; i++) {
            System.out.printf("    %s -- %s  weight=%d%n",
                    cityNames[parent[i]], cityNames[i], key[i]);
            total += key[i];
        }
        System.out.println("  Total MST weight: " + total);
    }

    // ── Kruskal's MST ─────────────────────────────────────────
    void kruskalMST() {
        List<int[]> edges = new ArrayList<>();
        for (int u = 0; u < V; u++)
            for (int[] nb : adj[u])
                if (u < nb[0]) edges.add(new int[]{u, nb[0], nb[1]});
        edges.sort(Comparator.comparingInt(a -> a[2]));

        int[] parent = new int[V];
        for (int i = 0; i < V; i++) parent[i] = i;

        System.out.println("  Kruskal's MST edges:");
        int total = 0, count = 0;
        for (int[] e : edges) {
            int pu = find(parent, e[0]), pv = find(parent, e[1]);
            if (pu != pv) {
                parent[pu] = pv;
                System.out.printf("    %s -- %s  weight=%d%n",
                        cityNames[e[0]], cityNames[e[1]], e[2]);
                total += e[2]; count++;
                if (count == V - 1) break;
            }
        }
        System.out.println("  Total MST weight: " + total);
    }

    int find(int[] parent, int i) {
        if (parent[i] != i) parent[i] = find(parent, parent[i]);
        return parent[i];
    }
}

// ── Main ─────────────────────────────────────────────────────
public class FleetTrack_M3 {
    public static void main(String[] args) {

        System.out.println("=== FleetTrack M3: Graph Algorithms for Fleet Networks ===\n");

        String[] cities = {"Hyderabad", "Mumbai", "Delhi", "Chennai",
                           "Bangalore", "Kolkata", "Pune"};
        Graph g = new Graph(7, cities);

        // Road network with distances (km)
        g.addEdge(0, 1, 711);  // Hyderabad - Mumbai
        g.addEdge(0, 3, 626);  // Hyderabad - Chennai
        g.addEdge(0, 4, 568);  // Hyderabad - Bangalore
        g.addEdge(1, 2, 1415); // Mumbai - Delhi
        g.addEdge(1, 6, 148);  // Mumbai - Pune
        g.addEdge(2, 5, 1472); // Delhi - Kolkata
        g.addEdge(3, 4, 347);  // Chennai - Bangalore
        g.addEdge(4, 5, 1871); // Bangalore - Kolkata
        g.addEdge(6, 0, 560);  // Pune - Hyderabad

        // 1. BFS
        System.out.println("[1] BFS — Route Connectivity Analysis");
        g.bfs(0);

        // 2. DFS
        System.out.println("\n[2] DFS — Route Exploration");
        g.dfs(0);
        System.out.println("  Cycle detected in network: " + g.hasCycle());

        // 3. Prim's MST
        System.out.println("\n[3] Prim's MST — Optimal Fleet Network Design");
        g.primMST();

        // 4. Kruskal's MST
        System.out.println("\n[4] Kruskal's MST — Alternative Optimal Network");
        g.kruskalMST();

        System.out.println("\n--- Complexity Summary ---");
        System.out.printf("%-20s %-15s%n", "Algorithm", "Complexity");
        System.out.printf("%-20s %-15s%n", "BFS",          "O(V + E)");
        System.out.printf("%-20s %-15s%n", "DFS",          "O(V + E)");
        System.out.printf("%-20s %-15s%n", "Prim's MST",   "O(E log V)");
        System.out.printf("%-20s %-15s%n", "Kruskal's MST","O(E log E)");
    }
}
