package airport;


import edu.princeton.cs.algs4.BST;
import edu.princeton.cs.algs4.LinearProbingHashST;
import edu.princeton.cs.algs4.MaxPQ;
import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Queue;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FlightScheduler {
    private final LinearProbingHashST<String, Flight> flightByNumber = new LinearProbingHashST<>();
    private final LinearProbingHashST<String, List<Flight>> flightsByDestination = new LinearProbingHashST<>();
    private final BST<Integer, List<Flight>> flightsByDeparture = new BST<>();
    private final Queue<String> operationLog = new Queue<>();

    public void loadFromCsv(String filePath) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 7) continue;
                String number = parts[0].trim();
                String origin = parts[1].trim();
                String dest = parts[2].trim();
                int dep = Integer.parseInt(parts[3].trim());
                int arr = Integer.parseInt(parts[4].trim());
                int delay = Integer.parseInt(parts[5].trim());
                String status = parts[6].trim();
                addFlight(new Flight(number, origin, dest, dep, arr, delay, status));
            }
        }
        operationLog.enqueue("Loaded flights from " + filePath);
    }

    public boolean addFlight(Flight flight) {
        if (flight == null || flight.getFlightNumber() == null || flight.getFlightNumber().isEmpty()) {
            return false;
        }
        String key = flight.getFlightNumber().toUpperCase();
        if (flightByNumber.contains(key)) {
            return false;
        }
        flightByNumber.put(key, flight);
        addToDestinationIndex(flight);
        addToDepartureBst(flight);
        operationLog.enqueue("Added flight " + key);
        return true;
    }

    public boolean removeFlight(String flightNumber) {
        if (flightNumber == null) return false;
        String key = flightNumber.toUpperCase();
        if (!flightByNumber.contains(key)) return false;

        Flight removed = flightByNumber.get(key);
        flightByNumber.delete(key);
        removeFromDestinationIndex(removed);
        removeFromDepartureBst(removed, removed.getEffectiveDeparture());
        operationLog.enqueue("Removed flight " + key);
        return true;
    }

    public boolean delayFlight(String flightNumber, int extraMinutes) {
        if (flightNumber == null || extraMinutes <= 0) return false;
        Flight f = findByFlightNumber(flightNumber);
        if (f == null) return false;

        int oldTime = f.getEffectiveDeparture();
        removeFromDepartureBst(f, oldTime);
        f.addDelay(extraMinutes);
        addToDepartureBst(f);
        operationLog.enqueue("Delayed " + f.getFlightNumber() + " by " + extraMinutes + " min");
        return true;
    }

    public Flight findByFlightNumber(String flightNumber) {
        if (flightNumber == null) return null;
        return flightByNumber.get(flightNumber.toUpperCase());
    }

    public List<Flight> findByDestination(String destination) {
        if (destination == null) return new ArrayList<>();
        List<Flight> list = flightsByDestination.get(destination.toUpperCase());
        return list == null ? new ArrayList<>() : new ArrayList<>(list);
    }

    public List<Flight> getDeparturesInRange(int startMinutes, int endMinutes) {
        List<Flight> result = new ArrayList<>();
        if (flightsByDeparture.isEmpty() || startMinutes > endMinutes) return result;
        for (Integer time : flightsByDeparture.keys(startMinutes, endMinutes)) {
            result.addAll(flightsByDeparture.get(time));
        }
        return result;
    }

    public List<Flight> getAllFlights() {
        List<Flight> list = new ArrayList<>();
        for (String key : flightByNumber.keys()) {
            list.add(flightByNumber.get(key));
        }
        return list;
    }

    public Flight[] getDepartureBoard() {
        List<Flight> list = getAllFlights();
        Flight[] arr = list.toArray(new Flight[0]);
        CustomMergeSort.sort(arr, Flight::compareTo);
        return arr;
    }

    public Flight[] getArrivalBoard() {
        List<Flight> list = getAllFlights();
        Flight[] arr = list.toArray(new Flight[0]);
        CustomMergeSort.sort(arr, Flight.byArrivalAscending());
        return arr;
    }

    public List<Flight> getNextKDeparturesPQ(int k) {
        List<Flight> result = new ArrayList<>();
        if (k <= 0) return result;
        MinPQ<Flight> pq = new MinPQ<>(flightByNumber.size());
        for (String key : flightByNumber.keys()) {
            pq.insert(flightByNumber.get(key));
        }
        while (!pq.isEmpty() && result.size() < k) {
            result.add(pq.delMin());
        }
        return result;
    }

    public List<Flight> getNextKDeparturesSort(int k) {
        List<Flight> result = new ArrayList<>();
        if (k <= 0) return result;
        Flight[] arr = getDepartureBoard();
        for (int i = 0; i < Math.min(k, arr.length); i++) {
            result.add(arr[i]);
        }
        return result;
    }

    public List<Flight> getMostDelayedFlights(int k) {
        List<Flight> result = new ArrayList<>();
        if (k <= 0) return result;
        MaxPQ<Flight> maxPQ = new MaxPQ<>(Flight.byDelayDescending());
        for (String key : flightByNumber.keys()) {
            Flight f = flightByNumber.get(key);
            if (f.getDelayMinutes() > 0) {
                maxPQ.insert(f);
            }
        }
        while (!maxPQ.isEmpty() && result.size() < k) {
            result.add(maxPQ.delMax());
        }
        return result;
    }

    public double getAverageDelay() {
        if (flightByNumber.isEmpty()) return 0.0;
        int totalDelay = 0;
        for (String key : flightByNumber.keys()) {
            totalDelay += flightByNumber.get(key).getDelayMinutes();
        }
        return (double) totalDelay / flightByNumber.size();
    }

    public int getFlightCount() {
        return flightByNumber.size();
    }

    public Iterable<String> getOperationLog() {
        return operationLog;
    }

    private void addToDestinationIndex(Flight f) {
        String dest = f.getDestination().toUpperCase();
        List<Flight> list = flightsByDestination.get(dest);
        if (list == null) {
            list = new ArrayList<>();
            flightsByDestination.put(dest, list);
        }
        list.add(f);
    }

    private void removeFromDestinationIndex(Flight f) {
        String dest = f.getDestination().toUpperCase();
        List<Flight> list = flightsByDestination.get(dest);
        if (list != null) {
            list.removeIf(item -> item.getFlightNumber().equalsIgnoreCase(f.getFlightNumber()));
            if (list.isEmpty()) {
                flightsByDestination.delete(dest);
            }
        }
    }

    private void addToDepartureBst(Flight f) {
        int time = f.getEffectiveDeparture();
        List<Flight> list = flightsByDeparture.get(time);
        if (list == null) {
            list = new ArrayList<>();
            flightsByDeparture.put(time, list);
        }
        list.add(f);
    }

    private void removeFromDepartureBst(Flight f, int timeKey) {
        List<Flight> list = flightsByDeparture.get(timeKey);
        if (list != null) {
            list.removeIf(item -> item.getFlightNumber().equalsIgnoreCase(f.getFlightNumber()));
            if (list.isEmpty()) {
                flightsByDeparture.delete(timeKey);
            }
        }
    }
}
