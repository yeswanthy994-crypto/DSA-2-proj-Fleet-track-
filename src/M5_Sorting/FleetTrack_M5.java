// FleetTrack — M5 CO5: Advanced Sorting & Data Ranking
// Merge Sort, Quick Sort, Heap Sort, Radix/Counting Sort
// Compile: javac FleetTrack_M5.java  |  Run: java FleetTrack_M5
package M5_Sorting;
import java.util.*;

public class FleetTrack_M5 {

    // ── Trip Log for sorting ──────────────────────────────────
    static class TripLog {
        int id, distance, duration;
        String driver;
        TripLog(int id, String driver, int distance, int duration) {
            this.id = id; this.driver = driver;
            this.distance = distance; this.duration = duration;
        }
        public String toString() {
            return String.format("T#%-3d %-12s %4dkm %4dmin", id, driver, distance, duration);
        }
    }

    // ── Driver Performance for ranking ────────────────────────
    static class Driver {
        String name; int trips, score;
        Driver(String name, int trips, int score) {
            this.name = name; this.trips = trips; this.score = score;
        }
        public String toString() {
            return String.format("%-12s trips=%-4d score=%d", name, trips, score);
        }
    }

    // ──────────────────────────────────────────────────────────
    // 1. MERGE SORT — Sort trip logs by distance
    // ──────────────────────────────────────────────────────────
    static void mergeSort(TripLog[] arr, int l, int r) {
        if (l >= r) return;
        int mid = (l + r) / 2;
        mergeSort(arr, l, mid);
        mergeSort(arr, mid + 1, r);
        merge(arr, l, mid, r);
    }

    static void merge(TripLog[] arr, int l, int mid, int r) {
        TripLog[] left  = Arrays.copyOfRange(arr, l, mid + 1);
        TripLog[] right = Arrays.copyOfRange(arr, mid + 1, r + 1);
        int i = 0, j = 0, k = l;
        while (i < left.length && j < right.length)
            arr[k++] = left[i].distance <= right[j].distance ? left[i++] : right[j++];
        while (i < left.length)  arr[k++] = left[i++];
        while (j < right.length) arr[k++] = right[j++];
    }

    // ──────────────────────────────────────────────────────────
    // 2. QUICK SORT — Rank drivers by performance score
    // ──────────────────────────────────────────────────────────
    static void quickSort(Driver[] arr, int l, int r) {
        if (l >= r) return;
        int p = partition(arr, l, r);
        quickSort(arr, l, p - 1);
        quickSort(arr, p + 1, r);
    }

    static int partition(Driver[] arr, int l, int r) {
        int pivot = arr[r].score;
        int i = l - 1;
        for (int j = l; j < r; j++) {
            if (arr[j].score >= pivot) {       // descending (highest first)
                Driver tmp = arr[++i]; arr[i] = arr[j]; arr[j] = tmp;
            }
        }
        Driver tmp = arr[++i]; arr[i] = arr[r]; arr[r] = tmp;
        return i;
    }

    // ──────────────────────────────────────────────────────────
    // 3. HEAP SORT — Identify most active vehicles by trip count
    // ──────────────────────────────────────────────────────────
    static void heapSort(int[] arr) {
        int n = arr.length;
        for (int i = n / 2 - 1; i >= 0; i--) heapify(arr, n, i);
        for (int i = n - 1; i > 0; i--) {
            int tmp = arr[0]; arr[0] = arr[i]; arr[i] = tmp;
            heapify(arr, i, 0);
        }
    }

    static void heapify(int[] arr, int n, int i) {
        int largest = i, l = 2*i+1, r = 2*i+2;
        if (l < n && arr[l] > arr[largest]) largest = l;
        if (r < n && arr[r] > arr[largest]) largest = r;
        if (largest != i) {
            int tmp = arr[i]; arr[i] = arr[largest]; arr[largest] = tmp;
            heapify(arr, n, largest);
        }
    }

    // ──────────────────────────────────────────────────────────
    // 4. RADIX SORT — Sort vehicle registration numbers
    // ──────────────────────────────────────────────────────────
    static void radixSort(int[] arr) {
        int max = Arrays.stream(arr).max().getAsInt();
        for (int exp = 1; max / exp > 0; exp *= 10)
            countingSort(arr, exp);
    }

    static void countingSort(int[] arr, int exp) {
        int n = arr.length;
        int[] output = new int[n], count = new int[10];
        for (int x : arr) count[(x / exp) % 10]++;
        for (int i = 1; i < 10; i++) count[i] += count[i-1];
        for (int i = n-1; i >= 0; i--) {
            int idx = (arr[i] / exp) % 10;
            output[--count[idx]] = arr[i];
        }
        System.arraycopy(output, 0, arr, 0, n);
    }

    // ── Main ──────────────────────────────────────────────────
    public static void main(String[] args) {

        System.out.println("=== FleetTrack M5: Advanced Sorting & Data Ranking ===\n");

        // 1. Merge Sort — Trip logs by distance
        System.out.println("[1] Merge Sort — Trip Logs by Distance (ascending)");
        TripLog[] trips = {
            new TripLog(1, "A.Sharma",  320, 210),
            new TripLog(2, "B.Reddy",   150,  95),
            new TripLog(3, "C.Patel",   480, 310),
            new TripLog(4, "D.Kumar",    90,  60),
            new TripLog(5, "E.Singh",   260, 170),
            new TripLog(6, "F.Ali",     410, 270),
            new TripLog(7, "G.Nair",    180, 115),
        };
        System.out.println("  Before: "); for (TripLog t : trips) System.out.println("    " + t);
        mergeSort(trips, 0, trips.length - 1);
        System.out.println("  After (sorted by distance):");
        for (TripLog t : trips) System.out.println("    " + t);

        // 2. Quick Sort — Drivers by performance score
        System.out.println("\n[2] Quick Sort — Drivers by Performance Score (descending)");
        Driver[] drivers = {
            new Driver("A.Sharma",  34, 87),
            new Driver("B.Reddy",   58, 92),
            new Driver("C.Patel",   12, 74),
            new Driver("D.Kumar",   89, 95),
            new Driver("E.Singh",   23, 81),
            new Driver("F.Ali",     67, 88),
        };
        System.out.println("  Before: "); for (Driver d : drivers) System.out.println("    " + d);
        quickSort(drivers, 0, drivers.length - 1);
        System.out.println("  After (ranked by score):");
        for (int i = 0; i < drivers.length; i++)
            System.out.println("    Rank " + (i+1) + ": " + drivers[i]);

        // 3. Heap Sort — Vehicles by trip count
        System.out.println("\n[3] Heap Sort — Vehicles by Trip Count");
        int[]    vehicleIds  = {101, 202, 303, 404, 505, 606, 707};
        int[]    tripCounts  = { 45,  78,  23,  91,  56,  34,  67};
        System.out.println("  Before: " + Arrays.toString(tripCounts));
        heapSort(tripCounts);
        System.out.println("  After (sorted ascending): " + Arrays.toString(tripCounts));
        System.out.print("  Most active vehicle indices: top 3 = [");
        for (int i = tripCounts.length-1; i >= tripCounts.length-3; i--)
            System.out.print(tripCounts[i] + (i > tripCounts.length-3 ? ", " : ""));
        System.out.println("]");

        // 4. Radix Sort — Registration numbers
        System.out.println("\n[4] Radix Sort — Vehicle Registration Numbers");
        int[] regs = {4521, 1234, 9087, 3456, 7891, 2345, 6780, 5123};
        System.out.println("  Before: " + Arrays.toString(regs));
        radixSort(regs);
        System.out.println("  After:  " + Arrays.toString(regs));

        System.out.println("\n--- Complexity Summary ---");
        System.out.printf("%-15s %-15s %-15s %-10s%n","Algorithm","Best","Average","Worst");
        System.out.printf("%-15s %-15s %-15s %-10s%n","Merge Sort", "O(n log n)","O(n log n)","O(n log n)");
        System.out.printf("%-15s %-15s %-15s %-10s%n","Quick Sort", "O(n log n)","O(n log n)","O(n^2)");
        System.out.printf("%-15s %-15s %-15s %-10s%n","Heap Sort",  "O(n log n)","O(n log n)","O(n log n)");
        System.out.printf("%-15s %-15s %-15s %-10s%n","Radix Sort", "O(nk)",     "O(nk)",     "O(nk)");
    }
}
