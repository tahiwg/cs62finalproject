package com.tahiwg.cs62finalproject;

/**
 * Static class to calculate the (rough) distance between two points on Earth
 * using the haversine formula
 *
 * See https://en.wikipedia.org/wiki/Haversine_formula
 *
 * @author Tahi Wilton Geary
 * @version 1.0
 */
public class Haversine {
    private static final int EARTH_RADIUS_KILOMETERS = 6371;

    private static double haversine(double angle) {
        return Math.pow(Math.sin(angle / 2.0), 2);
    }

    private static double haversineOfCentralAngle(
        double start_lat, double start_long,
        double end_lat,   double end_long
    ) {
        return haversine(end_lat - start_lat) + Math.cos(start_lat) *
               Math.cos(end_lat) * haversine(end_long - start_long);
    }

    public static double sphericalDistance(
        double start_lat, double start_long,
        double end_lat,   double end_long
    ) {
        double centralAngle = 2.0 * Math.asin(
            Math.sqrt(
                haversineOfCentralAngle(
                    Math.toRadians(start_lat), Math.toRadians(start_long),
                    Math.toRadians(end_lat),   Math.toRadians(end_long)
                )
            )
        );

        return centralAngle * EARTH_RADIUS_KILOMETERS;
    }
}
