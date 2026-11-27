
package com.gridduel;

import java.io.*;
import java.util.ArrayList;

public class GameHistoryManager {

    private ArrayList<GameRecord> history;

    private final String FILE_NAME = "game_history.dat";

    public GameHistoryManager() {

    history = new ArrayList<>();

    File file = new File(FILE_NAME);

    System.out.println("History file location: "
            + file.getAbsolutePath());

    loadHistory();

    displayHistory();
}

    // Add a completed match to history
    public void addRecord(GameRecord record) {

        history.add(record);

        saveHistory();

        System.out.println("Game record added.");
    }

    // Save all records to a file
    public void saveHistory() {

        try (ObjectOutputStream output =
                new ObjectOutputStream(
                        new FileOutputStream(FILE_NAME))) {

            output.writeObject(history);

            System.out.println("Game history saved.");

        } catch (IOException e) {

            System.out.println("Error saving game history: "
                    + e.getMessage());
        }
    }

    // Load records from the file
    @SuppressWarnings("unchecked")
    public void loadHistory() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("No previous game history found.");
            return;
        }

        try (ObjectInputStream input =
                new ObjectInputStream(
                        new FileInputStream(FILE_NAME))) {

            history = (ArrayList<GameRecord>) input.readObject();

            System.out.println("Game history loaded. Total matches: "
                    + history.size());

        } catch (IOException | ClassNotFoundException e) {

            System.out.println("Error loading game history: "
                    + e.getMessage());
        }
    }

    // Return all match records
    public ArrayList<GameRecord> getHistory() {
        return new ArrayList<>(history);
    }

    // Display match history
    public void displayHistory() {

        System.out.println("\n===== GAME HISTORY =====");

        for (GameRecord record : history) {
            System.out.println(record);
        }

        System.out.println("========================");
    }
}
