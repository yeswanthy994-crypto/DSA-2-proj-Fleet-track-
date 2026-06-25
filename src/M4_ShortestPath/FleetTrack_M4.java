// FleetTrack — M4 CO4: Shortest Path Optimization
// Dijkstra, Bellman-Ford, Floyd-Warshall, Topological Sort
// Compile: javac FleetTrack_M4.java  |  Run: java FleetTrack_M4
package M4_ShortestPath;
import java.util.*;

public class FleetTrack_M4 {

    static final int INF = Integer.MAX_VALUE / 2;
    static String[] cities = {"Hyderabad","Mumbai","Delhi","Chennai","Bangalore","Pune"};
    static int V = cities.length;

    // ── Dijkstra — Shortest Delivery Route ───────────────────
    static void dijkstra(List<int[]>[] adj, int src) {
        int[] dist = new int[V];
        Arrays.fill(dist, INF); dist[src] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.add(new int[]{src, 0});

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int u = cur[0], d = cur[1];
            if (d > dist[u]) continue;
            for (int[] nb : adj[u]) {
                if (dist[u] + nb[1] < dist[nb[0]]) {
                    dist[nb[0]] = dist[u] + nb[1];
                    pq.add(new int[]{nb[0], dist[nb[0]]});
                }
            }
        }

        System.out.println("  Dijkstra shortest distances from " + cities[src] + ":");
        for (int i = 0; i < V; i++)
            System.out.printf("    -> %-12s %d km%n", cities[i], dist[i]);
    }

    // ── Bellman-Ford — Variable Fuel Cost Network ─────────────
    static void bellmanFord(int[][] edges, int edgeCount, int src) {
        int[] dist = new int[V];
        Arrays.fill(dist, INF); dist[src] = 0;

        for (int i = 1; i < V; i++)
            for (int j = 0; j < edgeCount; j++) {
                int u = edges[j][0], v = edges[j][1], w = edges[j][2];
                if (dist[u] != INF && dist[u] + w < dist[v]) dist[v] = dist[u] + w;
            }

        // Check for negative cycle
        boolean negCycle = false;
        for (int j = 0; j < edgeCount; j++) {
            int u = edges[j][0], v = edges[j][1], w = edges[j][2];
            if (dist[u] != INF && dist[u] + w < dist[v]) { negCycle = true; break; }
        }

        System.out.println("  Bellman-Ford from " + cities[src] + " (handles variable costs):");
        for (int i = 0; i < V; i++)
            System.out.printf("    -> %-12s %d%n", cities[i], dist[i]);
        System.out.println("  Negative cycle: " + negCycle);
    }

    // ── Floyd-Warshall — All-City Distance Matrix ─────────────
    static void floydWarshall(int[][] graph) {
        int[][] dist = new int[V][V];
        for (int[] row : dist) Arrays.fill(row, INF);
        for (int i = 0; i < V; i++) dist[i][i] = 0;
        for (int i = 0; i < V; i++)
            for (int j = 0; j < V; j++)
                if (graph[i][j] != 0) dist[i][j] = graph[i][j];

        for (int k = 0; k < V; k++)
            for (int i = 0; i < V; i++)
                for (int j = 0; j < V; j++)
                    if (dist[i][k] != INF && dist[k][j] != INF)
                        dist[i][j] = Math.min(dist[i][j], dist[i][k] + dist[k][j]);

        System.out.println("  Floyd-Warshall all-pairs distance matrix:");
        System.out.printf("  %-12s", "");
        for (String c : cities) System.out.printf("%-10s", c.substring(0,3));
        System.out.println();
        for (int i = 0; i < V; i++) {
            System.out.printf("  %-12s", cities[i].substring(0,3));
            for (int j = 0; j < V; j++)
                System.out.printf("%-10s", dist[i][j] == INF ? "INF" : dist[i][j]);
            System.out.println();
        }
    }

    // ── Topological Sort — Dispatch Scheduling ────────────────
    static void topoSort(List<Integer>[] dag, int v) {
        boolean[] visited = new boolean[v];
        Stack<Integer> stack = new Stack<>();
        String[] tasks = {"Load Cargo","Vehicle Check","Fuel Up",
                          "Route Plan","Driver Brief","Dispatch","Delivery"};
        for (int i = 0; i < v; i++)
            if (!visited[i]) topoDFS(dag, visited, stack, i);

        System.out.print("  Dispatch order: ");
        while (!stack.isEmpty()) System.out.print(tasks[stack.pop()] + " -> ");
        System.out.println("END");
    }

    static void topoDFS(List<Integer>[] dag, boolean[] visited,
                        Stack<Integer> stack, int u) {
        visited[u] = true;
        for (int v : dag[u]) if (!visited[v]) topoDFS(dag, visited, stack, v);
        stack.push(u);
    }

    // ── Main ──────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    public static void main(String[] args) {

        System.out.println("=== FleetTrack M4: Shortest Path Optimization ===\n");

        // Adjacency list
        List<int[]>[] adj = new List[V];
        for (int i = 0; i < V; i++) adj[i] = new ArrayList<>();
        int[][] roads = {
            {0,1,711},{0,3,626},{0,4,568},{1,2,1415},
            {1,5,148},{2,3,2180},{3,4,347},{4,5,840}
        };
        for (int[] r : roads) {
            adj[r[0]].add(new int[]{r[1], r[2]});
            adj[r[1]].add(new int[]{r[0], r[2]});
        }

        // 1. Dijkstra
        System.out.println("[1] Dijkstra — Shortest Delivery Routes");
        dijkstra(adj, 0);

        // 2. Bellman-Ford (directed edges with variable costs)
        System.out.println("\n[2] Bellman-Ford — Variable Fuel Cost Routes");
        int[][] edges = {
            {0,1,711},{0,3,626},{0,4,568},{1,2,1415},
            {1,5,148},{3,4,347},{4,5,840},{5,2,1300}
        };
        bellmanFord(edges, edges.length, 0);

        // 3. Floyd-Warshall
        System.out.println("\n[3] Floyd-Warshall — All-City Distance Matrix");
        int[][] matrix = new int[V][V];
        for (int[] r : roads) { matrix[r[0]][r[1]] = r[2]; matrix[r[1]][r[0]] = r[2]; }
        floydWarshall(matrix);

        // 4. Topological Sort (dispatch DAG: 7 tasks)
        System.out.println("\n[4] Topological Sort — Vehicle Dispatch Schedule");
        List<Integer>[] dag = new List[7];
        for (int i = 0; i < 7; i++) dag[i] = new ArrayList<>();
        dag[0].add(1); dag[0].add(2); dag[1].add(3);
        dag[2].add(3); dag[3].add(4); dag[4].add(5); dag[5].add(6);
        topoSort(dag, 7);

        System.out.println("\n--- Complexity Summary ---");
        System.out.printf("%-20s %-15s%n", "Algorithm",          "Complexity");
        System.out.printf("%-20s %-15s%n", "Dijkstra",           "O((V+E) log V)");
        System.out.printf("%-20s %-15s%n", "Bellman-Ford",       "O(VE)");
        System.out.printf("%-20s %-15s%n", "Floyd-Warshall",     "O(V^3)");
        System.out.printf("%-20s %-15s%n", "Topological Sort",   "O(V+E)");
    }
}
