# Airport Flight Scheduling System

Data Structures Term Project (2026/2027)
Student: Erol Serbaz Oran

This is a Java project made with the Princeton algs4 library. It manages flights, delays, searches, and delay reports. It also compares getting the next k departures using a custom MergeSort vs MinPQ.

What it does:
- Add and remove flights
- Search by flight number (LinearProbingHashST) or destination
- Show sorted departure and arrival boards (CustomMergeSort)
- Search flights in a time range (BST)
- Add delays and update the schedule
- Show next k departures (MinPQ)
- Delay report with average and most delayed flights (MaxPQ)
- Operation log (Queue)
- Tests and speed comparison (MergeSort vs MinPQ)

Requirements:
- Java 11 or higher
- algs4.jar inside the lib folder

How to run (Terminal):
Go to the project folder and run:

javac -cp lib/algs4.jar -d out src/airport/*.java
java -cp out:lib/algs4.jar airport.DataGenerator
java -cp out:lib/algs4.jar airport.Main
java -cp out:lib/algs4.jar airport.FlightSchedulerTest

On Windows, use ; instead of : in the classpath.

How to run (IntelliJ):
Open the AirportFlightScheduler folder, mark src as Sources Root, add lib/algs4.jar in Project Structure > Libraries, then run Main or FlightSchedulerTest.

GitHub: https://github.com/Juaoci/AirportFlightScheduler