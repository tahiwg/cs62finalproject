package com.tahiwg.cs62finalproject;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class Stops {
    public static ArrayList<float[]> getStops() {
        try {
            //BufferedReader in = new BufferedReader(new FileReader("/Users/tahi/Downloads/gtfs/stops.txt"));
            BufferedReader in = new BufferedReader(new FileReader("/Users/tahi/Downloads/gtfs/shapes.txt"));
            String line = in.readLine(); // Skip CSV header
            ArrayList<float[]> stops = new ArrayList<float[]>();

            while ((line = in.readLine()) != null) {
                //String[] stop = line.split(",");
                //float[] coords = { Float.parseFloat(stop[2]), Float.parseFloat(stop[3]) };
                String[] stop = line.split(",");
                String latitude = stop[1].substring(1, stop[1].length() - 1);
                String longitude = stop[2].substring(1, stop[2].length() - 1);
                float[] coords = { Float.parseFloat(latitude), Float.parseFloat(longitude) };
                stops.add(coords);
            }

            in.close();
            return stops;
        } catch (FileNotFoundException e) {
            throw new RuntimeException();
        } catch (IOException e) {
            throw new RuntimeException();
        }
    }
}
