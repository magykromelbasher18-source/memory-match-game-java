package memorymatchgame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Board {
    private List<AbstractCard> cards;
    private int rows;
    private int cols;

    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.cards = new ArrayList<>();
        initializeBoard();
    }

    private void initializeBoard() {
        int totalPairs = (rows * cols) / 2;
        int idCounter = 0;

        for (int i = 1; i <= totalPairs; i++) {
            String value = String.valueOf(i);
            cards.add(new TextCard(idCounter++, value));
            cards.add(new TextCard(idCounter++, value));
        }
        Collections.shuffle(cards);
    }

    public AbstractCard getCard(int index) {
        if (index >= 0 && index < cards.size()) {
            return cards.get(index);
        }
        return null;
    }

    public int getSize() {
        return cards.size();
    }
}