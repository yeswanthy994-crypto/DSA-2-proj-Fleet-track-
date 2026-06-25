// FleetTrack — M1 CO1: BST + AVL Trees
// Compile: javac FleetTrack.java  |  Run: java FleetTrack

// ── Data Models ──────────────────────────────────────────────
package M1_BST_AVL;
class Vehicle {
    int id, fuel, trips;
    String driver, status;
    Vehicle(int id, String driver, String status, int fuel, int trips) {
        this.id = id; this.driver = driver; this.status = status;
        this.fuel = fuel; this.trips = trips;
    }
    public String toString() {
        return String.format("V#%-4d %-12s %-12s %dL  trips=%d",
                id, driver, status, fuel, trips);
    }
}

class Trip {
    int id, vehicleId, km;
    Trip(int id, int vehicleId, int km) {
        this.id = id; this.vehicleId = vehicleId; this.km = km;
    }
    public String toString() {
        return String.format("T#%-3d vehicle=%-4d %dkm", id, vehicleId, km);
    }
}

// ── BST Node ─────────────────────────────────────────────────
class BSTNode {
    int key; Vehicle data; BSTNode left, right;
    BSTNode(Vehicle v) { key = v.id; data = v; }
}

// ── AVL Node ─────────────────────────────────────────────────
class AVLNode {
    int key, ht = 1; Trip data; AVLNode left, right;
    AVLNode(Trip t) { key = t.id; data = t; }
}

// ── Vehicle BST ──────────────────────────────────────────────
class VehicleBST {
    BSTNode root;

    BSTNode insert(BSTNode n, Vehicle v) {
        if (n == null) return new BSTNode(v);
        if (v.id < n.key) n.left  = insert(n.left,  v);
        else if (v.id > n.key) n.right = insert(n.right, v);
        return n;
    }

    Vehicle search(BSTNode n, int id) {
        if (n == null || n.key == id) return n == null ? null : n.data;
        return id < n.key ? search(n.left, id) : search(n.right, id);
    }

    BSTNode delete(BSTNode n, int id) {
        if (n == null) return null;
        if      (id < n.key) n.left  = delete(n.left,  id);
        else if (id > n.key) n.right = delete(n.right, id);
        else {
            if (n.left  == null) return n.right;
            if (n.right == null) return n.left;
            BSTNode s = n.right; while (s.left != null) s = s.left;
            n.key = s.key; n.data = s.data; n.right = delete(n.right, s.key);
        }
        return n;
    }

    void inorder(BSTNode n) {
        if (n == null) return;
        inorder(n.left); System.out.println("  " + n.data); inorder(n.right);
    }

    void insert(Vehicle v) { root = insert(root, v); }
    Vehicle search(int id) { return search(root, id); }
    void delete(int id)    { root = delete(root, id); }
    void sortedReport()    { System.out.println("\n-- Sorted Vehicle Report (In-order) --"); inorder(root); }
}

// ── Trip Log AVL ─────────────────────────────────────────────
class TripLogAVL {
    AVLNode root;
    int rotations;

    int h(AVLNode n)    { return n == null ? 0 : n.ht; }
    int bf(AVLNode n)   { return h(n.left) - h(n.right); }
    void upd(AVLNode n) { n.ht = 1 + Math.max(h(n.left), h(n.right)); }

    AVLNode rr(AVLNode y) {
        AVLNode x = y.left; y.left = x.right; x.right = y;
        upd(y); upd(x); rotations++; return x;
    }
    AVLNode lr(AVLNode x) {
        AVLNode y = x.right; x.right = y.left; y.left = x;
        upd(x); upd(y); rotations++; return y;
    }

    AVLNode balance(AVLNode n) {
        upd(n);
        if (bf(n) >  1) { if (bf(n.left)  < 0) n.left  = lr(n.left);  return rr(n); }
        if (bf(n) < -1) { if (bf(n.right) > 0) n.right = rr(n.right); return lr(n); }
        return n;
    }

    AVLNode insert(AVLNode n, Trip t) {
        if (n == null) return new AVLNode(t);
        if      (t.id < n.key) n.left  = insert(n.left,  t);
        else if (t.id > n.key) n.right = insert(n.right, t);
        return balance(n);
    }

    AVLNode delete(AVLNode n, int id) {
        if (n == null) return null;
        if      (id < n.key) n.left  = delete(n.left,  id);
        else if (id > n.key) n.right = delete(n.right, id);
        else {
            if (n.left  == null) return n.right;
            if (n.right == null) return n.left;
            AVLNode s = n.right; while (s.left != null) s = s.left;
            n.key = s.key; n.data = s.data; n.right = delete(n.right, s.key);
        }
        return balance(n);
    }

    Trip search(int id) {
        AVLNode n = root;
        while (n != null) {
            if (id == n.key) return n.data;
            n = id < n.key ? n.left : n.right;
        }
        return null;
    }

    void inorder(AVLNode n) {
        if (n == null) return;
        inorder(n.left); System.out.println("  " + n.data); inorder(n.right);
    }

    void insert(Trip t) { root = insert(root, t); }
    void delete(int id) { root = delete(root, id); }
    void sortedReport() { System.out.println("\n-- Sorted Trip Report (AVL In-order) --"); inorder(root); }
}

// ── Main ─────────────────────────────────────────────────────
public class FleetTrack_M1 {
    public static void main(String[] args) {

        // 1. Vehicle BST
        VehicleBST fleet = new VehicleBST();
        fleet.insert(new Vehicle(450, "A.Sharma",  "Active",      52, 34));
        fleet.insert(new Vehicle(250, "B.Reddy",   "On Route",    41, 58));
        fleet.insert(new Vehicle(600, "C.Patel",   "Available",   60, 12));
        fleet.insert(new Vehicle(150, "D.Kumar",   "Maintenance", 15, 89));
        fleet.insert(new Vehicle(350, "E.Singh",   "Active",      47, 23));
        fleet.insert(new Vehicle(700, "G.Nair",    "Available",   70,  5));

        System.out.println("Search V#350 -> " + fleet.search(350));
        System.out.println("Search V#999 -> " + fleet.search(999));
        fleet.delete(250);
        fleet.sortedReport();

        // 2. Trip Log AVL
        TripLogAVL trips = new TripLogAVL();
        int[][] td = {{50,450,120},{30,250,80},{70,600,200},
                      {20,150,45},{40,350,95},{60,520,160},{80,700,230}};
        for (int[] t : td) trips.insert(new Trip(t[0], t[1], t[2]));

        System.out.println("\nSearch T#40 -> " + trips.search(40));
        System.out.println("Rotations   -> " + trips.rotations);
        trips.delete(30);
        trips.sortedReport();
    }
}
