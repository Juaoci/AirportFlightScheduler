package airport;

import java.io.File;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String DEFAULT_DATA = "data/flights.csv";

    public static void main(String[] args) {
        airport.FlightScheduler scheduler = new airport.FlightScheduler();
        try {
            if (!new File(DEFAULT_DATA).exists()) {
                airport.DataGenerator.generate(DEFAULT_DATA, 250, 42L);
            }
            scheduler.loadFromCsv(DEFAULT_DATA);
            System.out.println("Loaded " + scheduler.getFlightCount() + " flights from " + DEFAULT_DATA);
        } catch (Exception e) {
            System.out.println("Error loading flights: " + e.getMessage());
        }

        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Select option: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    addFlightMenu(sc, scheduler);
                    break;
                case "2":
                    System.out.print("Enter flight number to remove: ");
                    String rem = sc.nextLine().trim();
                    System.out.println(scheduler.removeFlight(rem) ? "Flight removed." : "Flight not found.");
                    break;
                case "3":
                    System.out.print("Enter flight number: ");
                    airport.Flight found = scheduler.findByFlightNumber(sc.nextLine().trim());
                    System.out.println(found != null ? found : "Flight not found.");
                    break;
                case "4":
                    System.out.print("Enter destination code (e.g. IST, FRA): ");
                    List<airport.Flight> byDest = scheduler.findByDestination(sc.nextLine().trim());
                    if (byDest.isEmpty()) System.out.println("No flights found.");
                    else byDest.forEach(System.out::println);
                    break;
                case "5":
                    System.out.print("How many flights to show from departure board? ");
                    int limitDep = parsePositiveInt(sc.nextLine().trim(), 15);
                    airport.Flight[] depBoard = scheduler.getDepartureBoard();
                    for (int i = 0; i < Math.min(limitDep, depBoard.length); i++) {
                        System.out.println(depBoard[i]);
                    }
                    break;
                case "6":
                    System.out.print("How many flights to show from arrival board? ");
                    int limitArr = parsePositiveInt(sc.nextLine().trim(), 15);
                    airport.Flight[] arrBoard = scheduler.getArrivalBoard();
                    for (int i = 0; i < Math.min(limitArr, arrBoard.length); i++) {
                        System.out.println(arrBoard[i]);
                    }
                    break;
                case "7":
                    System.out.print("Enter start time (HH:MM): ");
                    int start = parseTimeToMinutes(sc.nextLine().trim());
                    System.out.print("Enter end time (HH:MM): ");
                    int end = parseTimeToMinutes(sc.nextLine().trim());
                    if (start < 0 || end < 0 || start > end) {
                        System.out.println("Invalid time range.");
                    } else {
                        List<airport.Flight> range = scheduler.getDeparturesInRange(start, end);
                        if (range.isEmpty()) System.out.println("No departures in that range.");
                        else range.forEach(System.out::println);
                    }
                    break;
                case "8":
                    System.out.print("Enter flight number to delay: ");
                    String delayNo = sc.nextLine().trim();
                    System.out.print("Enter delay minutes: ");
                    int mins = parsePositiveInt(sc.nextLine().trim(), -1);
                    if (mins <= 0) {
                        System.out.println("Invalid delay minutes.");
                    } else {
                        System.out.println(scheduler.delayFlight(delayNo, mins) ? "Flight delayed and rescheduled." : "Flight not found.");
                    }
                    break;
                case "9":
                    System.out.print("Enter k (number of next departures): ");
                    int kNext = parsePositiveInt(sc.nextLine().trim(), 10);
                    List<airport.Flight> next = scheduler.getNextKDeparturesPQ(kNext);
                    next.forEach(System.out::println);
                    break;
                case "10":
                    System.out.printf("Total flights: %d | Average delay: %.2f min%n",
                            scheduler.getFlightCount(), scheduler.getAverageDelay());
                    System.out.println("Top 5 most delayed flights:");
                    scheduler.getMostDelayedFlights(5).forEach(System.out::println);
                    break;
                case "0":
                    running = false;
                    System.out.println("Exiting...");
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n=== Airport Flight Scheduling System ===");
        System.out.println("1. Add flight");
        System.out.println("2. Remove flight");
        System.out.println("3. Search by flight number");
        System.out.println("4. Search by destination");
        System.out.println("5. Show departure board (sorted)");
        System.out.println("6. Show arrival board (sorted)");
        System.out.println("7. Show departures in time range (BST)");
        System.out.println("8. Add delay to a flight");
        System.out.println("9. Show next k departures (MinPQ)");
        System.out.println("10. Delay report (Average & Top 5 MaxPQ)");
        System.out.println("0. Exit");
    }

    private static void addFlightMenu(Scanner sc, airport.FlightScheduler scheduler) {
        System.out.print("Flight number: ");
        String no = sc.nextLine().trim();
        System.out.print("Origin (e.g. SKP): ");
        String origin = sc.nextLine().trim();
        System.out.print("Destination (e.g. IST): ");
        String dest = sc.nextLine().trim();
        System.out.print("Departure time (HH:MM): ");
        int dep = parseTimeToMinutes(sc.nextLine().trim());
        System.out.print("Arrival time (HH:MM): ");
        int arr = parseTimeToMinutes(sc.nextLine().trim());

        if (no.isEmpty() || origin.isEmpty() || dest.isEmpty() || dep < 0 || arr < 0) {
            System.out.println("Invalid input. Flight not added.");
            return;
        }
        airport.Flight f = new airport.Flight(no.toUpperCase(), origin.toUpperCase(), dest.toUpperCase(), dep, arr, 0, "On Time");
        System.out.println(scheduler.addFlight(f) ? "Flight added." : "Flight already exists.");
    }

    private static int parseTimeToMinutes(String hhmm) {
        String[] parts = hhmm.split(":");
        if (parts.length != 2) return -1;
        try {
            int h = Integer.parseInt(parts[0].trim());
            int m = Integer.parseInt(parts[1].trim());
            if (h < 0 || h > 23 || m < 0 || m > 59) return -1;
            return h * 60 + m;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static int parsePositiveInt(String s, int fallback) {
        try {
            int val = Integer.parseInt(s);
            return val > 0 ? val : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
