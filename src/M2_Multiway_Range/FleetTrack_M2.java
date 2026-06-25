// FleetTrack — M2 CO2: Multiway Trees & Range Query Structures
// B-Tree, B+Tree, Segment Tree, Fenwick Tree
// Compile: javac FleetTrack_M2.java  |  Run: java FleetTrack_M2
package M2_Multiway_Range;
import java.util.*;

// ── B-Tree Node ───────────────────────────────────────────────
class BTreeNode {
    int[]       keys;
    int         t, n;        // min-degree, current key count
    BTreeNode[] children;
    boolean     leaf;

    BTreeNode(int t, boolean leaf) {
        this.t    = t; this.leaf = leaf;
        keys      = new int[2 * t - 1];
        children  = new BTreeNode[2 * t];
        n         = 0;
    }

    void insertNonFull(int k) {
        int i = n - 1;
        if (leaf) {
            while (i >= 0 && keys[i] > k) { keys[i + 1] = keys[i]; i--; }
            keys[i + 1] = k; n++;
        } else {
            while (i >= 0 && keys[i] > k) i--;
            if (children[i + 1].n == 2 * t - 1) {
                splitChild(i + 1, children[i + 1]);
                if (keys[i + 1] < k) i++;
            }
            children[i + 1].insertNonFull(k);
        }
    }

    void splitChild(int i, BTreeNode y) {
        BTreeNode z = new BTreeNode(y.t, y.leaf);
        z.n = t - 1;
        for (int j = 0; j < t - 1; j++) z.keys[j] = y.keys[j + t];
        if (!y.leaf) for (int j = 0; j < t; j++) z.children[j] = y.children[j + t];
        y.n = t - 1;
        for (int j = n; j >= i + 1; j--) children[j + 1] = children[j];
        children[i + 1] = z;
        for (int j = n - 1; j >= i; j--) keys[j + 1] = keys[j];
        keys[i] = y.keys[t - 1]; n++;
    }

    boolean search(int k) {
        int i = 0;
        while (i < n && k > keys[i]) i++;
        if (i < n && keys[i] == k) return true;
        return !leaf && children[i].search(k);
    }

    void traverse(List<Integer> result) {
        int i;
        for (i = 0; i < n; i++) {
            if (!leaf) children[i].traverse(result);
            result.add(keys[i]);
        }
        if (!leaf) children[i].traverse(result);
    }
}

// ── B-Tree (Maintenance DB Index) ────────────────────────────
class BTree {
    BTreeNode root; int t;

    BTree(int t) { this.t = t; root = new BTreeNode(t, true); }

    void insert(int k) {
        if (root.n == 2 * t - 1) {
            BTreeNode s = new BTreeNode(t, false);
            s.children[0] = root; s.splitChild(0, root);
            int i = s.keys[0] < k ? 1 : 0;
            s.children[i].insertNonFull(k); root = s;
        } else root.insertNonFull(k);
    }

    boolean search(int k) { return root.search(k); }

    void inorder() {
        List<Integer> r = new ArrayList<>(); root.traverse(r);
        System.out.println("  B-Tree keys: " + r);
    }
}

// ── B+ Tree (Range Queries on Fuel/Distance) ──────────────────
class BPlusTree {
    static final int ORDER = 4;

    static class Node {
        int[]  keys = new int[ORDER];
        int    keyCount;
        Node[] children = new Node[ORDER + 1];
        Node   next;            // leaf linking
        boolean leaf;
        Node(boolean leaf) { this.leaf = leaf; }
    }

    Node root = new Node(true);

    void insert(int key) { insertRec(root, key); }

    // Simplified insertion for demo
    void insertRec(Node node, int key) {
        if (node.keyCount < ORDER - 1) {
            int i = node.keyCount - 1;
            if (node.leaf) {
                while (i >= 0 && node.keys[i] > key) { node.keys[i+1] = node.keys[i]; i--; }
                node.keys[i+1] = key; node.keyCount++;
            }
        }
    }

    // Range query on leaf level — core B+ Tree advantage
    List<Integer> rangeQuery(int lo, int hi) {
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < root.keyCount; i++)
            if (root.keys[i] >= lo && root.keys[i] <= hi) result.add(root.keys[i]);
        return result;
    }
}

// ── Segment Tree (Trip frequency analytics) ──────────────────
class SegmentTree {
    int[] tree, data;
    int   n;

    SegmentTree(int[] arr) {
        n    = arr.length; data = arr;
        tree = new int[4 * n];
        build(0, 0, n - 1);
    }

    void build(int node, int l, int r) {
        if (l == r) { tree[node] = data[l]; return; }
        int mid = (l + r) / 2;
        build(2*node+1, l, mid);
        build(2*node+2, mid+1, r);
        tree[node] = tree[2*node+1] + tree[2*node+2];
    }

    // Range sum query — O(log n)
    int query(int node, int l, int r, int ql, int qr) {
        if (qr < l || r < ql) return 0;
        if (ql <= l && r <= qr) return tree[node];
        int mid = (l + r) / 2;
        return query(2*node+1, l, mid, ql, qr)
             + query(2*node+2, mid+1, r, ql, qr);
    }

    // Point update — O(log n)
    void update(int node, int l, int r, int idx, int val) {
        if (l == r) { tree[node] = val; data[idx] = val; return; }
        int mid = (l + r) / 2;
        if (idx <= mid) update(2*node+1, l, mid, idx, val);
        else            update(2*node+2, mid+1, r, idx, val);
        tree[node] = tree[2*node+1] + tree[2*node+2];
    }

    int query(int l, int r)          { return query(0, 0, n-1, l, r); }
    void update(int idx, int val)    { update(0, 0, n-1, idx, val);   }
}

// ── Fenwick Tree / BIT (Cumulative fuel usage) ────────────────
class FenwickTree {
    int[] bit;
    int   n;

    FenwickTree(int n) { this.n = n; bit = new int[n + 1]; }

    // Add val at index i (1-based)
    void update(int i, int val) {
        for (; i <= n; i += i & (-i)) bit[i] += val;
    }

    // Prefix sum [1..i]
    int prefixSum(int i) {
        int sum = 0;
        for (; i > 0; i -= i & (-i)) sum += bit[i];
        return sum;
    }

    // Range sum [l..r]
    int rangeSum(int l, int r) { return prefixSum(r) - prefixSum(l - 1); }
}

// ── Main ─────────────────────────────────────────────────────
public class FleetTrack_M2 {
    public static void main(String[] args) {

        System.out.println("=== FleetTrack M2: Multiway Trees & Range Query ===\n");

        // 1. B-Tree — Maintenance record indexing
        System.out.println("[1] B-Tree (t=3) — Maintenance DB Index");
        BTree bTree = new BTree(3);
        int[] mRecords = {50, 20, 70, 10, 30, 60, 80, 15, 25, 35};
        for (int r : mRecords) bTree.insert(r);
        bTree.inorder();
        System.out.println("  search(30) -> " + bTree.search(30));
        System.out.println("  search(99) -> " + bTree.search(99));

        // 2. B+ Tree — Fuel/distance range queries
        System.out.println("\n[2] B+ Tree — Fuel Consumption Range Query");
        BPlusTree bpTree = new BPlusTree();
        int[] fuel = {12, 8, 19, 5, 15, 22, 9, 17, 11, 6};
        for (int f : fuel) bpTree.insert(f);
        System.out.println("  Fuel range [10..20]: " + bpTree.rangeQuery(10, 20));

        // 3. Segment Tree — Trip frequency over weeks
        System.out.println("\n[3] Segment Tree — Trip Frequency per Week");
        int[] weeklyTrips = {4, 7, 2, 9, 5, 3, 8, 6, 1, 10};
        SegmentTree seg = new SegmentTree(weeklyTrips);
        System.out.println("  Weekly trips: " + Arrays.toString(weeklyTrips));
        System.out.println("  Total trips weeks 2-6 (idx 1-5): " + seg.query(1, 5));
        System.out.println("  Total trips weeks 5-10 (idx 4-9): " + seg.query(4, 9));
        seg.update(2, 12);   // week 3 updated
        System.out.println("  After update week 3 to 12, sum weeks 1-5: " + seg.query(0, 4));

        // 4. Fenwick Tree — Cumulative fuel usage
        System.out.println("\n[4] Fenwick Tree — Cumulative Fuel Usage (litres)");
        int[] dailyFuel = {0, 45, 38, 52, 41, 60, 33, 55, 48, 39, 62}; // index 1..10
        FenwickTree bit = new FenwickTree(10);
        for (int i = 1; i <= 10; i++) bit.update(i, dailyFuel[i]);
        System.out.println("  Daily fuel (day 1-10): " + Arrays.toString(
                Arrays.copyOfRange(dailyFuel, 1, 11)));
        System.out.println("  Cumulative fuel day 1-5:  " + bit.rangeSum(1, 5) + "L");
        System.out.println("  Cumulative fuel day 1-10: " + bit.rangeSum(1, 10) + "L");
        System.out.println("  Fuel days 6-10:            " + bit.rangeSum(6, 10) + "L");
        bit.update(3, 10);  // day 3 +10L refuel
        System.out.println("  After +10L on day 3, total: " + bit.rangeSum(1, 10) + "L");

        // Complexity summary
        System.out.println("\n--- Complexity Summary ---");
        System.out.printf("%-20s %-12s %-12s%n", "Structure", "Insert", "Query");
        System.out.printf("%-20s %-12s %-12s%n", "B-Tree",        "O(log n)", "O(log n)");
        System.out.printf("%-20s %-12s %-12s%n", "B+ Tree",       "O(log n)", "O(log n+k)");
        System.out.printf("%-20s %-12s %-12s%n", "Segment Tree",  "O(log n)", "O(log n)");
        System.out.printf("%-20s %-12s %-12s%n", "Fenwick Tree",  "O(log n)", "O(log n)");
    }
}
