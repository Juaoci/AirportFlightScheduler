package airport;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class DataGenerator {
    private static final String[] AIRPORTS = {
            "SKP", "IST", "SAW", "FRA", "MUC", "VIE", "ZRH", "LHR", "CDG", "AMS", "FCO", "ATH"
    };
    private static final String[] AIRLINES = {"TK", "W6", "OS", "LH", "JU", "PC"};

    public static void generate(String filePath, int count, long seed) throws IOException {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        Random rand = new Random(seed);
        try (FileWriter fw = new FileWriter(file)) {
            fw.write("flightNumber,origin,destination,scheduledDeparture,scheduledArrival,delayMinutes,status\n");
            for (int i = 1; i <= count; i++) {
                String airline = AIRLINES[rand.nextInt(AIRLINES.length)];
                String flightNo = airline + (100 + i);
                String origin = "SKP";
                String dest = AIRPORTS[1 + rand.nextInt(AIRPORTS.length - 1)];
                int dep = rand.nextInt(1320); // 00:00 to 22:00
                int duration = 60 + rand.nextInt(180);
                int arr = dep + duration;
                int delay = rand.nextInt(100) < 30 ? (10 + rand.nextInt(170)) : 0;
                String status = delay > 0 ? "Delayed" : "On Time";
                fw.write(String.format("%s,%s,%s,%d,%d,%d,%s%n",
                        flightNo, origin, dest, dep, arr, delay, status));
            }
        }
    }

    public static void main(String[] args) throws IOException {
        generate("data/flights.csv", 250, 42L);
        System.out.println("Generated data/flights.csv with 250 flights.");
    }
}
