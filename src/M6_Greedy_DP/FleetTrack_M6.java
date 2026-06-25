// FleetTrack — M6 CO6: Greedy Algorithms & Dynamic Programming
// Activity Selection, Fractional Knapsack, 0/1 Knapsack, LIS
// Compile: javac FleetTrack_M6.java  |  Run: java FleetTrack_M6
package M6_Greedy_DP;
import java.util.*;

public class FleetTrack_M6 {

    // ──────────────────────────────────────────────────────────
    // 1. ACTIVITY SELECTION (Greedy) — Dispatch Scheduling
    //    Select max non-overlapping dispatch jobs
    // ──────────────────────────────────────────────────────────
    static void activitySelection(int[] start, int[] end, String[] jobs) {
        int n = jobs.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, Comparator.comparingInt(i -> end[i]));   // sort by finish time

        System.out.println("  Selected dispatch jobs:");
        int lastEnd = -1, count = 0;
        for (int i : idx) {
            if (start[i] >= lastEnd) {
                System.out.printf("    %-20s [%2d:00 - %2d:00]%n",
                        jobs[i], start[i], end[i]);
                lastEnd = end[i]; count++;
            }
        }
        System.out.println("  Total jobs scheduled: " + count);
    }

    // ──────────────────────────────────────────────────────────
    // 2. FRACTIONAL KNAPSACK (Greedy) — Cargo Capacity
    //    Maximize cargo value within vehicle weight limit
    // ──────────────────────────────────────────────────────────
    static void fractionalKnapsack(int[] weight, int[] value, int capacity, String[] items) {
        int n = items.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) ->
                Double.compare((double)value[b]/weight[b], (double)value[a]/weight[a]));

        double totalValue = 0; int remaining = capacity;
        System.out.println("  Cargo loaded (capacity=" + capacity + "kg):");
        for (int i : idx) {
            if (remaining <= 0) break;
            int take = Math.min(remaining, weight[i]);
            double val = (double) take / weight[i] * value[i];
            System.out.printf("    %-18s %3dkg / %3dkg  value=%.0f%n",
                    items[i], take, weight[i], val);
            totalValue += val; remaining -= take;
        }
        System.out.printf("  Total cargo value: %.0f  remaining capacity: %dkg%n",
                totalValue, remaining);
    }

    // ──────────────────────────────────────────────────────────
    // 3. 0/1 KNAPSACK (DP) — Shipment Selection
    //    Select shipments within vehicle weight limit
    // ──────────────────────────────────────────────────────────
    static void knapsack01(int[] weight, int[] value, int capacity, String[] shipments) {
        int n = shipments.length;
        int[][] dp = new int[n + 1][capacity + 1];

        for (int i = 1; i <= n; i++)
            for (int w = 0; w <= capacity; w++) {
                dp[i][w] = dp[i-1][w];
                if (weight[i-1] <= w)
                    dp[i][w] = Math.max(dp[i][w], dp[i-1][w - weight[i-1]] + value[i-1]);
            }

        // Backtrack selected items
        System.out.printf("  Max shipment value: %d  (capacity=%dkg)%n",
                dp[n][capacity], capacity);
        System.out.println("  Selected shipments:");
        int w = capacity;
        for (int i = n; i > 0; i--)
            if (dp[i][w] != dp[i-1][w]) {
                System.out.printf("    %-18s weight=%dkg  value=%d%n",
                        shipments[i-1], weight[i-1], value[i-1]);
                w -= weight[i-1];
            }
    }

    // ──────────────────────────────────────────────────────────
    // 4. LONGEST INCREASING SUBSEQUENCE (DP) — Fleet Utilization
    //    Find longest increasing trend in monthly trip counts
    // ──────────────────────────────────────────────────────────
    static void lis(int[] trips) {
        int n = trips.length;
        int[] dp   = new int[n];
        int[] prev = new int[n];
        Arrays.fill(dp, 1); Arrays.fill(prev, -1);
        int maxLen = 1, maxIdx = 0;

        for (int i = 1; i < n; i++)
            for (int j = 0; j < i; j++)
                if (trips[j] < trips[i] && dp[j] + 1 > dp[i]) {
                    dp[i] = dp[j] + 1; prev[i] = j;
                    if (dp[i] > maxLen) { maxLen = dp[i]; maxIdx = i; }
                }

        // Reconstruct LIS
        List<Integer> seq = new ArrayList<>();
        for (int i = maxIdx; i >= 0; i = prev[i]) {
            seq.add(trips[i]); if (prev[i] == -1) break;
        }
        Collections.reverse(seq);
        System.out.println("  Monthly trips: " + Arrays.toString(trips));
        System.out.println("  LIS (growth trend): " + seq);
        System.out.println("  LIS length: " + maxLen);
    }

    // ── Main ──────────────────────────────────────────────────
    public static void main(String[] args) {

        System.out.println("=== FleetTrack M6: Greedy Algorithms & Dynamic Programming ===\n");

        // 1. Activity Selection
        System.out.println("[1] Activity Selection — Dispatch Job Scheduling");
        String[] jobs  = {"Chennai Run","Mumbai Express","Pune Delivery",
                          "Bangalore Cargo","Delhi Freight","Kolkata Load","Hyderabad Local"};
        int[] start    = { 6,  8, 10, 11, 14, 16, 18};
        int[] end      = { 9, 12, 12, 15, 17, 19, 20};
        activitySelection(start, end, jobs);

        // 2. Fractional Knapsack
        System.out.println("\n[2] Fractional Knapsack — Cargo Capacity Optimization");
        String[] cargo  = {"Electronics","Furniture","Medicines","Textiles","Auto Parts","Perishables"};
        int[] cWeight   = {  10,  40,  20,  30,  25,  15};
        int[] cValue    = { 600, 800, 500, 450, 700, 400};
        fractionalKnapsack(cWeight, cValue, 60, cargo);

        // 3. 0/1 Knapsack
        System.out.println("\n[3] 0/1 Knapsack — Shipment Selection within Limit");
        String[] shipments = {"Parcel-A","Parcel-B","Parcel-C","Parcel-D","Parcel-E","Parcel-F"};
        int[] sWeight  = {  2,  3,  4,  5,  6,  7};
        int[] sValue   = {  3,  4,  5,  8,  9, 10};
        knapsack01(sWeight, sValue, 10, shipments);

        // 4. LIS — Fleet Utilization Trend
        System.out.println("\n[4] LIS — Fleet Utilization Trend Analysis");
        int[] monthlyTrips = {23, 31, 18, 42, 36, 55, 48, 60, 57, 72, 68, 85};
        lis(monthlyTrips);

        System.out.println("\n--- Complexity Summary ---");
        System.out.printf("%-28s %-12s %-10s%n","Algorithm","Time","Space");
        System.out.printf("%-28s %-12s %-10s%n","Activity Selection", "O(n log n)","O(1)");
        System.out.printf("%-28s %-12s %-10s%n","Fractional Knapsack","O(n log n)","O(n)");
        System.out.printf("%-28s %-12s %-10s%n","0/1 Knapsack (DP)",  "O(nW)",    "O(nW)");
        System.out.printf("%-28s %-12s %-10s%n","LIS (DP)",           "O(n^2)",   "O(n)");
    }
}
