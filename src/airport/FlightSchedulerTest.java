package airport;


import java.util.List;
import java.util.Random;

public class FlightSchedulerTest {
    public static void main(String[] args) {
        runUnitTests();
        runPerformanceComparison();
    }

    private static void runUnitTests() {
        System.out.println("=== Functional & Edge-Case Tests ===");
        FlightScheduler s = new FlightScheduler();

        // Test 1: Add & Search flight
        Flight f1 = new Flight("TK101", "SKP", "IST", 600, 690, 0, "On Time");
        boolean added = s.addFlight(f1);
        check("Test 1 - Add and search existing flight",
                added && s.findByFlightNumber("TK101") != null);

        // Test 2: Duplicate flight number (edge case)
        boolean dup = s.addFlight(new Flight("TK101", "SKP", "FRA", 700, 820, 0, "On Time"));
        check("Test 2 - Reject duplicate flight number", !dup);

        // Test 3: Search non-existent flight (edge case)
        check("Test 3 - Search unknown flight returns null",
                s.findByFlightNumber("XX999") == null);

        // Test 4: Delay updates BST and departure order
        s.addFlight(new Flight("W6102", "SKP", "FRA", 630, 750, 0, "On Time"));
        s.delayFlight("TK101", 60); // TK101 moves from 600 to 660
        List<Flight> next = s.getNextKDeparturesPQ(2);
        check("Test 4 - Delay updates departure order (W6102 before TK101)",
                next.size() == 2 && next.get(0).getFlightNumber().equals("W6102"));

        // Test 5: Range query in BST
        List<Flight> range = s.getDeparturesInRange(620, 650);
        check("Test 5 - BST range query finds W6102 only",
                range.size() == 1 && range.get(0).getFlightNumber().equals("W6102"));

        // Test 6: Remove flight
        boolean removed = s.removeFlight("W6102");
        check("Test 6 - Remove flight updates count", removed && s.getFlightCount() == 1);
    }

    private static void runPerformanceComparison() {
        System.out.println("\n=== Performance Comparison: CustomMergeSort vs. MinPQ ===");
        System.out.printf("%-10s | %-6s | %-18s | %-18s%n", "N Flights", "k", "MergeSort (ms)", "MinPQ (ms)");
        int[] sizes = {200, 1000, 5000, 10000};
        int[] ks = {10, 50};

        for (int n : sizes) {
            FlightScheduler s = buildRandomScheduler(n);
            for (int k : ks) {
                long t1 = System.nanoTime();
                s.getNextKDeparturesSort(k);
                long sortTime = System.nanoTime() - t1;

                long t2 = System.nanoTime();
                s.getNextKDeparturesPQ(k);
                long pqTime = System.nanoTime() - t2;

                System.out.printf("%-10d | %-6d | %-18.3f | %-18.3f%n",
                        n, k, sortTime / 1_000_000.0, pqTime / 1_000_000.0);
            }
        }
    }

    private static FlightScheduler buildRandomScheduler(int n) {
        FlightScheduler s = new FlightScheduler();
        Random rand = new Random(123);
        for (int i = 1; i <= n; i++) {
            int dep = rand.nextInt(1440);
            Flight f = new Flight("FL" + i, "SKP", "IST", dep, dep + 90, rand.nextInt(60), "On Time");
            s.addFlight(f);
        }
        return s;
    }

    private static void check(String name, boolean passed) {
        System.out.println((passed ? "[PASS] " : "[FAIL] ") + name);
    }
}
