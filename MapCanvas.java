package planner;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.List;

public class MapCanvas extends JPanel {

    private final Graph graph;
    private final Dijkstra dijkstra;
    private final Bookmark bookmarkManager;
    private final Set<String> marsuCampuses;
    private final Set<String> municipalities;

    private List<String> shortestPath;
    private final Map<String, double[]> mapLocalCoords;
    private BufferedImage rawImage;
    private BufferedImage croppedMap;

    private static final double CROP_X = 0.035;
    private static final double CROP_Y = 0.342;
    private static final double CROP_W = 0.930;
    private static final double CROP_H = 0.422;

    private int drawX = 0;
    private int drawY = 0;
    private int drawW = 1;
    private int drawH = 1;

    public MapCanvas(Graph graph, Dijkstra dijkstra, Bookmark bookmarkManager,
                     Set<String> marsuCampuses, Set<String> municipalities) {
        this.graph = graph;
        this.dijkstra = dijkstra;
        this.bookmarkManager = bookmarkManager;
        this.marsuCampuses = marsuCampuses;
        this.municipalities = municipalities;

        loadAndCropMapImage();
        mapLocalCoords = new HashMap<>();

        mapLocalCoords.put("Balanacan Port",        new double[]{0.215, 0.165});
        // Moved slightly right along the northern corridor
        mapLocalCoords.put("Mogpog Town",           new double[]{0.220, 0.285});
        mapLocalCoords.put("Laylay Port",           new double[]{0.155, 0.365});
        // MarSU Main (Boac) sits above Boac Town (smaller y = higher on map)
        mapLocalCoords.put("MarSU Main (Boac)",     new double[]{0.185, 0.355});
        mapLocalCoords.put("Boac Town",             new double[]{0.165, 0.425});
        mapLocalCoords.put("Isok / Mercado (Boac)", new double[]{0.195, 0.455});
        mapLocalCoords.put("Balaring / Bunganay", new double[]{0.155, 0.525});
        mapLocalCoords.put("Gasan Town",            new double[]{0.175, 0.665});
        mapLocalCoords.put("Pinggan (Gasan)",       new double[]{0.275, 0.770});
        mapLocalCoords.put("MarSU Gasan",           new double[]{0.300, 0.805});
        mapLocalCoords.put("Buenavista Town",       new double[]{0.385, 0.875});
        mapLocalCoords.put("Malbog Spring",         new double[]{0.445, 0.840});
        mapLocalCoords.put("Mt. Malindig Area",     new double[]{0.545, 0.855});
        mapLocalCoords.put("Poctoy (Torrijos)",     new double[]{0.765, 0.725});
        mapLocalCoords.put("MarSU Torrijos",        new double[]{0.705, 0.750});
        mapLocalCoords.put("Torrijos Town",         new double[]{0.735, 0.785});
        mapLocalCoords.put("Buyabod Port",          new double[]{0.645, 0.285});
        mapLocalCoords.put("Santa Cruz Town",       new double[]{0.565, 0.295});
        mapLocalCoords.put("MarSU Sta. Cruz",       new double[]{0.595, 0.335});
        mapLocalCoords.put("Polo Island",           new double[]{0.695, 0.215});
        mapLocalCoords.put("Maniwaya Island",       new double[]{0.785, 0.165});
        mapLocalCoords.put("Mongpong Island",       new double[]{0.895, 0.195});
    }

    private void loadAndCropMapImage() {
        String[] candidateNames = {
                "1000131769_2.jpg",
                "marinduque_map.jpg",
                "marinduque_map.png",
                "1000131769.jpg"
        };

        for (String name : candidateNames) {
            try {
                URL resourceUrl = getClass().getResource("/" + name);
                if (resourceUrl == null) {
                    resourceUrl = getClass().getResource(name);
                }
                if (resourceUrl != null) {
                    rawImage = ImageIO.read(resourceUrl);
                } else {
                    File localFile = new File(name);
                    if (localFile.exists()) {
                        rawImage = ImageIO.read(localFile);
                    }
                }

                if (rawImage != null) {
                    int x = Math.max(0, (int) Math.round(rawImage.getWidth() * CROP_X));
                    int y = Math.max(0, (int) Math.round(rawImage.getHeight() * CROP_Y));
                    int w = Math.min(rawImage.getWidth() - x, (int) Math.round(rawImage.getWidth() * CROP_W));
                    int h = Math.min(rawImage.getHeight() - y, (int) Math.round(rawImage.getHeight() * CROP_H));
                    if (w > 10 && h > 10) {
                        croppedMap = rawImage.getSubimage(x, y, w, h);
                    }
                    return;
                }
            } catch (IOException ignored) {
            }
        }
    }

    private void computeFitBounds() {
        int panelW = Math.max(1, getWidth());
        int panelH = Math.max(1, getHeight());
        double mapAspect = (croppedMap != null)
                ? (double) croppedMap.getWidth() / croppedMap.getHeight()
                : 1.45;
        double panelAspect = (double) panelW / panelH;

        if (panelAspect > mapAspect) {
            drawH = panelH;
            drawW = (int) Math.round(drawH * mapAspect);
            drawX = (panelW - drawW) / 2;
            drawY = 0;
        } else {
            drawW = panelW;
            drawH = (int) Math.round(drawW / mapAspect);
            drawX = 0;
            drawY = (panelH - drawH) / 2;
        }
    }

    private Point getPoint(String location) {
        double[] ratio = mapLocalCoords.get(location);
        if (ratio == null) return null;
        int px = drawX + (int) Math.round(drawW * ratio[0]);
        int py = drawY + (int) Math.round(drawH * ratio[1]);
        return new Point(px, py);
    }

    public void setShortestPath(List<String> path) {
        shortestPath = path;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        g2.setColor(new Color(175, 215, 240));
        g2.fillRect(0, 0, getWidth(), getHeight());

        computeFitBounds();

        if (croppedMap != null) {
            g2.drawImage(croppedMap, drawX, drawY, drawW, drawH, this);
            g2.setColor(new Color(90, 125, 150));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRect(drawX, drawY, drawW, drawH);
        } else {
            drawFallbackIsland(g2);
        }

        drawAllEdges(g2);
        drawShortestPath(g2);
        drawAllVertices(g2);
        drawLegend(g2);
    }

    private void drawAllEdges(Graphics2D g2) {
        Set<String> drawnPairs = new HashSet<>();

        for (String locName : graph.getLocationNames()) {
            Vertex v = graph.getVertex(locName);
            Point p1 = getPoint(locName);

            for (Edge edge : v.getEdges()) {
                String destName = edge.getDestination().getName();
                String pairKey = locName.compareTo(destName) < 0
                        ? locName + "|" + destName
                        : destName + "|" + locName;

                if (drawnPairs.contains(pairKey)) continue;
                drawnPairs.add(pairKey);

                Point p2 = getPoint(destName);
                if (p1 == null || p2 == null) continue;

                if (edge.isBoatRoute()) {
                    g2.setColor(new Color(255, 255, 255, 220));
                    g2.setStroke(new BasicStroke(4.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{7, 6}, 0));
                    g2.drawLine(p1.x, p1.y, p2.x, p2.y);

                    g2.setColor(new Color(15, 85, 195));
                    g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{7, 6}, 0));
                    g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                } else {
                    boolean isCircumferential = edge.getRoadName().contains("Circumferential");
                    g2.setColor(new Color(255, 255, 255, 200));
                    g2.setStroke(new BasicStroke(isCircumferential ? 5.0f : 3.6f));
                    g2.drawLine(p1.x, p1.y, p2.x, p2.y);

                    g2.setColor(isCircumferential ? new Color(50, 60, 70) : new Color(135, 95, 45));
                    g2.setStroke(new BasicStroke(isCircumferential ? 2.8f : 1.9f));
                    g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                }
            }
        }
    }

    private void drawShortestPath(Graphics2D g2) {
        if (shortestPath == null || shortestPath.size() <= 1) return;

        for (int i = 0; i < shortestPath.size() - 1; i++) {
            String from = shortestPath.get(i);
            String to = shortestPath.get(i + 1);
            Point p1 = getPoint(from);
            Point p2 = getPoint(to);
            Edge edge = dijkstra.getConnectingEdge(from, to);

            if (p1 == null || p2 == null || edge == null) continue;

            g2.setColor(new Color(255, 255, 255, 235));
            g2.setStroke(new BasicStroke(7.0f));
            g2.drawLine(p1.x, p1.y, p2.x, p2.y);

            g2.setColor(new Color(220, 25, 40));
            if (edge.isBoatRoute()) {
                g2.setStroke(new BasicStroke(4.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{8, 6}, 0));
            } else {
                g2.setStroke(new BasicStroke(4.4f));
            }
            g2.drawLine(p1.x, p1.y, p2.x, p2.y);

            int midX = (p1.x + p2.x) / 2;
            int midY = (p1.y + p2.y) / 2;
            drawRoadBadge(g2, edge.getRoadName(), edge.getDistance(), midX, midY);
        }
    }

    private void drawAllVertices(Graphics2D g2) {
        List<String> bookmarks = bookmarkManager.getBookmarks();
        for (String name : mapLocalCoords.keySet()) {
            Point p = getPoint(name);
            if (p == null) continue;
            boolean isBookmarked = bookmarks.contains(name);
            boolean isEndpoint = shortestPath != null && !shortestPath.isEmpty() &&
                    (shortestPath.get(0).equals(name) || shortestPath.get(shortestPath.size() - 1).equals(name));

            drawVertex(g2, p, name, isBookmarked, isEndpoint);
        }
    }

    private void drawFallbackIsland(Graphics2D g2) {
        int[] ix = {
                drawX + (int)(drawW*0.19), drawX + (int)(drawW*0.42), drawX + (int)(drawW*0.64),
                drawX + (int)(drawW*0.80), drawX + (int)(drawW*0.75), drawX + (int)(drawW*0.54),
                drawX + (int)(drawW*0.36), drawX + (int)(drawW*0.16), drawX + (int)(drawW*0.14)
        };
        int[] iy = {
                drawY + (int)(drawH*0.14), drawY + (int)(drawH*0.17), drawY + (int)(drawH*0.21),
                drawY + (int)(drawH*0.50), drawY + (int)(drawH*0.82), drawY + (int)(drawH*0.89),
                drawY + (int)(drawH*0.89), drawY + (int)(drawH*0.66), drawY + (int)(drawH*0.36)
        };
        g2.setColor(new Color(224, 236, 208));
        g2.fillPolygon(ix, iy, ix.length);
        g2.setColor(new Color(120, 145, 115));
        g2.setStroke(new BasicStroke(2f));
        g2.drawPolygon(ix, iy, ix.length);
    }

    private void drawRoadBadge(Graphics2D g2, String roadName, double km, int x, int y) {
        String shortName = roadName.split("\\(")[0].trim();
        String label = shortName + " (" + km + " km)";
        g2.setFont(new Font("SansSerif", Font.BOLD, 9));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(label) + 10;
        int h = 15;

        g2.setColor(new Color(255, 255, 240, 245));
        g2.fillRoundRect(x - w / 2, y - h / 2, w, h, 6, 6);
        g2.setColor(new Color(195, 30, 45));
        g2.drawRoundRect(x - w / 2, y - h / 2, w, h, 6, 6);
        g2.setColor(new Color(140, 15, 25));
        g2.drawString(label, x - w / 2 + 5, y + 4);
    }

    private void drawVertex(Graphics2D g2, Point p, String name, boolean isBookmarked, boolean isEndpoint) {
        boolean isCampus = marsuCampuses.contains(name);
        boolean isTown = municipalities.contains(name);

        if (isBookmarked) {
            g2.setColor(new Color(255, 195, 0));
            g2.fillOval(p.x - 13, p.y - 13, 26, 26);
        }

        if (isCampus) {
            Polygon diamond = new Polygon(
                    new int[]{p.x, p.x + 11, p.x, p.x - 11},
                    new int[]{p.y - 11, p.y, p.y + 11, p.y}, 4
            );
            g2.setColor(isEndpoint ? new Color(220, 25, 40) : new Color(115, 35, 165));
            g2.fillPolygon(diamond);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawPolygon(diamond);
        } else if (isTown) {
            g2.setColor(new Color(255, 255, 255, 230));
            g2.fillOval(p.x - 10, p.y - 10, 20, 20);
            g2.setColor(isEndpoint ? new Color(220, 25, 40) : new Color(20, 75, 145));
            g2.fillOval(p.x - 7, p.y - 7, 14, 14);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(p.x - 7, p.y - 7, 14, 14);
        } else {
            g2.setColor(isEndpoint ? new Color(220, 25, 40) : new Color(35, 110, 90));
            g2.fillOval(p.x - 5, p.y - 5, 10, 10);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawOval(p.x - 5, p.y - 5, 10, 10);
        }

        g2.setFont(new Font("SansSerif", (isTown || isCampus) ? Font.BOLD : Font.PLAIN, (isTown || isCampus) ? 10 : 9));
        FontMetrics fm = g2.getFontMetrics();
        int lw = fm.stringWidth(name);
        int lx = p.x - lw / 2;
        int ly = p.y - 11;

        g2.setColor(new Color(255, 255, 255, 220));
        g2.fillRoundRect(lx - 3, ly - fm.getAscent() + 1, lw + 6, fm.getHeight(), 4, 4);

        g2.setColor(isCampus ? new Color(95, 20, 145) : (isTown ? new Color(15, 50, 105) : Color.BLACK));
        g2.drawString(name, lx, ly);
    }

    private void drawLegend(Graphics2D g2) {
        int x = 15, y = getHeight() - 108;
        g2.setColor(new Color(255, 255, 255, 240));
        g2.fillRoundRect(x, y, 255, 95, 8, 8);
        g2.setColor(Color.GRAY);
        g2.setStroke(new BasicStroke(1));
        g2.drawRoundRect(x, y, 255, 95, 8, 8);

        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.setColor(Color.BLACK);
        g2.drawString("MAP LEGEND", x + 10, y + 14);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));

        Polygon d = new Polygon(
                new int[]{x + 17, x + 22, x + 17, x + 12},
                new int[]{y + 22, y + 27, y + 32, y + 27}, 4
        );
        g2.setColor(new Color(115, 35, 165));
        g2.fillPolygon(d);
        g2.setColor(Color.BLACK);
        g2.drawString("MarSU Campus (Boac/Gasan/etc.)", x + 32, y + 31);

        g2.setColor(new Color(20, 75, 145));
        g2.fillOval(x + 12, y + 38, 10, 10);
        g2.setColor(Color.BLACK);
        g2.drawString("Municipality Poblacion", x + 32, y + 47);

        g2.setColor(new Color(50, 60, 70));
        g2.setStroke(new BasicStroke(3f));
        g2.drawLine(x + 8, y + 58, x + 26, y + 58);
        g2.setColor(Color.BLACK);
        g2.drawString("Circumferential / Interior Road", x + 32, y + 62);

        g2.setColor(new Color(15, 85, 195));
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4, 4}, 0));
        g2.drawLine(x + 8, y + 73, x + 26, y + 73);
        g2.setColor(Color.BLACK);
        g2.drawString("Port / Island Boat Route", x + 32, y + 77);

        g2.setColor(new Color(255, 195, 0));
        g2.fillOval(x + 12, y + 83, 10, 10);
        g2.setColor(Color.BLACK);
        g2.drawString("Bookmarked Location", x + 32, y + 91);
    }
}
