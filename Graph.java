package planner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class Graph {

    private HashMap<String, Vertex> vertices;

    public Graph() {
        vertices = new HashMap<>();
    }

    public void addLocation(String name) {
        vertices.putIfAbsent(name, new Vertex(name));
    }

    public void addRoad(String from, String to, String roadName,
                        double distance, double time, double fare) {
        addConnection(from, to, roadName, distance, time, fare, false);
    }

    public void addBoatRoute(String from, String to, String routeName,
                             double distance, double time, double fare) {
        addConnection(from, to, routeName, distance, time, fare, true);
    }

    private void addConnection(String from, String to, String roadName,
                               double distance, double time, double fare, boolean isBoatRoute) {
        Vertex source = vertices.get(from);
        Vertex destination = vertices.get(to);

        if (source != null && destination != null) {
            source.addEdge(destination, roadName, distance, time, fare, isBoatRoute);
            destination.addEdge(source, roadName, distance, time, fare, isBoatRoute);
        }
    }

    public Vertex getVertex(String name) {
        return vertices.get(name);
    }

    public ArrayList<String> getLocationNames() {
        ArrayList<String> names = new ArrayList<>(vertices.keySet());
        Collections.sort(names);
        return names;
    }
}

