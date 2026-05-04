/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package memorymatchgame;
import java.util.HashMap;
import java.util.Map;

class UserManager {
    private Map<String, Integer> userScores;
    private String currentUser;
    
    public UserManager() {
        userScores = new HashMap<>();
        currentUser = null;
    }
    
    public boolean login(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        currentUser = username.trim();
        if (!userScores.containsKey(currentUser)) {
            userScores.put(currentUser, 0);
        }
        return true;
    }
    
    public void logout() { currentUser = null; }
    
    public void updateScore(int score) {
        if (currentUser != null) {
            userScores.put(currentUser, score);
        }
    }
    
    public String getCurrentUser() { return currentUser; }
    public Integer getUserScore(String username) { return userScores.get(username); }
}