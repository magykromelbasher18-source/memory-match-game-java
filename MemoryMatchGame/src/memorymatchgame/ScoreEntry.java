package memorymatchgame;

import java.io.Serializable;
import java.util.Date;

// Implements Serializable so it can be saved to a binary file
class ScoreEntry implements Comparable<ScoreEntry>, Serializable {
    
    // Version ID helps Java ensure the saved file matches the class
    private static final long serialVersionUID = 1L; 
    
    private String username;
    private int score;
    private Date dateAchieved;
    
    public ScoreEntry(String username, int score) {
        this.username = username;
        this.score = score;
        this.dateAchieved = new Date();
    }
    
    public String getUsername() { return username; }
    public int getScore() { return score; }
    public Date getDateAchieved() { return dateAchieved; }
    
    // Sorts scores from Highest to Lowest
    @Override
    public int compareTo(ScoreEntry other) {
        return Integer.compare(other.score, this.score);
    }
    
    @Override
    public String toString() {
        return username + ": " + score + " points";
    }
}