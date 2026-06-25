package App;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Properties;
import java.util.Scanner;

public class App {
    private static final Path PERSON_FILE = Paths.get("data", "person_details.csv");
    private static final Path DB_CONFIG_FILE = Paths.get("db.properties");
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final List<Person> people = new ArrayList<>();
    private static final VehicleBST vehicles = new VehicleBST();
    private static final List<TripLog> trips = new ArrayList<>();

    static class Person {
        int id;
        String name;
        String role;
        String phone;
        String assignedVehicle;
        int tripsCompleted;
        int performanceScore;

        Person(int id, String name, String role, String phone, String assignedVehicle,
               int tripsCompleted, int performanceScore) {
            this.id = id;
            this.name = name;
            this.role = role;
            this.phone = phone;
            this.assignedVehicle = assignedVehicle;
            this.tripsCompleted = tripsCompleted;
            this.performanceScore = performanceScore;
        }

        String toCsv() {
            return id + "," + clean(name) + "," + clean(role) + "," + clean(phone) + ","
                    + clean(assignedVehicle) + "," + tripsCompleted + "," + performanceScore;
        }

        static Person fromCsv(String line) {
            String[] parts = line.split(",", -1);
            if (parts.length != 7) return null;
            try {
                return new Person(
                        Integer.parseInt(parts[0]),
                        parts[1], parts[2], parts[3], parts[4],
                        Integer.parseInt(parts[5]),
                        Integer.parseInt(parts[6]));
            } catch (NumberFormatException ex) {
                return null;
            }
        }

        static String clean(String value) {
            return value == null ? "" : value.replace(",", " ").trim();
        }
    }

    static class Vehicle {
        int id;
        String driver;
        String status;
        int fuel;
        int trips;

        Vehicle(int id, String driver, String status, int fuel, int trips) {
            this.id = id;
            this.driver = driver;
            this.status = status;
            this.fuel = fuel;
            this.trips = trips;
        }
    }

    static class VehicleNode {
        Vehicle data;
        VehicleNode left;
        VehicleNode right;

        VehicleNode(Vehicle data) {
            this.data = data;
        }
    }

    static class VehicleBST {
        VehicleNode root;

        void insert(Vehicle vehicle) {
            root = insert(root, vehicle);
        }

        private VehicleNode insert(VehicleNode node, Vehicle vehicle) {
            if (node == null) return new VehicleNode(vehicle);
            if (vehicle.id < node.data.id) node.left = insert(node.left, vehicle);
            else if (vehicle.id > node.data.id) node.right = insert(node.right, vehicle);
            else node.data = vehicle;
            return node;
        }

        void printSorted() {
            if (root == null) {
                System.out.println("No vehicle records available.");
                return;
            }
            printSorted(root);
        }

        private void printSorted(VehicleNode node) {
            if (node == null) return;
            printSorted(node.left);
            Vehicle v = node.data;
            System.out.printf("V#%-5d Driver: %-16s Status: %-13s Fuel: %3dL Trips: %d%n",
                    v.id, v.driver, v.status, v.fuel, v.trips);
            printSorted(node.right);
        }
    }

    static class TripLog {
        int id;
        String driver;
        int distanceKm;
        int durationMinutes;

        TripLog(int id, String driver, int distanceKm, int durationMinutes) {
            this.id = id;
            this.driver = driver;
            this.distanceKm = distanceKm;
            this.durationMinutes = durationMinutes;
        }
    }

    public static void main(String[] args) {
        Database.init();
        loadPersonDetails();
        seedDemoData();

        while (true) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1:
                    addPersonDetails();
                    break;
                case 2:
                    showPersonDetails(people);
                    break;
                case 3:
                    searchPersonDetails();
                    break;
                case 4:
                    sortPersonDetails();
                    break;
                case 5:
                    addVehicle();
                    break;
                case 6:
                    System.out.println("\n--- Vehicles Sorted by ID using BST In-order Traversal ---");
                    vehicles.printSorted();
                    break;
                case 7:
                    addTripLog();
                    break;
                case 8:
                    showTripLogsSortedByDistance();
                    break;
                case 9:
                    routeOptimizationDemo();
                    break;
                case 10:
                    printComplexitySummary();
                    break;
                case 0:
                    if (savePersonDetails()) {
                        System.out.println("Person details saved. Thank you for using FleetTrack.");
                    } else {
                        System.out.println("Thank you for using FleetTrack.");
                    }
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=================================================");
        System.out.println("FleetTrack - Vehicle Fleet Monitoring System");
        System.out.println("=================================================");
        System.out.println("1. Add person/driver details");
        System.out.println("2. Show person details");
        System.out.println("3. Search person by ID");
        System.out.println("4. Sort person details");
        System.out.println("5. Add vehicle details");
        System.out.println("6. Show vehicles sorted by Vehicle ID (BST)");
        System.out.println("7. Add trip log");
        System.out.println("8. Show trip logs sorted by distance (Merge Sort)");
        System.out.println("9. Route optimization demo (Dijkstra)");
        System.out.println("10. Show DSA complexity summary");
        System.out.println("0. Save and exit");
    }

    private static void addPersonDetails() {
        System.out.println("\n--- Add Person Details ---");
        int id = readUniquePersonId();
        String name = readText("Name: ");
        String role = readText("Role (Driver/Manager/Mechanic): ");
        String phone = readText("Phone: ");
        String assignedVehicle = readText("Assigned vehicle number: ");
        int tripsCompleted = readInt("Trips completed: ");
        int performanceScore = readInt("Performance score (0-100): ");

        people.add(new Person(id, name, role, phone, assignedVehicle, tripsCompleted, performanceScore));
        if (savePersonDetails()) {
            System.out.println("Person details stored successfully.");
        }
    }

    private static int readUniquePersonId() {
        while (true) {
            int id = readInt("Person ID: ");
            if (findPersonById(id) == null) return id;
            System.out.println("This ID already exists. Enter a different ID.");
        }
    }

    private static void showPersonDetails(List<Person> list) {
        System.out.println("\n--- Person Details ---");
        if (list.isEmpty()) {
            System.out.println("No person details stored yet.");
            return;
        }
        System.out.printf("%-6s %-18s %-12s %-14s %-14s %-8s %-6s%n",
                "ID", "Name", "Role", "Phone", "Vehicle", "Trips", "Score");
        System.out.println("----------------------------------------------------------------------------");
        for (Person p : list) {
            System.out.printf("%-6d %-18s %-12s %-14s %-14s %-8d %-6d%n",
                    p.id, p.name, p.role, p.phone, p.assignedVehicle,
                    p.tripsCompleted, p.performanceScore);
        }
    }

    private static void searchPersonDetails() {
        int id = readInt("\nEnter person ID to search: ");
        Person person = findPersonById(id);
        if (person == null) {
            System.out.println("No person found with ID " + id + ".");
            return;
        }
        showPersonDetails(Arrays.asList(person));
    }

    private static Person findPersonById(int id) {
        for (Person person : people) {
            if (person.id == id) return person;
        }
        return null;
    }

    private static void sortPersonDetails() {
        if (people.isEmpty()) {
            System.out.println("No person details to sort.");
            return;
        }

        System.out.println("\nSort person details by:");
        System.out.println("1. Person ID ascending");
        System.out.println("2. Name A-Z");
        System.out.println("3. Trips completed descending");
        System.out.println("4. Performance score descending");
        int choice = readInt("Enter sort choice: ");

        Person[] sorted = people.toArray(new Person[0]);
        Comparator<Person> comparator;
        String label;
        switch (choice) {
            case 1:
                comparator = Comparator.comparingInt(p -> p.id);
                label = "Person ID ascending";
                break;
            case 2:
                comparator = Comparator.comparing(p -> p.name.toLowerCase());
                label = "Name A-Z";
                break;
            case 3:
                comparator = (a, b) -> Integer.compare(b.tripsCompleted, a.tripsCompleted);
                label = "Trips completed descending";
                break;
            case 4:
                comparator = (a, b) -> Integer.compare(b.performanceScore, a.performanceScore);
                label = "Performance score descending";
                break;
            default:
                System.out.println("Invalid sort option.");
                return;
        }

        mergeSortPersons(sorted, 0, sorted.length - 1, comparator);
        System.out.println("\n--- Sorted Person Details: " + label + " ---");
        showPersonDetails(Arrays.asList(sorted));
    }

    private static void mergeSortPersons(Person[] arr, int left, int right, Comparator<Person> comparator) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSortPersons(arr, left, mid, comparator);
        mergeSortPersons(arr, mid + 1, right, comparator);
        mergePersons(arr, left, mid, right, comparator);
    }

    private static void mergePersons(Person[] arr, int left, int mid, int right,
                                     Comparator<Person> comparator) {
        Person[] first = Arrays.copyOfRange(arr, left, mid + 1);
        Person[] second = Arrays.copyOfRange(arr, mid + 1, right + 1);
        int i = 0, j = 0, k = left;

        while (i < first.length && j < second.length) {
            if (comparator.compare(first[i], second[j]) <= 0) arr[k++] = first[i++];
            else arr[k++] = second[j++];
        }
        while (i < first.length) arr[k++] = first[i++];
        while (j < second.length) arr[k++] = second[j++];
    }

    private static void addVehicle() {
        System.out.println("\n--- Add Vehicle Details ---");
        int id = readInt("Vehicle ID: ");
        String driver = readText("Driver name: ");
        String status = readText("Status: ");
        int fuel = readInt("Fuel in litres: ");
        int tripCount = readInt("Trip count: ");
        vehicles.insert(new Vehicle(id, driver, status, fuel, tripCount));
        System.out.println("Vehicle inserted into BST.");
    }

    private static void addTripLog() {
        System.out.println("\n--- Add Trip Log ---");
        int id = readInt("Trip ID: ");
        String driver = readText("Driver name: ");
        int distance = readInt("Distance in km: ");
        int duration = readInt("Duration in minutes: ");
        trips.add(new TripLog(id, driver, distance, duration));
        System.out.println("Trip log stored successfully.");
    }

    private static void showTripLogsSortedByDistance() {
        if (trips.isEmpty()) {
            System.out.println("No trip logs available.");
            return;
        }
        TripLog[] sorted = trips.toArray(new TripLog[0]);
        mergeSortTrips(sorted, 0, sorted.length - 1);
        System.out.println("\n--- Trip Logs Sorted by Distance using Merge Sort ---");
        for (TripLog trip : sorted) {
            System.out.printf("T#%-5d Driver: %-16s Distance: %4dkm Duration: %4dmin%n",
                    trip.id, trip.driver, trip.distanceKm, trip.durationMinutes);
        }
    }

    private static void mergeSortTrips(TripLog[] arr, int left, int right) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSortTrips(arr, left, mid);
        mergeSortTrips(arr, mid + 1, right);
        TripLog[] first = Arrays.copyOfRange(arr, left, mid + 1);
        TripLog[] second = Arrays.copyOfRange(arr, mid + 1, right + 1);
        int i = 0, j = 0, k = left;
        while (i < first.length && j < second.length) {
            arr[k++] = first[i].distanceKm <= second[j].distanceKm ? first[i++] : second[j++];
        }
        while (i < first.length) arr[k++] = first[i++];
        while (j < second.length) arr[k++] = second[j++];
    }

    private static void routeOptimizationDemo() {
        String[] cities = {"Hyderabad", "Pune", "Mumbai", "Bangalore", "Chennai"};
        int[][] graph = {
                {0, 560, 710, 570, 630},
                {560, 0, 150, 840, 910},
                {710, 150, 0, 980, 1030},
                {570, 840, 980, 0, 350},
                {630, 910, 1030, 350, 0}
        };

        System.out.println("\nCities:");
        for (int i = 0; i < cities.length; i++) {
            System.out.println((i + 1) + ". " + cities[i]);
        }
        int source = readInt("Source city number: ") - 1;
        if (source < 0 || source >= cities.length) {
            System.out.println("Invalid city number.");
            return;
        }

        int[] distance = dijkstra(graph, source);
        System.out.println("\n--- Shortest Delivery Routes from " + cities[source] + " ---");
        for (int i = 0; i < cities.length; i++) {
            System.out.printf("%-12s -> %-12s : %4d km%n", cities[source], cities[i], distance[i]);
        }
    }

    private static int[] dijkstra(int[][] graph, int source) {
        int n = graph.length;
        int[] distance = new int[n];
        boolean[] visited = new boolean[n];
        Arrays.fill(distance, Integer.MAX_VALUE);
        distance[source] = 0;

        PriorityQueue<int[]> queue = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        queue.add(new int[]{source, 0});

        while (!queue.isEmpty()) {
            int city = queue.poll()[0];
            if (visited[city]) continue;
            visited[city] = true;

            for (int next = 0; next < n; next++) {
                if (graph[city][next] > 0 && distance[city] + graph[city][next] < distance[next]) {
                    distance[next] = distance[city] + graph[city][next];
                    queue.add(new int[]{next, distance[next]});
                }
            }
        }
        return distance;
    }

    private static void printComplexitySummary() {
        System.out.println("\n--- FleetTrack DSA Complexity Summary ---");
        System.out.printf("%-22s %-36s %-15s%n", "DSA", "FleetTrack Use", "Time");
        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("%-22s %-36s %-15s%n", "BST", "Vehicle ID indexing", "O(log n) avg");
        System.out.printf("%-22s %-36s %-15s%n", "AVL Tree", "Balanced trip log storage", "O(log n)");
        System.out.printf("%-22s %-36s %-15s%n", "Merge Sort", "Person/trip sorting", "O(n log n)");
        System.out.printf("%-22s %-36s %-15s%n", "Dijkstra", "Shortest delivery route", "O((V+E)logV)");
        System.out.printf("%-22s %-36s %-15s%n", "Knapsack DP", "Cargo optimization", "O(nW)");
    }

    private static void seedDemoData() {
        if (people.isEmpty()) {
            people.add(new Person(101, "A.Sharma", "Driver", "9876543210", "TS09AB450", 34, 87));
            people.add(new Person(102, "B.Reddy", "Driver", "9876543211", "TS09AB250", 58, 92));
            people.add(new Person(103, "C.Patel", "Manager", "9876543212", "Control", 12, 74));
        }
        vehicles.insert(new Vehicle(450, "A.Sharma", "Active", 52, 34));
        vehicles.insert(new Vehicle(250, "B.Reddy", "On Route", 41, 58));
        vehicles.insert(new Vehicle(600, "C.Patel", "Available", 60, 12));
        trips.add(new TripLog(1, "A.Sharma", 320, 210));
        trips.add(new TripLog(2, "B.Reddy", 150, 95));
        trips.add(new TripLog(3, "C.Patel", 480, 310));
    }

    private static void loadPersonDetails() {
        if (Database.loadPeople(people)) {
            return;
        }
        if (!Files.exists(PERSON_FILE)) return;
        try (BufferedReader reader = Files.newBufferedReader(PERSON_FILE)) {
            String line;
            while ((line = reader.readLine()) != null) {
                Person person = Person.fromCsv(line);
                if (person != null) people.add(person);
            }
        } catch (IOException ex) {
            System.out.println("Could not load saved person details: " + ex.getMessage());
        }
    }

    private static boolean savePersonDetails() {
        boolean fileSaved = false;
        try {
            Files.createDirectories(PERSON_FILE.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(PERSON_FILE)) {
                for (Person person : people) {
                    writer.write(person.toCsv());
                    writer.newLine();
                }
            }
            fileSaved = true;
        } catch (IOException ex) {
            System.out.println("Could not save person details: " + ex.getMessage());
        }
        Database.savePeople(people);
        return fileSaved;
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("This field cannot be empty.");
        }
    }

    static class Database {
        private static boolean enabled;
        private static String url;
        private static String user;
        private static String password;

        static void init() {
            Properties props = new Properties();
            if (Files.exists(DB_CONFIG_FILE)) {
                try (InputStream input = Files.newInputStream(DB_CONFIG_FILE)) {
                    props.load(input);
                } catch (IOException ex) {
                    System.out.println("Could not read database settings: " + ex.getMessage());
                }
            }

            enabled = Boolean.parseBoolean(props.getProperty("db.enabled", "true"));
            url = setting("FLEETTRACK_DB_URL", props.getProperty("db.url", "jdbc:postgresql://localhost:5432/fleettrack"));
            user = setting("FLEETTRACK_DB_USER", props.getProperty("db.user", "postgres"));
            password = setting("FLEETTRACK_DB_PASSWORD", props.getProperty("db.password", ""));
        }

        private static String setting(String envName, String fallback) {
            String value = System.getenv(envName);
            return value == null || value.isBlank() ? fallback : value;
        }

        static boolean loadPeople(List<Person> target) {
            if (!enabled) return false;
            try (Connection connection = openConnection()) {
                createPersonTable(connection);
                try (Statement statement = connection.createStatement();
                     ResultSet rows = statement.executeQuery(
                             "SELECT id, name, role, phone, assigned_vehicle, trips_completed, performance_score " +
                                     "FROM person_details ORDER BY id")) {
                    while (rows.next()) {
                        target.add(new Person(
                                rows.getInt("id"),
                                rows.getString("name"),
                                rows.getString("role"),
                                rows.getString("phone"),
                                rows.getString("assigned_vehicle"),
                                rows.getInt("trips_completed"),
                                rows.getInt("performance_score")));
                    }
                }
                if (!target.isEmpty()) {
                    System.out.println("Loaded person details from PostgreSQL.");
                }
                return !target.isEmpty();
            } catch (SQLException ex) {
                System.out.println("PostgreSQL is not ready yet, using CSV file: " + ex.getMessage());
                return false;
            }
        }

        static boolean savePeople(List<Person> source) {
            if (!enabled) return false;
            try (Connection connection = openConnection()) {
                createPersonTable(connection);
                String sql = "INSERT INTO person_details " +
                        "(id, name, role, phone, assigned_vehicle, trips_completed, performance_score) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                        "ON CONFLICT (id) DO UPDATE SET " +
                        "name = EXCLUDED.name, role = EXCLUDED.role, phone = EXCLUDED.phone, " +
                        "assigned_vehicle = EXCLUDED.assigned_vehicle, " +
                        "trips_completed = EXCLUDED.trips_completed, " +
                        "performance_score = EXCLUDED.performance_score";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    for (Person person : source) {
                        statement.setInt(1, person.id);
                        statement.setString(2, person.name);
                        statement.setString(3, person.role);
                        statement.setString(4, person.phone);
                        statement.setString(5, person.assignedVehicle);
                        statement.setInt(6, person.tripsCompleted);
                        statement.setInt(7, person.performanceScore);
                        statement.addBatch();
                    }
                    statement.executeBatch();
                }
                System.out.println("PostgreSQL table updated: person_details");
                return true;
            } catch (SQLException ex) {
                System.out.println("Could not update PostgreSQL: " + ex.getMessage());
                return false;
            }
        }

        private static Connection openConnection() throws SQLException {
            return DriverManager.getConnection(url, user, password);
        }

        private static void createPersonTable(Connection connection) throws SQLException {
            String sql = "CREATE TABLE IF NOT EXISTS person_details (" +
                    "id INTEGER PRIMARY KEY, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "role VARCHAR(50) NOT NULL, " +
                    "phone VARCHAR(30) NOT NULL, " +
                    "assigned_vehicle VARCHAR(50) NOT NULL, " +
                    "trips_completed INTEGER NOT NULL, " +
                    "performance_score INTEGER NOT NULL" +
                    ")";
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(sql);
            }
        }
    }
}
