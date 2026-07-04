import javax.swing.*;

public class Bomb extends HoleOccupant {

    static final ImageIcon ICON = ImageLoader.load("bomb_small.png");

    public Bomb(int t) { super(t); }

    public int whack() {
        hide();
        return -500;
    }

    public ImageIcon getIcon() {
        return ICON;
    }
}
