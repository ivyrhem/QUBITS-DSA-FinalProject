package planner;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    public static void save(String fileName, String data) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
            writer.write(data);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error saving file: " + fileName);
        }
    }

    public static void saveUnique(String fileName, String data) {
        ArrayList<String> existing = load(fileName);
        if (!existing.contains(data)) {
            save(fileName, data);
        }
    }

    public static void overwrite(String fileName, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, false))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error overwriting file: " + fileName);
        }
    }

    public static void clear(String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, false))) {
            writer.write("");
        } catch (IOException e) {
            System.out.println("Error clearing file: " + fileName);
        }
    }

    public static ArrayList<String> load(String fileName) {
        ArrayList<String> list = new ArrayList<>();
        File file = new File(fileName);

        if (!file.exists()) {
            return list;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    list.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + fileName);
        }

        return list;
    }
}
