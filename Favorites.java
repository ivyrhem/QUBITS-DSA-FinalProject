package planner;

import java.util.ArrayList;

public class Favorites {

    private final String FILE = "favorites.csv";

    public void addFavorite(Route route) {
        FileManager.saveUnique(FILE, route.toCSV());
    }

    public void removeFavorite(int index) {
        ArrayList<String> list = getFavorites();
        if (index >= 0 && index < list.size()) {
            list.remove(index);
            FileManager.overwrite(FILE, list);
        }
    }

    public ArrayList<String> getFavorites() {
        return FileManager.load(FILE);
    }

    public ArrayList<Route> getFavoriteRoutes() {
        ArrayList<Route> routes = new ArrayList<>();
        for (String line : getFavorites()) {
            Route r = Route.fromCSV(line);
            if (r != null) {
                routes.add(r);
            }
        }
        return routes;
    }

    public void clearFavorites() {
        FileManager.clear(FILE);
    }
}
