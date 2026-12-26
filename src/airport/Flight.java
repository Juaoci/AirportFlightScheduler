package airport;

import java.util.Comparator;

public class Flight implements Comparable<Flight> {
    private final String flightNumber;
    private final String origin;
    private final String destination;
    private int scheduledDeparture; // minutes from midnight (0 - 1439)
    private int scheduledArrival;   // minutes from midnight (0 - 1439)
    private int delayMinutes;
    private String status;

    public Flight(String flightNumber, String origin, String destination,
                  int scheduledDeparture, int scheduledArrival, int delayMinutes, String status) {
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.scheduledDeparture = scheduledDeparture;
        this.scheduledArrival = scheduledArrival;
        this.delayMinutes = delayMinutes;
        this.status = status;
    }

    public String getFlightNumber() { return flightNumber; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public int getScheduledDeparture() { return scheduledDeparture; }
    public int getScheduledArrival() { return scheduledArrival; }
    public int getDelayMinutes() { return delayMinutes; }
    public String getStatus() { return status; }

    public int getEffectiveDeparture() {
        return scheduledDeparture + delayMinutes;
    }

    public void addDelay(int minutes) {
        if (minutes < 0) {
            throw new IllegalArgumentException("Delay cannot be negative.");
        }
        this.delayMinutes += minutes;
        this.scheduledArrival += minutes;
        this.status = "Delayed";
    }

    public static String formatTime(int totalMinutes) {
        int wrapped = ((totalMinutes % 1440) + 1440) % 1440;
        int h = wrapped / 60;
        int m = wrapped % 60;
        return String.format("%02d:%02d", h, m);
    }

    @Override
    public int compareTo(Flight other) {
        return Integer.compare(this.getEffectiveDeparture(), other.getEffectiveDeparture());
    }

    public static Comparator<Flight> byDelayDescending() {
        return (a, b) -> Integer.compare(b.getDelayMinutes(), a.getDelayMinutes());
    }

    public static Comparator<Flight> byArrivalAscending() {
        return Comparator.comparingInt(Flight::getScheduledArrival);
    }

    @Override
    public String toString() {
        return String.format("%-7s | %s -> %s | Dep: %s | Arr: %s | Delay: %3d min | %s",
                flightNumber, origin, destination,
                formatTime(getEffectiveDeparture()),
                formatTime(scheduledArrival),
                delayMinutes, status);
    }
}
