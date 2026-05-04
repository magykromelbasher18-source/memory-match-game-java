package memorymatchgame;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.HashMap;
import java.util.Map;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.application.Platform;

class PageManager implements EventHandler<ActionEvent> {
    private MemoryMatchGame mainApp;
    private Scene currentScene;
    
    // Game Logic Variables
    private int firstCard = -1;
    private int secondCard = -1;
    private boolean isChecking = false;
    private Map<Integer, Button> cardButtons;
    
    // UI Elements
    private Label scoreLabel;
    private Label timerLabel;
    private boolean gameOverHandled = false;
    
    // Navigation Buttons
    private Button btnRestart;
    private Button btnScorePage;
    private Button btnLogout;
    private Button btnBackToGame;
    private Button btnNewGame;
    private Button btnClearScores;
    
    // Timer
    private Thread timerThread;
    private volatile boolean timerRunning = false;
    
    public PageManager(MemoryMatchGame app) {
        this.mainApp = app;
        this.cardButtons = new HashMap<>();
    }
    
    @Override
    public void handle(ActionEvent event) {
        Object source = event.getSource();
        
        if (source == btnRestart) {
            navigateToGame();
        } else if (source == btnScorePage) {
            navigateToScores();
        } else if (source == btnLogout) {
            mainApp.getUserManager().logout();
            navigateToLogin();
        } else if (source == btnBackToGame) {
            if (mainApp.getGameState() != null && mainApp.getGameState().isGameActive()) {
                BorderPane root = createGamePage();
                currentScene = new Scene(root, 800, 600);
                mainApp.getPrimaryStage().setScene(currentScene);
            } else {
                navigateToGame();
            }
        } else if (source == btnNewGame) {
            mainApp.getUserManager().logout();
            navigateToLogin();
        } else if (source == btnClearScores) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirm Clear");
            confirm.setHeaderText("Clear All Scores");
            confirm.setContentText("Are you sure? This cannot be undone.");
            Optional<ButtonType> result = confirm.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                mainApp.getScoreBoard().clearAllScores();
                navigateToScores();
            }
        }
    }
    
    // ==================== 1. START PAGE ====================
    public void navigateToStart() {
        Label lblTitle = new Label("Memory Match");
        lblTitle.setFont(Font.font("Verdana", FontWeight.BOLD, 36));
        lblTitle.setTextFill(Color.DARKBLUE);
        lblTitle.setEffect(new javafx.scene.effect.DropShadow(2, Color.GRAY));

        Button btnStart = createStyledButton("Start Game", "#4CAF50"); // Green
        btnStart.setOnAction(e -> navigateToLogin());
        
        Button btnExit = createStyledButton("Exit", "#f44336"); // Red
        btnExit.setOnAction(e -> mainApp.getPrimaryStage().close());
        
        VBox menuBox = new VBox(20);
        menuBox.setAlignment(Pos.CENTER);
        menuBox.getChildren().addAll(btnStart, btnExit);

        VBox root = new VBox(40);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #E0F7FA, #E1BEE7);");
        root.getChildren().addAll(lblTitle, menuBox);
        
        currentScene = new Scene(root, 600, 450);
        mainApp.getPrimaryStage().setScene(currentScene);
    }
    
    // ==================== 2. LOGIN PAGE (UPDATED & SYMMETRIC) ====================
    public void navigateToLogin() {
        // 1. Title
        Label lblTitle = new Label("Player Login");
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        lblTitle.setTextFill(Color.DARKSLATEBLUE);
        
        // 2. Input Field (Styled as a rounded pill)
        TextField tfUser = new TextField();
        tfUser.setPromptText("Enter your username");
        tfUser.setMaxWidth(250); // Fixed width for symmetry
        tfUser.setPrefHeight(40);
        tfUser.setStyle("-fx-background-radius: 20; -fx-border-radius: 20; -fx-border-color: #B0BEC5; -fx-padding: 0 15 0 15; -fx-font-size: 14px;");
        
        // 3. Login Button (Same width as input for symmetry)
        Button btnLogin = new Button("Start Game");
        btnLogin.setPrefWidth(250); // Matches TextField width
        btnLogin.setPrefHeight(40);
        btnLogin.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        btnLogin.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 20; -fx-cursor: hand;");
        
        // Hover effect for button
        btnLogin.setOnMouseEntered(e -> btnLogin.setStyle("-fx-background-color: #45a049; -fx-text-fill: white; -fx-background-radius: 20; -fx-cursor: hand;"));
        btnLogin.setOnMouseExited(e -> btnLogin.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 20;"));

        // 4. Back Button (Subtle link style)
        Button btnBack = new Button("Go Back");
        btnBack.setStyle("-fx-background-color: transparent; -fx-text-fill: #757575; -fx-underline: true; -fx-cursor: hand;");
        btnBack.setOnAction(e -> navigateToStart());

        // Login Action Logic
        EventHandler<ActionEvent> attemptLogin = e -> {
            String name = tfUser.getText().trim();
            if (!name.isEmpty()) {
                mainApp.getUserManager().login(name);
                navigateToGame();
            } else {
                // Red border on error
                tfUser.setStyle("-fx-background-radius: 20; -fx-border-radius: 20; -fx-border-color: red; -fx-padding: 0 15 0 15; -fx-font-size: 14px;");
                showAlert("Login Error", "Please enter a valid username.");
            }
        };
        
        btnLogin.setOnAction(attemptLogin);
        tfUser.setOnAction(attemptLogin); // Allow pressing Enter key

        // 5. Card Container (The White Box)
        VBox card = new VBox(20); // 20px spacing between items
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(350);
        card.setMaxHeight(300);
        card.setPadding(new Insets(40));
        // White background with soft shadow
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 20, 0, 0, 0);");
        
        card.getChildren().addAll(lblTitle, tfUser, btnLogin, btnBack);
        
        // 6. Root Background (Gradient)
        StackPane root = new StackPane(card);
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #4FC3F7, #29B6F6);");

        currentScene = new Scene(root, 600, 450);
        mainApp.getPrimaryStage().setScene(currentScene);
    }
    
    // ==================== 3. GAME PAGE ====================
    public void navigateToGame() {
        gameOverHandled = false;
        stopGameTimer();
        
        String user = mainApp.getUserManager().getCurrentUser();
        mainApp.gameState = new GameState(user);
        
        BorderPane root = createGamePage();
        currentScene = new Scene(root, 850, 650);
        mainApp.getPrimaryStage().setScene(currentScene);
        
        startGameTimer();
    }

    private BorderPane createGamePage() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #ECEFF1;"); 
        
        HBox topBar = new HBox(20);
        topBar.setAlignment(Pos.CENTER);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");

        Label lblUser = new Label("Player: " + mainApp.getGameState().getCurrentUser());
        lblUser.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        scoreLabel = new Label("Score: 0");
        scoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        scoreLabel.setTextFill(Color.DARKGREEN);
        
        timerLabel = new Label("Time: 60s");
        timerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        timerLabel.setTextFill(Color.DARKRED);
        
        topBar.getChildren().addAll(lblUser, new Separator(javafx.geometry.Orientation.VERTICAL), scoreLabel, new Separator(javafx.geometry.Orientation.VERTICAL), timerLabel);
        root.setTop(topBar);
        
        GridPane gameBoard = createGameBoard();
        root.setCenter(gameBoard);
        
        HBox bottomBox = createGameControls();
        root.setBottom(bottomBox);
        
        return root;
    }
    
    private GridPane createGameBoard() {
        GridPane gameBoard = new GridPane();
        gameBoard.setAlignment(Pos.CENTER);
        gameBoard.setHgap(12);
        gameBoard.setVgap(12);
        gameBoard.setPadding(new Insets(20));
        
        GameState gameState = mainApp.getGameState();
        int totalCards = gameState.getTotalCards();
        int cols = 4;
        
        cardButtons.clear();
        
        for (int i = 0; i < totalCards; i++) {
            Button card = new Button();
            card.setPrefSize(90, 110);
            card.setFont(Font.font("Arial", FontWeight.BOLD, 24));
            card.setStyle("-fx-base: #B0BEC5; -fx-background-radius: 8;");
            
            cardButtons.put(i, card);
            updateCardAppearance(card, i);
            
            final int index = i;
            card.setOnAction(e -> handleCardClick(card, index));
            gameBoard.add(card, i % cols, i / cols);
        }
        return gameBoard;
    }
    
    private void handleCardClick(Button card, int index) {
        GameState gs = mainApp.getGameState();
        if (isChecking || gs.isCardMatched(index) || gs.isCardFlipped(index)) return;
        
        if (firstCard == -1) {
            firstCard = index;
            gs.flipCard(index);
            updateCardAppearance(card, index);
        } else if (secondCard == -1 && index != firstCard) {
            secondCard = index;
            gs.flipCard(index);
            updateCardAppearance(card, index);
            
            isChecking = true;
            new Thread(() -> {
                try { Thread.sleep(600); } catch (InterruptedException ignored) {}
                Platform.runLater(() -> {
                    boolean match = gs.checkMatch(firstCard, secondCard);
                    if (!match) {
                        gs.flipCard(firstCard);
                        gs.flipCard(secondCard);
                    }
                    updateCardAppearance(cardButtons.get(firstCard), firstCard);
                    updateCardAppearance(cardButtons.get(secondCard), secondCard);
                    firstCard = -1; secondCard = -1; isChecking = false;
                    updateGameInfo();
                    checkWinCondition();
                });
            }).start();
        }
    }
    
    private void updateCardAppearance(Button card, int index) {
        GameState gs = mainApp.getGameState();
        if (gs.isCardMatched(index)) {
            card.setText(gs.getCardContent(index));
            card.setDisable(true);
            card.setStyle("-fx-background-color: #66BB6A; -fx-text-fill: white; -fx-background-radius: 8; -fx-opacity: 1.0; -fx-effect: innershadow(three-pass-box, rgba(0,0,0,0.2), 5, 0, 0, 0);");
        } else if (gs.isCardFlipped(index)) {
            card.setText(gs.getCardContent(index));
            card.setDisable(true);
            card.setStyle("-fx-background-color: #FFCA28; -fx-text-fill: black; -fx-background-radius: 8; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 5, 0, 0, 0);");
        } else {
            card.setText("?");
            card.setDisable(false);
            card.setStyle("-fx-background-color: linear-gradient(to bottom right, #3F51B5, #1A237E); -fx-text-fill: white; -fx-background-radius: 8;");
        }
    }
    
    private HBox createGameControls() {
        btnRestart = createStyledButton("Restart", "#FF7043");
        btnScorePage = createStyledButton("High Scores", "#AB47BC");
        btnLogout = createStyledButton("Logout", "#78909C");
        btnRestart.setOnAction(this);
        btnScorePage.setOnAction(this);
        btnLogout.setOnAction(this);
        HBox bottomBox = new HBox(15, btnRestart, btnScorePage, btnLogout);
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setPadding(new Insets(15));
        return bottomBox;
    }
    
    private void updateGameInfo() {
        if (mainApp.getGameState() != null) {
            scoreLabel.setText("Score: " + mainApp.getGameState().getCurrentScore());
            timerLabel.setText("Time: " + mainApp.getGameState().getTimeRemaining() + "s");
        }
    }

    private void checkWinCondition() {
        int matched = 0;
        int total = mainApp.getGameState().getTotalCards();
        for (int i = 0; i < total; i++) {
            if (mainApp.getGameState().isCardMatched(i)) matched++;
        }
        if (matched == total && !gameOverHandled) {
            gameOverProcedure("You Won! All pairs found.");
        }
    }
    
    // ==================== 4. SCORES PAGE ====================
    // ... inside PageManager.java ...

    // ==================== 4. SCORES PAGE (Updated) ====================
    public void navigateToScores() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: linear-gradient(to top, #fff1eb, #ace0f9);");
        
        Label lblTitle = new Label("🏆 Hall of Fame 🏆");
        lblTitle.setFont(Font.font("Segoe UI Emoji", FontWeight.BOLD, 32));
        lblTitle.setTextFill(Color.DARKMAGENTA);
        
        TextArea taScores = new TextArea();
        taScores.setEditable(false);
        taScores.setMaxWidth(400);
        taScores.setMaxHeight(300);
        taScores.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 14px;");
        
        StringBuilder sb = new StringBuilder();
        List<ScoreEntry> scores = mainApp.getScoreBoard().getTopScores(10);
        if (scores.isEmpty()) {
            sb.append("No scores recorded yet.");
        } else {
            int rank = 1;
            for(ScoreEntry s : scores) {
                sb.append(String.format("%-3d %-15s %d pts\n", rank++, s.getUsername(), s.getScore()));
            }
        }
        taScores.setText(sb.toString());
        
        // --- BUTTONS ---
        btnBackToGame = createStyledButton("Back to Game", "#42A5F5");
        btnBackToGame.setOnAction(this);
        
        btnNewGame = createStyledButton("New Player", "#66BB6A");
        btnNewGame.setOnAction(this);
        
        btnClearScores = createStyledButton("Reset Board", "#EF5350");
        btnClearScores.setOnAction(this);
        
        // NEW EXPORT BUTTON
        Button btnExport = createStyledButton("Save to File", "#FFA726"); // Orange color
        btnExport.setOnAction(e -> {
            mainApp.getScoreBoard().exportToTextFile();
            showAlert("Success", "Results saved to 'GameResults.txt'!");
        });
        
        // Add the new button to the layout
        HBox buttonBox = new HBox(15, btnBackToGame, btnNewGame, btnExport, btnClearScores);
        buttonBox.setAlignment(Pos.CENTER);
        
        root.getChildren().addAll(lblTitle, taScores, buttonBox);
        
        currentScene = new Scene(root, 700, 550); // Slightly wider to fit buttons
        mainApp.getPrimaryStage().setScene(currentScene);
    }

    // ==================== HELPERS ====================
    private Button createStyledButton(String text, String colorHex) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        btn.setStyle("-fx-background-color: " + colorHex + "; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 20 10 20;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color:derive(" + colorHex + ", 20%); -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 20 10 20; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: " + colorHex + "; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 20 10 20;"));
        return btn;
    }

    private void startGameTimer() {
        if (timerRunning) return;
        timerRunning = true;
        timerThread = new Thread(() -> {
            try {
                while (timerRunning && mainApp.getGameState() != null && mainApp.getGameState().isGameActive()) {
                    Thread.sleep(1000);
                    Platform.runLater(() -> {
                        if (mainApp.getGameState() != null) {
                            mainApp.getGameState().decrementTime();
                            updateGameInfo();
                            if (mainApp.getGameState().getTimeRemaining() <= 0 && !gameOverHandled) {
                                gameOverProcedure("Time's Up!");
                            }
                        }
                    });
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            finally { timerRunning = false; }
        });
        timerThread.setDaemon(true);
        timerThread.start();
    }
    
    private void stopGameTimer() {
        timerRunning = false;
        if (timerThread != null) {
            timerThread.interrupt();
            timerThread = null;
        }
    }
    
    private void gameOverProcedure(String reason) {
        if (gameOverHandled || mainApp.getGameState() == null) return;
        gameOverHandled = true;
        timerRunning = false;
        int finalScore = mainApp.getGameState().getCurrentScore();
        String username = mainApp.getGameState().getCurrentUser();
        mainApp.getScoreBoard().addScore(username, finalScore);
        mainApp.getUserManager().updateScore(finalScore);
        showAlert("Game Over", reason + "\nFinal Score: " + finalScore);
        navigateToScores();
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public Scene getCurrentScene() { return currentScene; }
}