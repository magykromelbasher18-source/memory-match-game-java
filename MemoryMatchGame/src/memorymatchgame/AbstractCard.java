package memorymatchgame;

public abstract class AbstractCard {
    protected int id;
    protected boolean isFlipped;
    protected boolean isMatched;

    public AbstractCard(int id) {
        this.id = id;
        this.isFlipped = false;
        this.isMatched = false;
    }

    public void flip() {
        if (!isMatched) {
            isFlipped = !isFlipped;
        }
    }

    public boolean isFlipped() { return isFlipped; }
    public boolean isMatched() { return isMatched; }
    
    public void setMatched(boolean matched) { 
        this.isMatched = matched; 
        if(matched) this.isFlipped = true; 
    }

    // Abstract methods for Polymorphism
    public abstract String getContent(); 
    public abstract boolean matches(AbstractCard other);
}