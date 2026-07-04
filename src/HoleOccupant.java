import javax.swing.*;
import java.io.Serializable;

public abstract class HoleOccupant implements Serializable {

    protected boolean visible = true;
    protected int remainingTicks;

    public HoleOccupant(int ticks) {
        this.remainingTicks = ticks;
    }

    public abstract int whack();
    public abstract ImageIcon getIcon();

    public boolean isVisible() { return visible; }
    public void hide() { visible = false; }

    public void tick() {
        if (remainingTicks > 0) remainingTicks--;
        if (remainingTicks <= 0) hide();
    }

    public void onSpawn() { visible = true; }
}

