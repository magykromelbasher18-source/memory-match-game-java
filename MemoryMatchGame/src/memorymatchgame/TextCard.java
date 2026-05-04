package memorymatchgame;

public class TextCard extends AbstractCard {
    private String textValue;

    public TextCard(int id, String textValue) {
        super(id);
        this.textValue = textValue;
    }

    @Override
    public String getContent() {
        return textValue;
    }

    @Override
    public boolean matches(AbstractCard other) {
        if (other instanceof TextCard) {
            return this.textValue.equals(((TextCard) other).textValue);
        }
        return false;
    }
}