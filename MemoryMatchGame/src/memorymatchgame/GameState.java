package memorymatchgame;

class GameState {
    private String currentUser;
    private int currentScore;
    private int timeRemaining;
    private boolean isGameActive;
    
    // COMPOSITION: GameState HAS-A Board
    private Board board;
    
    private int rows = 4;
    private int cols = 4;
    private int totalPairs;
    private int pairsFound;
   
    public GameState(String username) {
        this.currentUser = username;
        this.currentScore = 0;
        this.timeRemaining = 60;
        this.isGameActive = true;
        this.totalPairs = (rows * cols) / 2;
        this.pairsFound = 0;
        
        // Initialize Board
        this.board = new Board(rows, cols);
    }
   
    public void incrementScore(int points) {
        currentScore += points;
    }
   
    public void decrementTime() {
        if (timeRemaining > 0) {
            timeRemaining--;
        }
        if (timeRemaining == 0) {
            isGameActive = false;
        }
    }
   
    public boolean checkMatch(int pos1, int pos2) {
        AbstractCard card1 = board.getCard(pos1);
        AbstractCard card2 = board.getCard(pos2);

        // Polymorphism
        boolean isMatch = card1.matches(card2);
       
        if (isMatch) {
            card1.setMatched(true);
            card2.setMatched(true);
            pairsFound++;
            incrementScore(100);
           
            if (pairsFound == totalPairs) {
                isGameActive = false;
                incrementScore(timeRemaining * 10);
            }
        } else {
            decrementTime();
        }
       
        return isMatch;
    }
   
    public void flipCard(int position) {
        AbstractCard card = board.getCard(position);
        if(card != null) {
            card.flip();
        }
    }
   
    public String getCardContent(int position) {
        return board.getCard(position).getContent();
    }

    public boolean isCardFlipped(int position) {
        return board.getCard(position).isFlipped();
    }

    public boolean isCardMatched(int position) {
        return board.getCard(position).isMatched();
    }

    public int getCurrentScore() { return currentScore; }
    public int getTimeRemaining() { return timeRemaining; }
    public boolean isGameActive() { return isGameActive; }
    public int getTotalCards() { return board.getSize(); }
    public String getCurrentUser() { return currentUser; }
}