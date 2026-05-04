package memorymatchgame;

import javafx.application.Application;
import javafx.stage.Stage;

public class MemoryMatchGame extends Application {
    private Stage primaryStage;
    private ScoreBoard scoreBoard;
    private UserManager userManager;
    private PageManager pageManager;
    public GameState gameState; // Public so PageManager can access it
    
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.primaryStage.setTitle("Memory Match Game");
        
        // Initialize Managers
        this.scoreBoard = new ScoreBoard();
        this.userManager = new UserManager();
        this.pageManager = new PageManager(this);
        
        // Start at the Welcome/Start Page
        pageManager.navigateToStart();
        primaryStage.show();
    }
    
    // Getters for PageManager to use
    public Stage getPrimaryStage() { return primaryStage; }
    public ScoreBoard getScoreBoard() { return scoreBoard; }
    public UserManager getUserManager() { return userManager; }
    public GameState getGameState() { return gameState; }
    
    public static void main(String[] args) {
        launch(args);
    }
}