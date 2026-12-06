package planner;

import java.util.ArrayList;

public class Bookmark {

    private final String FILE = "bookmarks.csv";

    public void addBookmark(String location) {
        FileManager.saveUnique(FILE, location);
    }

    public void removeBookmark(String location) {
        ArrayList<String> list = getBookmarks();
        list.remove(location);
        FileManager.overwrite(FILE, list);
    }

    public ArrayList<String> getBookmarks() {
        return FileManager.load(FILE);
    }

    public void clearBookmarks() {
        FileManager.clear(FILE);
    }
}