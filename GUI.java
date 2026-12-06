package planner;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class GUI extends JFrame {

    private final Graph graph;
    private final Dijkstra dijkstra;

    private final JComboBox<String> startBox;
    private final JComboBox<String> destinationBox;
    private final JComboBox<String> criteriaBox;

    private final JTextArea outputArea;

    private final JButton findButton;
    private final JButton swapButton;
    private final JButton saveFavoriteButton;
    private final JButton viewFavoritesButton;
    private final JButton loadFavoriteButton;
    private final JButton addBookmarkButton;
    private final JButton viewBookmarksButton;
    private final JButton viewHistoryButton;
    private final JButton clearDataButton;

    private Route currentRoute;
    private final MapCanvas mapCanvas;

    private final Favorites favoritesManager;
    private final Bookmark bookmarkManager;
    private final RouteHistory historyManager;

    private static final Set<String> MARSU_CAMPUSES = new HashSet<>(Arrays.asList(
            "MarSU Main (Boac)",
            "MarSU Gasan",
            "MarSU Torrijos",
            "MarSU Sta. Cruz"
    ));

    private static final Set<String> MUNICIPALITIES = new HashSet<>(Arrays.asList(
            "Mogpog Town",
            "Boac Town",
            "Gasan Town",
            "Buenavista Town",
            "Torrijos Town",
            "Santa Cruz Town"
    ));

    public GUI() {
        graph = new Graph();
        initializeGraph();

        dijkstra = new Dijkstra(graph);
        favoritesManager = new Favorites();
        bookmarkManager = new Bookmark();
        historyManager = new RouteHistory();

        setTitle("Marinduque Student Commute Planner (MarSU)");
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ---------- TOP PANEL ----------
        JPanel topContainer = new JPanel(new GridLayout(2, 1));

        JPanel routeBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        startBox = new JComboBox<>();
        destinationBox = new JComboBox<>();

        for (String location : graph.getLocationNames()) {
            startBox.addItem(location);
            destinationBox.addItem(location);
        }

        startBox.setSelectedItem("MarSU Main (Boac)");
        destinationBox.setSelectedItem("Torrijos Town");

        criteriaBox = new JComboBox<>(new String[]{
                "Shortest Distance (km)",
                "Fastest Time (mins)",
                "Cheapest Fare (₱)"
        });

        swapButton = new JButton("⇄ Swap");
        findButton = new JButton("Find Route");
        findButton.setBackground(new Color(25, 105, 175));
        findButton.setForeground(Color.WHITE);

        routeBar.add(new JLabel("From:"));
        routeBar.add(startBox);
        routeBar.add(swapButton);
        routeBar.add(new JLabel("To:"));
        routeBar.add(destinationBox);
        routeBar.add(new JLabel("Optimize:"));
        routeBar.add(criteriaBox);
        routeBar.add(findButton);

        JPanel savedBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        savedBar.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Color.LIGHT_GRAY));

        saveFavoriteButton = new JButton("★ Save Favorite");
        viewFavoritesButton = new JButton("View Favorites");
        loadFavoriteButton = new JButton("Load Favorite");
        addBookmarkButton = new JButton("🔖 Bookmark Spot");
        viewBookmarksButton = new JButton("View Bookmarks");
        viewHistoryButton = new JButton("History");
        clearDataButton = new JButton("Clear Records");

        savedBar.add(saveFavoriteButton);
        savedBar.add(viewFavoritesButton);
        savedBar.add(loadFavoriteButton);
        savedBar.add(new JSeparator(SwingConstants.VERTICAL));
        savedBar.add(addBookmarkButton);
        savedBar.add(viewBookmarksButton);
        savedBar.add(new JSeparator(SwingConstants.VERTICAL));
        savedBar.add(viewHistoryButton);
        savedBar.add(clearDataButton);

        topContainer.add(routeBar);
        topContainer.add(savedBar);
        add(topContainer, BorderLayout.NORTH);

        // ---------- MAP CANVAS PANEL ----------
        mapCanvas = new MapCanvas(graph, dijkstra, bookmarkManager, MARSU_CAMPUSES, MUNICIPALITIES);
        add(mapCanvas, BorderLayout.CENTER);

        // ---------- OUTPUT PANEL ----------
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        outputArea.setMargin(new Insets(10, 10, 10, 10));
        outputArea.setText(
                "MarSU Student Commute Planner Loaded!\n\n" +
                        "MarSU Boac ↔ Torrijos has two ways:\n" +
                        "• Upper Route (via Sta. Cruz): ~₱120\n" +
                        "  town-to-town + ₱20 campus hop\n" +
                        "• Lower Route (via Gasan & Buenavista):\n" +
                        "  longer & higher fare (~₱160 town-to-town)\n\n" +
                        "Select a starting point and destination,\n" +
                        "then click 'Find Route'."
        );

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setPreferredSize(new Dimension(370, 720));
        add(scrollPane, BorderLayout.EAST);

        addButtonActions();
    }

    private void initializeGraph() {
        String[] locations = {
                "MarSU Main (Boac)",
                "MarSU Gasan",
                "MarSU Torrijos",
                "MarSU Sta. Cruz",
                "Boac Town",
                "Isok / Mercado (Boac)",
                "Laylay Port",
                "Balaring / Bunganay",
                "Mogpog Town",
                "Balanacan Port",
                "Gasan Town",
                "Pinggan (Gasan)",
                "Buenavista Town",
                "Malbog Spring",
                "Mt. Malindig Area",
                "Poctoy (Torrijos)",
                "Torrijos Town",
                "Santa Cruz Town",
                "Buyabod Port",
                "Polo Island",
                "Maniwaya Island",
                "Mongpong Island"
        };

        for (String loc : locations) {
            graph.addLocation(loc);
        }

        // 1. MarSU Campus <-> Town / Nearby Stops
        graph.addRoad("Boac Town", "MarSU Main (Boac)",
                "Boac Town – MarSU Main Campus Rd", 3.0, 10, 20);
        graph.addRoad("Pinggan (Gasan)", "MarSU Gasan",
                "Pinggan – MarSU Gasan Rd (Est.)", 0.6, 2, 10);
        graph.addRoad("MarSU Gasan", "Buenavista Town",
                "MarSU Gasan – Buenavista Rd (Est.)", 6.9, 14, 20);
        graph.addRoad("Torrijos Town", "MarSU Torrijos",
                "Torrijos Town – MarSU Torrijos Rd (Est.)", 2.0, 8, 15);
        graph.addRoad("Santa Cruz Town", "MarSU Sta. Cruz",
                "Sta. Cruz Town – MarSU Sta. Cruz Rd (Est.)", 2.5, 10, 20);

        // 2. Main Inter-Town Routes
        // Upper Route (Boac <-> Sta. Cruz <-> Torrijos): 55 + 65 = ₱120 town-to-town (+ ₱20 from MarSU Boac = ₱140)
        graph.addRoad("Boac Town", "Santa Cruz Town",
                "Upper Route via Sta. Cruz (Boac–Sta. Cruz)", 26.0, 60, 55);
        graph.addRoad("Santa Cruz Town", "Torrijos Town",
                "Upper Route via Sta. Cruz (Sta. Cruz–Torrijos)", 22.0, 30, 65);
        graph.addRoad("Mogpog Town", "Santa Cruz Town",
                "Upper Route Connector (Mogpog–Sta. Cruz)", 25.0, 45, 50);
        graph.addRoad("Mogpog Town", "Boac Town",
                "Marinduque Circumferential Rd (Mogpog–Boac)", 8.0, 15, 20);

        // Lower Route (Boac <-> Gasan <-> Buenavista <-> Torrijos): 45 + 25 + 90 = ₱160 town-to-town
        graph.addRoad("Boac Town", "Gasan Town",
                "Lower Route via Gasan (Boac–Gasan)", 16.0, 30, 45);
        graph.addRoad("Gasan Town", "Buenavista Town",
                "Lower Route via Buenavista (Gasan–Buenavista)", 15.0, 30, 25);
        graph.addRoad("Buenavista Town", "Torrijos Town",
                "Lower Route via Buenavista (Buenavista–Torrijos)", 34.0, 90, 90);

        // 3. Port, Barangay & Local Connectors
        graph.addRoad("Boac Town", "Isok / Mercado (Boac)",
                "Boac Poblacion Rd", 1.5, 6, 15);
        graph.addRoad("Isok / Mercado (Boac)", "MarSU Main (Boac)",
                "Tanza / Panfilo Manguera Rd", 2.2, 6, 10);
        graph.addRoad("Boac Town", "Laylay Port",
                "Boac–Laylay Coastal Rd", 3.5, 10, 20);
        graph.addRoad("Laylay Port", "Balaring / Bunganay",
                "Circumferential Rd (Laylay–Balaring)", 4.5, 10, 15);
        graph.addRoad("Balaring / Bunganay", "Gasan Town",
                "Circumferential Rd (Balaring–Gasan)", 11.5, 22, 35);

        graph.addRoad("Mogpog Town", "Balanacan Port",
                "Balanacan Port Rd", 5.5, 15, 25);

        graph.addRoad("Gasan Town", "Pinggan (Gasan)",
                "Circumferential Rd (Gasan–Pinggan)", 7.5, 16, 15);
        graph.addRoad("Pinggan (Gasan)", "Buenavista Town",
                "Circumferential Rd (Pinggan–Buenavista)", 7.5, 16, 15);

        graph.addRoad("Buenavista Town", "Malbog Spring",
                "Buenavista–Malbog Rd", 5.0, 15, 20);
        graph.addRoad("Buenavista Town", "Mt. Malindig Area",
                "Circumferential Rd (Buenavista–Malindig)", 14.0, 30, 35);
        graph.addRoad("Mt. Malindig Area", "Poctoy (Torrijos)",
                "Circumferential Rd (Malindig–Poctoy)", 13.0, 30, 30);
        graph.addRoad("Poctoy (Torrijos)", "Torrijos Town",
                "Circumferential Rd (Poctoy–Torrijos)", 7.0, 30, 30);

        graph.addRoad("Santa Cruz Town", "Buyabod Port",
                "Sta. Cruz–Buyabod Port Rd", 6.0, 15, 25);

        // 4. Island Boat Routes (Buyabod Port -> Polo -> Maniwaya -> Mongpong)
        graph.addBoatRoute("Buyabod Port", "Polo Island",
                "Buyabod – Polo Outrigger Boat", 7.5, 35, 80);
        graph.addBoatRoute("Polo Island", "Maniwaya Island",
                "Polo – Maniwaya Boat Route", 5.5, 25, 80);
        graph.addBoatRoute("Maniwaya Island", "Mongpong Island",
                "Maniwaya – Mongpong Boat Route", 4.5, 25, 100);
    }

    private void addButtonActions() {
        swapButton.addActionListener(e -> {
            Object from = startBox.getSelectedItem();
            startBox.setSelectedItem(destinationBox.getSelectedItem());
            destinationBox.setSelectedItem(from);
        });

        findButton.addActionListener(e -> findRoute());
        saveFavoriteButton.addActionListener(e -> saveFavorite());
        viewFavoritesButton.addActionListener(e -> showFavorites());
        loadFavoriteButton.addActionListener(e -> loadFavoriteRoute());
        addBookmarkButton.addActionListener(e -> bookmarkLocation());
        viewBookmarksButton.addActionListener(e -> showBookmarks());
        viewHistoryButton.addActionListener(e -> showHistory());
        clearDataButton.addActionListener(e -> clearRecordsDialog());
    }

    private Dijkstra.Criteria getSelectedCriteria() {
        int index = criteriaBox.getSelectedIndex();
        if (index == 1) return Dijkstra.Criteria.TIME;
        if (index == 2) return Dijkstra.Criteria.FARE;
        return Dijkstra.Criteria.DISTANCE;
    }

    private void findRoute() {
        String start = (String) startBox.getSelectedItem();
        String end = (String) destinationBox.getSelectedItem();

        if (start == null || end == null || start.equals(end)) {
            JOptionPane.showMessageDialog(this, "Please select two different locations.");
            return;
        }

        Dijkstra.Criteria criteria = getSelectedCriteria();
        List<String> path = dijkstra.shortestPath(start, end, criteria);

        if (path.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No available route between these locations.");
            return;
        }

        double distance = dijkstra.getTotalDistance(path);
        double time = dijkstra.getTotalTime(path);
        double fare = dijkstra.getTotalFare(path);

        currentRoute = new Route(path, distance, time, fare);
        displayRouteDetails(currentRoute, "RECOMMENDED COMMUTE (" + criteria.name() + ")");

        historyManager.saveHistory(currentRoute);
        mapCanvas.setShortestPath(path);
    }

    private void displayRouteDetails(Route route, String header) {
        List<String> directions = dijkstra.getTurnByTurnDirections(route.getPath());
        double hours = route.getTime() / 60.0;

        StringBuilder sb = new StringBuilder();
        sb.append("===== ").append(header).append(" =====\n\n");
        sb.append("COMMUTE SUMMARY:\n");
        sb.append("• Distance : ").append(String.format("%.1f", route.getDistance())).append(" km\n");
        sb.append("• Time     : ").append(String.format("%.0f", route.getTime()))
                .append(" mins (").append(String.format("%.1f", hours)).append(" hrs)\n");
        sb.append("• Est. Fare: ₱").append(String.format("%.2f", route.getFare())).append("\n\n");

        boolean involvesBoacAndTorrijos =
                (route.getPath().contains("Boac Town") || route.getPath().contains("MarSU Main (Boac)")) &&
                        (route.getPath().contains("Torrijos Town") || route.getPath().contains("MarSU Torrijos"));

        if (involvesBoacAndTorrijos) {
            boolean usedUpperRoute = route.getPath().contains("Santa Cruz Town");
            sb.append("ROUTE OPTION NOTE:\n");
            sb.append(usedUpperRoute
                    ? "• Upper Route (via Sta. Cruz): ₱55 + ₱65 = ₱120\n  town-to-town (+ ₱20 MarSU Boac hop = ₱140).\n\n"
                    : "• Lower Route (via Gasan & Buenavista):\n  ₱45 + ₱25 + ₱90 = ₱160 town-to-town.\n\n");
        }

        sb.append("COMMUTE STEPS:\n");
        sb.append("---------------------------------------\n");

        for (String step : directions) {
            sb.append(step).append("\n\n");
        }

        outputArea.setText(sb.toString());
        outputArea.setCaretPosition(0);
    }

    private void saveFavorite() {
        if (currentRoute == null) {
            JOptionPane.showMessageDialog(this, "Find or load a route first before saving.");
            return;
        }
        favoritesManager.addFavorite(currentRoute);
        JOptionPane.showMessageDialog(this, "Route saved to Favorites!");
    }

    private void showFavorites() {
        ArrayList<Route> favorites = favoritesManager.getFavoriteRoutes();
        StringBuilder sb = new StringBuilder("===== SAVED FAVORITES =====\n\n");

        if (favorites.isEmpty()) {
            sb.append("No saved favorite routes yet.\nClick '★ Save Favorite' after finding a route.");
        } else {
            for (int i = 0; i < favorites.size(); i++) {
                Route r = favorites.get(i);
                sb.append("[").append(i + 1).append("] ")
                        .append(String.join(" -> ", r.getPath())).append("\n")
                        .append("    ").append(r.getDistance()).append(" km | ")
                        .append(String.format("%.0f", r.getTime())).append(" mins | ₱")
                        .append(r.getFare()).append("\n\n");
            }
        }
        outputArea.setText(sb.toString());
    }

    private void loadFavoriteRoute() {
        ArrayList<Route> favorites = favoritesManager.getFavoriteRoutes();
        if (favorites.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No saved favorites to load.");
            return;
        }

        String[] options = new String[favorites.size()];
        for (int i = 0; i < favorites.size(); i++) {
            Route r = favorites.get(i);
            options[i] = (i + 1) + ". " + r.getPath().get(0) + " → " +
                    r.getPath().get(r.getPath().size() - 1) +
                    " (" + r.getDistance() + " km, ₱" + r.getFare() + ")";
        }

        String chosen = (String) JOptionPane.showInputDialog(
                this,
                "Select a favorite route to display on the map:",
                "Load Favorite Route",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (chosen != null) {
            int idx = Integer.parseInt(chosen.split("\\.")[0]) - 1;
            currentRoute = favorites.get(idx);
            startBox.setSelectedItem(currentRoute.getPath().get(0));
            destinationBox.setSelectedItem(currentRoute.getPath().get(currentRoute.getPath().size() - 1));
            displayRouteDetails(currentRoute, "LOADED FAVORITE ROUTE");
            mapCanvas.setShortestPath(currentRoute.getPath());
        }
    }

    private void bookmarkLocation() {
        String[] choices = {
                "From: " + startBox.getSelectedItem(),
                "To: " + destinationBox.getSelectedItem()
        };

        int choice = JOptionPane.showOptionDialog(
                this,
                "Which spot would you like to bookmark?",
                "Bookmark Location",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                choices,
                choices[0]
        );

        if (choice == 0 || choice == 1) {
            String location = (String) (choice == 0 ? startBox.getSelectedItem() : destinationBox.getSelectedItem());
            bookmarkManager.addBookmark(location);
            mapCanvas.repaint();
            JOptionPane.showMessageDialog(this, "Bookmarked: " + location);
        }
    }

    private void showBookmarks() {
        ArrayList<String> bookmarks = bookmarkManager.getBookmarks();
        StringBuilder sb = new StringBuilder("===== BOOKMARKED SPOTS =====\n\n");

        if (bookmarks.isEmpty()) {
            sb.append("No bookmarked locations yet.\nClick '🔖 Bookmark Spot' to pin a destination.");
        } else {
            for (String b : bookmarks) {
                sb.append("• ").append(b).append("\n");
            }
            sb.append("\n(Bookmarked spots are outlined in gold on the map.)");
        }
        outputArea.setText(sb.toString());
    }

    private void showHistory() {
        ArrayList<String> history = historyManager.getHistory();
        StringBuilder sb = new StringBuilder("===== ROUTE HISTORY =====\n\n");

        if (history.isEmpty()) {
            sb.append("No search history recorded yet.");
        } else {
            for (int i = history.size() - 1; i >= 0; i--) {
                Route r = Route.fromCSV(history.get(i));
                if (r != null) {
                    sb.append("• ").append(String.join(" -> ", r.getPath())).append("\n")
                            .append("  ").append(r.getDistance()).append(" km | ")
                            .append(String.format("%.0f", r.getTime())).append(" mins | ₱").append(r.getFare()).append("\n\n");
                }
            }
        }
        outputArea.setText(sb.toString());
    }

    private void clearRecordsDialog() {
        String[] options = {"Clear Favorites", "Clear Bookmarks", "Clear History", "Clear All"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "Select which saved records to clear:",
                "Clear Saved Records",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[2]
        );

        if (choice == 0) {
            favoritesManager.clearFavorites();
            outputArea.setText("Favorites cleared.");
        } else if (choice == 1) {
            bookmarkManager.clearBookmarks();
            mapCanvas.repaint();
            outputArea.setText("Bookmarks cleared.");
        } else if (choice == 2) {
            historyManager.clearHistory();
            outputArea.setText("Route history cleared.");
        } else if (choice == 3) {
            favoritesManager.clearFavorites();
            bookmarkManager.clearBookmarks();
            historyManager.clearHistory();
            mapCanvas.repaint();
            outputArea.setText("All saved records cleared.");
        }
    }
}
