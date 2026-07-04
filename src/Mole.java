import javax.swing.*;

public class Mole extends HoleOccupant {

    static final ImageIcon ICON = ImageLoader.load("mole_small.png");

    public Mole(int t) { super(t); }

    public int whack() {
        hide();
        return 100;
    }

    public ImageIcon getIcon() {
        return ICON;
    }
}
