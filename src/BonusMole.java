import javax.swing.*;

public class BonusMole extends HoleOccupant {

    static final ImageIcon ICON = ImageLoader.load("king_small.png");

    public BonusMole(int t) { super(t); }

    public int whack() {
        hide();
        return 1000;
    }

    public ImageIcon getIcon() {
        return ICON;
    }
}

