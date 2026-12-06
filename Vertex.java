package planner;

import java.util.ArrayList;

public class Vertex {

    private String name;
    private ArrayList<Edge> edges;

    public Vertex(String name) {
        this.name = name;
        this.edges = new ArrayList<>();
    }

    public void addEdge(Vertex destination, String roadName, double distance, double time, double fare, boolean isBoatRoute) {
        edges.add(new Edge(destination, roadName, distance, time, fare, isBoatRoute));
    }

    public String getName() {
        return name;
    }

    public ArrayList<Edge> getEdges() {
        return edges;
    }

    @Override
    public String toString() {
        return name;
    }
}