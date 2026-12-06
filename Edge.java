package planner;

public class Edge {

    private Vertex destination;
    private String roadName;
    private double distance;
    private double time;
    private double fare;
    private boolean isBoatRoute;

    public Edge(Vertex destination, String roadName, double distance, double time, double fare, boolean isBoatRoute) {
        this.destination = destination;
        this.roadName = roadName;
        this.distance = distance;
        this.time = time;
        this.fare = fare;
        this.isBoatRoute = isBoatRoute;
    }

    public Edge(Vertex destination, String roadName, double distance, double time, double fare) {
        this(destination, roadName, distance, time, fare, false);
    }

    public Vertex getDestination() {
        return destination;
    }

    public String getRoadName() {
        return roadName;
    }

    public double getDistance() {
        return distance;
    }

    public double getTime() {
        return time;
    }

    public double getFare() {
        return fare;
    }

    public boolean isBoatRoute() {
        return isBoatRoute;
    }
}


