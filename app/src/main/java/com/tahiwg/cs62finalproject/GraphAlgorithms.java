package com.tahiwg.cs62finalproject;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Useful methods to parse and manipulate the station graph
 * Adapted from Assignment 10
 *
 * @author Tahi Wilton Geary
 * @version 1.2
 */
public class GraphAlgorithms {
    // Define static variables
    private static final int UNION_STATION_ID = 107;

	/**
	 * Reverses the edges of a graph
     * (adapted from Assignment 10)
	 * 
	 * @param g
	 *            directed edge graph
	 * @return graph like g except all edges are reversed
	 */
	public static HashMap<Integer, Station> graphEdgeReversal(HashMap<Integer, Station> g) {
        HashMap<Integer, Station> revAdjLists = new HashMap<Integer, Station>();

        for (HashMap.Entry<Integer, Station> v : g.entrySet()) {
            for (HashMap.Entry<Integer, Integer> neighbor : v.getValue().getAdjList().entrySet()) {
                if (revAdjLists.containsKey(neighbor.getKey())) {
                    revAdjLists.get(neighbor.getKey()).getAdjList().put(
                        v.getKey(),
                        neighbor.getValue()
                    );
                } else {
                    revAdjLists.put(neighbor.getKey(), new Station(v.getKey(), neighbor.getValue()));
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
	public static void breadthFirstSearch(HashMap<Integer, Station> g, int start) {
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
			for (int neighbor : g.get(v).getAdjList().keySet()) {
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
	public static boolean isStronglyConnected(HashMap<Integer, Station> g) {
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
		HashMap<Integer, Station> revG = graphEdgeReversal(g);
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

	/**
	 * Runs Dijkstra's algorithm on path to calculate the shortest path from
	 * a starting vertex to a terminal vertex.
	 * 
	 * @param g
	 *            directed edge weighted graph
	 * @param s
	 *            starting vertex
	 * @param e
	 *            terminal vertex (end)
	 * @return an arraylist that contains the vertices along the
	 *         shortest path from s to e.
	 */
	public static ArrayList<Integer> dijkstra(HashMap<Integer, Station> g, int s, int e) {
		// Reset graph state (visited vertices, distances, and shortest edges)
        for (Station station : g.values()) {
            station.setIsVisited(false);
            station.setDist(0.0);
            station.setEdgeTo(-1);
        }
		
		// Create priority queue for vertices and insert starting vertex
		IndexMinPQ<Double> queue = new IndexMinPQ<Double>(g.size() * 4);
		queue.insert(s, 0.0);

		while (!queue.isEmpty()) {
			// Get the vertex with the smallest distance in the queue
			int v = queue.delMin();

			// Iterate over the vertex's edges
			for (HashMap.Entry<Integer, Integer> edge : g.get(v).getAdjList().entrySet()) {
				/**
				 * Get an adjacent vertex and its distance
				 * (as measured through the current vertex)
				 */
				int adjV = edge.getKey();
				double adjDist = g.get(v).getDist() + edge.getValue();

				if (!g.get(adjV).getIsVisited() && (g.get(adjV).getDist() == 0.0 || g.get(adjV).getDist() > adjDist)) {
					/**
					 * If a shorter path to a vertex is found, update its distance
					 * and shortest incoming edge
					 */
					g.get(adjV).setDist(adjDist);
					g.get(adjV).setEdgeTo(v);

					// Add or update all unvisited, connecting vertices in the queue
					if (queue.contains(adjV)) {
						queue.decreaseKey(adjV, adjDist);
					} else {
						queue.insert(adjV, adjDist);
					}
				}
			}

            if (v == e) {
                /*
                 * Skip calculating _all_ the distances once the shortest path
                 * to the target vertex has been found
                 */
                break;
            }

			// Mark the current vertex as visited
			g.get(v).setIsVisited(true);
		}

        /*
         * Create ArrayList to store edges on shortest path
         * Start at `s` and go to `e`
         */
        ArrayList<Integer> shortestPath = new ArrayList<Integer>();
        int shortestVertex = e;
        shortestPath.add(shortestVertex);

        /*
         * Iterate backwards through shortest path
         * Start at `e` and go to `s`
         */
        while (shortestVertex != s) {
            /*
             * Advance to next edge (in reverse),
             * then insert at start of ArrayList
             */
            shortestVertex = g.get(shortestVertex).getEdgeTo();
            shortestPath.add(0, shortestVertex);
        }
		
		return shortestPath;
	}
}
