package com.tahiwg.cs62finalproject;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

/**
 * Class to represent graph of all stations
 *
 * @author Tahi Wilton Geary
 * @version 1.0
 */
public class StationGraph {
    /**
     * Internal class to represent individual station data
     *
     * @author Tahi Wilton Geary
     * @version 1.0
     */
    private class Station {
        private boolean isVisited;
        private HashSet<Integer> adjList;

        public Station() {
            adjList = new HashSet<Integer>();
            isVisited = false;
        }

        public Station(int id) {
            this();
            adjList.add(id);
        }

        public HashSet<Integer> getAdjList() {
            return adjList;
        }

        public boolean getIsVisited() {
            return isVisited;
        }

        public void setIsVisited(boolean isVisited) {
            this.isVisited = isVisited;
        }
    }

    // Define static variables
    private static final int UNION_STATION_ID = 107;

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

            while ((line = in.readLine()) != null) {
                // Parse fields from CSV entry
                String[] fields = line.split(",");
                String currTripID = fields[0].substring(1, fields[0].length() - 1);
                int currStopID = Integer.parseInt(fields[3].substring(1, fields[3].length() - 1));

                if (!currTripID.equals(prevTripID)) {
                    prevTripID = currTripID;
                    prevStopID = -1;
                }

                if (!adjLists.containsKey(currStopID)) {
                    adjLists.put(currStopID, new Station());
                }
                Station currStation = adjLists.get(currStopID);

                if (prevStopID != -1) {
                    currStation.getAdjList().add(prevStopID);
                    adjLists.get(prevStopID).getAdjList().add(currStopID);
                }
                prevStopID = currStopID;
            }

            // Close travel time file
            in.close();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        System.out.println("Strongly connected: " + isStronglyConnected(adjLists));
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

	/**
	 * Reverses the edges of a graph
     * (adapted from Assignment 10)
	 * 
	 * @param g
	 *            directed edge graph
	 * @return graph like g except all edges are reversed
	 */
	public HashMap<Integer, Station> graphEdgeReversal() {
        HashMap<Integer, Station> revAdjLists = new HashMap<Integer, Station>();

        for (Map.Entry<Integer, Station> entry : adjLists.entrySet()) {
            for (int neighbor : entry.getValue().getAdjList()) {
                if (revAdjLists.containsKey(neighbor)) {
                    revAdjLists.get(neighbor).getAdjList().add(entry.getKey());
                } else {
                    revAdjLists.put(neighbor, new Station(entry.getKey()));
                }
            }
        }

		return revAdjLists;
	}

	/**
	 * Performs breadth-first search of g from vertex start.
     * (adapted from Assignment 10)
	 * 
	 * @param g
	 *            directed edge graph
	 * @param start
	 *            index of starting vertex for search
	 */
	public void breadthFirstSearch(HashMap<Integer, Station> g, int start) {
		// Reset visited state of all vertices, then visit starting vertex
        for (Station station : g.values()) {
            station.setIsVisited(false);
        }
        g.get(start).setIsVisited(true);

		// Create queue of vertices to search, then add starting vertex
		ArrayDeque<Integer> queue = new ArrayDeque<Integer>();
		queue.push(start);

		while (!queue.isEmpty()) {
			// Get the next vertex in the queue
			int v = queue.pop();

			// Iterate over the vertex's edges
			for (int neighbor : g.get(v).getAdjList()) {
				if (!g.get(neighbor).getIsVisited()) {
					// Add all unvisited, connecting vertices to the queue
					queue.push(neighbor);
				}
			}

			// Mark the current vertex as visited
            g.get(v).setIsVisited(true);
		}
	}

	/**
	 * Calculates whether the graph is strongly connected
     * (adapted from Assignment 10)
	 * 
	 * @param g
	 *            directed edge graph
	 * @return whether graph g is strongly connected.
	 */
	public boolean isStronglyConnected(HashMap<Integer, Station> g) {
		// Perform breadth-first search
		breadthFirstSearch(g, UNION_STATION_ID);

		// Iterate over all vertices
		for (int v : g.keySet()) {
            if (!g.get(v).getIsVisited()) {
				// If any vertex hasn't been visited, return false
				return false;
			}
		}
		
		// Reverse graph and perform breadth-first search
		HashMap<Integer, Station> revG = graphEdgeReversal();
		breadthFirstSearch(revG, UNION_STATION_ID);

		// Iterate over all vertices
		for (int v : revG.keySet()) {
			if (!revG.get(v).getIsVisited()) {
				// If any vertex hasn't been visited, return false
				return false;
			}
		}

		// If all vertices have been visited, graph is strongly connected
		return true;
	}
}
