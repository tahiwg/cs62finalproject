package com.tahiwg.cs62finalproject;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Class to represent graph of all stations
 *
 * @author Tahi Wilton Geary
 * @version 1.0
 */
public class StationGraph {
    // Declare instance variables
    private ArrayList<float[]> stationCoords;
    private HashMap<Integer, Station> adjLists;

    /**
     * Read and parse station data from GTFS Static file
     */
    public StationGraph() {
        try {
            /**
             * Read station locations
             */
            BufferedReader in = new BufferedReader(new FileReader("/Users/tahi/Downloads/gtfs/stops.txt"));
            String line = in.readLine(); // Skip CSV header
            stationCoords = new ArrayList<float[]>();

            while ((line = in.readLine()) != null) {
                // Parse fields from CSV entry
                String[] fields = line.split(",");
                float latitude = Float.parseFloat(fields[2]);
                float longitude = Float.parseFloat(fields[3]);

                // Add coordinates to list
                float[] coords = { latitude, longitude };
                stationCoords.add(coords);
            }

            // Close station location file
            in.close();

            /**
             * Read travel times between stations
             */
            in = new BufferedReader(new FileReader("/Users/tahi/Downloads/gtfs/stop_times.txt"));
            line = in.readLine(); // Skip CSV header
            adjLists = new HashMap<Integer, Station>();
            String prevTripID = "";
            int prevStopID = -1;
            int prevTime = 0;

            while ((line = in.readLine()) != null) {
                // Parse fields from CSV entry
                String[] fields = line.split(",");
                String currTripID = fields[0].substring(1, fields[0].length() - 1);
                int currStopID = Integer.parseInt(fields[3].substring(1, fields[3].length() - 1));

                String currTimeString = fields[2].replace("\"24", "\"00").replace("\"25", "\"01")
                    .substring(1, fields[2].length() - 1);

                int currTime = LocalTime.parse(
                    currTimeString,
                    DateTimeFormatter.ofPattern("HH:mm:ss")
                ).toSecondOfDay();

                if (!currTripID.equals(prevTripID)) {
                    prevTripID = currTripID;
                    prevStopID = -1;
                }

                if (!adjLists.containsKey(currStopID)) {
                    adjLists.put(currStopID, new Station());
                }
                Station currStation = adjLists.get(currStopID);

                if (prevStopID != -1) {
                    int distance = currTime - prevTime;
                    currStation.getAdjList().put(prevStopID, distance);
                    adjLists.get(prevStopID).getAdjList().put(currStopID, distance);
                }
                prevStopID = currStopID;
                prevTime = currTime;
            }

            // Close travel time file
            in.close();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        System.out.println("Strongly connected: " + GraphAlgorithms.isStronglyConnected(adjLists));
        System.out.println("Shortest path: " + GraphAlgorithms.dijkstra(adjLists, 107, 127));
    }

    /**
     * Retrieve list of coordinates for all stations
     * Used for drawing stations on map
     *
     * @return List of coordinates for each station,
     *         where every element has the form `{ latitude, longitude }`
     */
    public ArrayList<float[]> getCoords() {
        return stationCoords;
    }
}
