import java.awt.Color;

public enum Team {
    RED(Color.RED),
    BLUE(Color.CYAN),
    NONE(Color.YELLOW);

    public final Color color;

    Team(Color color) {
        this.color = color;
    }
}
