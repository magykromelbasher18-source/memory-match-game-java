package memorymatchgame;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Date;

class ScoreBoard {
    private List<ScoreEntry> highScores;
    private static final int MAX_ENTRIES = 10;
    // .bin extension for the internal binary save
    private static final String SCORES_FILE = "scores.bin"; 
    
    public ScoreBoard() {
        highScores = new ArrayList<>();
        loadScoresFromFile();
    }
    
    public void addScore(String username, int score) {
        ScoreEntry newEntry = new ScoreEntry(username, score);
        highScores.add(newEntry);
        
        Collections.sort(highScores);
        if (highScores.size() > MAX_ENTRIES) {
            highScores = highScores.subList(0, MAX_ENTRIES);
        }
        
        saveScoresToFile();
    }
    
    public List<ScoreEntry> getTopScores(int count) {
        if (count > highScores.size()) count = highScores.size();
        return highScores.subList(0, count);
    }
    
    public void clearAllScores() {
        highScores.clear();
        saveScoresToFile();
    }

    // --- NEW: EXPORT TO TEXT FILE (Readable Report) ---
    public void exportToTextFile() {
        File file = new File("GameResults.txt");
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("=================================");
            writer.println("   MEMORY MATCH - HIGH SCORES    ");
            writer.println("=================================");
            writer.println(String.format("%-15s | %-10s", "USERNAME", "SCORE"));
            writer.println("---------------------------------");
            
            for (ScoreEntry entry : highScores) {
                writer.println(String.format("%-15s | %-10d", entry.getUsername(), entry.getScore()));
            }
            
            writer.println("=================================");
            writer.println("Exported on: " + new Date());
            writer.flush();
            System.out.println("Export successful to " + file.getAbsolutePath());
            
        } catch (IOException e) {
            System.out.println("Error exporting scores: " + e.getMessage());
        }
    }

    // --- BINARY SAVING (SERIALIZATION) ---
    private void saveScoresToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SCORES_FILE))) {
            oos.writeObject(highScores); 
        } catch (IOException e) {
            System.out.println("Error saving scores: " + e.getMessage());
        }
    }
    
    // --- BINARY LOADING (DESERIALIZATION) ---
    @SuppressWarnings("unchecked")
    private void loadScoresFromFile() {
        File file = new File(SCORES_FILE);
        if (!file.exists()) return;
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            highScores = (List<ScoreEntry>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading scores (starting fresh): " + e.getMessage());
            highScores = new ArrayList<>();
        }
    }
}