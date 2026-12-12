package com.tahiwg.cs62finalproject;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

/**
 * Class to represent graph of all stations
 *
 * @author Tahi Wilton Geary
 * @version 1.2
 */
public class StationGraph {
    // Declare instance variables
    private HashMap<Integer, Station> adjLists;
    private ArrayList<float[]> stationCoords;

    /**
     * Read and parse station data from GTFS Static file
     */
    public StationGraph(String[] args) {
        try {
            /**
             * Read station locations
             */
            URL stopsUrl = this.getClass().getClassLoader().getResource("gtfs/stops.txt");
            BufferedReader in = new BufferedReader(new FileReader(stopsUrl.getPath()));
            String line = in.readLine(); // Skip CSV header
            adjLists = new HashMap<Integer, Station>();
            stationCoords = new ArrayList<float[]>();

            while ((line = in.readLine()) != null) {
                // Parse fields from CSV entry
                String[] fields = line.split(",");
                int stopID = Integer.parseInt(fields[0]);
                String stopName = fields[1].substring(1, fields[1].length() - 1);
                double latitude = Double.parseDouble(fields[2]);
                double longitude = Double.parseDouble(fields[3]);

                // Add coordinates to list
                adjLists.put(stopID, new Station(stopName, latitude, longitude));
                float[] latLong = { (float) latitude, (float) longitude };
                stationCoords.add(latLong);
            }

            // Close station location file
            in.close();

            /**
             * Read travel times between stations
             */
            URL stopTimesUrl = this.getClass().getClassLoader().getResource("gtfs/stop_times.txt");
            in = new BufferedReader(new FileReader(stopTimesUrl.getPath()));
            line = in.readLine(); // Skip CSV header
            String prevTripID = "";
            int prevStopID = -1;
            int prevTime = 0;

            while ((line = in.readLine()) != null) {
                // Parse fields from CSV entry
                String[] fields = line.split(",");
                String currTripID = fields[0].substring(1, fields[0].length() - 1);
                int currStopID = Integer.parseInt(fields[3].substring(1, fields[3].length() - 1));

                /**
                 * Parse timestamps to number of seconds that have passed in the day
                 */

                int timeOffset = 0;
                if (fields[2].contains("\"24") || fields[2].contains("\"25")) {
                    timeOffset += 60 * 60 * 24;
                }
                String currTimeString = fields[2].replace("\"24", "\"00").replace("\"25", "\"01")
                    .substring(1, fields[2].length() - 1);

                int currTime = LocalTime.parse(
                    currTimeString,
                    DateTimeFormatter.ofPattern("HH:mm:ss")
                ).toSecondOfDay();
                currTime += timeOffset;

                /**
                 * Calculate travel time between stations and
                 * use that information to update adjacency lists
                 */

                if (!currTripID.equals(prevTripID)) {
                    prevTripID = currTripID;
                    prevStopID = -1;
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

        if (args.length >= 3 && args[0].equalsIgnoreCase("navigate")) {
            int fromID = -1;
            int toID = -1;

            // Find stop IDs corresponding to user-supplied station names
            for (HashMap.Entry<Integer, Station> entry : adjLists.entrySet()) {
                if (entry.getValue().getName().equalsIgnoreCase(args[1])) {
                    fromID = entry.getKey();
                } else if (entry.getValue().getName().equalsIgnoreCase(args[2])) {
                    toID = entry.getKey();
                }
            }

            if (fromID == -1 || toID == -1) {
                throw new RuntimeException("Invalid station names!");
            }

            // Find shortest path with Dijkstra's algorithm
            ArrayList<Integer> shortestPath = GraphAlgorithms.dijkstra(adjLists, fromID, toID);

            System.out.println("Shortest path:");

            for (Station station : adjLists.values()) {
                // Initially hide all stations
                station.setIsShown(false);
            }

            for (int stopID : shortestPath) {
                // Then selectively show and print the stations along the shortest path
                Station station = adjLists.get(stopID);
                station.setIsShown(true);
                System.out.println("-> " + station.getName());
            }
        } else if (args.length > 0 && args[0].equalsIgnoreCase("optimize")) {
            /**
             * Detect inefficient links
             */

            HashSet<Double> knownLinks = new HashSet<Double>();

            for (Station station : adjLists.values()) {
                for (HashMap.Entry<Integer, Integer> neighbor : station.getAdjList().entrySet()) {
                    // Use haversine formula to calculate distance between stations
                    double sphericalDistance = Haversine.sphericalDistance(
                        station.getLatitude(),
                        station.getLongitude(),
                        adjLists.get(neighbor.getKey()).getLatitude(),
                        adjLists.get(neighbor.getKey()).getLongitude()
                    );

                    /*
                     * Skip opposite direction for identical links
                     * (e.g., "Claremont -> Pomona - North" is the same as "Pomona - North -> Claremont")
                     */
                    if (knownLinks.contains(sphericalDistance)) {
                        continue;
                    }

                    // Initially hide all stations
                    station.setIsShown(false);

                    /*
                     * Inefficient links have travel times that are
                     * highly disproportionate to their distances
                     */
                    if (neighbor.getValue() / sphericalDistance > 150) {
                        /*
                         * Then selectively show and print the stations
                         * where links should be improved
                         */

                        System.out.println("INEFFICIENT LINK DETECTED");
                        System.out.println("Start:    " + station.getName());
                        System.out.println("End:      " + adjLists.get(neighbor.getKey()).getName());
                        System.out.print("Distance: ");
                        System.out.format("%.2f", sphericalDistance);
                        System.out.println(" km");
                        System.out.println("Time:     " + neighbor.getValue() / 60.0f + " minutes\n");

                        knownLinks.add(sphericalDistance);
                        station.setIsShown(true);
                    }
                }
            }
        } else {
            // Check if network is strongly connected
            System.out.println("Strongly connected: " + GraphAlgorithms.isStronglyConnected(adjLists));
        }
    }

    /**
     * Retrieve adjacency list
     *
     * @return Adjacency list for all stations
     */
    public HashMap<Integer, Station> getAdjLists() {
        return adjLists;
    }
}
