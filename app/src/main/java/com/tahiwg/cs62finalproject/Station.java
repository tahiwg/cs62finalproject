package com.tahiwg.cs62finalproject;

import java.util.HashMap;

/**
 * Class to represent individual station data
 *
 * @author Tahi Wilton Geary
 * @version 1.1
 */
public class Station {
    // Declare instance variables

    private HashMap<Integer, Integer> adjList;
    private double distance;
    private int edgeTo;

    private String name;
    private double latitude;
    private double longitude;

    private boolean isVisited;
    private boolean isShown;

    // Define constructors to initialize instance variables

    public Station() {
        adjList = new HashMap<Integer, Integer>();
        isVisited = false;
        isShown = true;
    }

    public Station(String name, double latitude, double longitude) {
        this();
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Station(int id, int distance) {
        this();
        adjList.put(id, distance);
    }

    // EVERYONE LOVES OBJECT-ORIENTED PROGRAMMING

    public HashMap<Integer, Integer> getAdjList() {
        return adjList;
    }

    public double getDist() {
        return distance;
    }

    public void setDist(double distance) {
        this.distance = distance;
    }

    public int getEdgeTo() {
        return edgeTo;
    }

    public void setEdgeTo(int edgeTo) {
        this.edgeTo = edgeTo;
    }

    public String getName() {
        return name;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public boolean getIsVisited() {
        return isVisited;
    }

    public void setIsVisited(boolean isVisited) {
        this.isVisited = isVisited;
    }

    public boolean getIsShown() {
        return isShown;
    }

    public void setIsShown(boolean isShown) {
        this.isShown = isShown;
    }
}
