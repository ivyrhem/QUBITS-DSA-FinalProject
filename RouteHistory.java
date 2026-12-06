package planner;

import java.util.ArrayList;

public class RouteHistory {

    private final String FILE = "history.csv";

    public void saveHistory(Route route) {
        FileManager.save(FILE, route.toCSV());
    }

    public ArrayList<String> getHistory() {
        return FileManager.load(FILE);
    }

    public ArrayList<Route> getHistoryRoutes() {
        ArrayList<Route> routes = new ArrayList<>();
        for (String line : getHistory()) {
            Route r = Route.fromCSV(line);
            if (r != null) {
                routes.add(r);
            }
        }
        return routes;
    }

    public void clearHistory() {
        FileManager.clear(FILE);
    }
}


