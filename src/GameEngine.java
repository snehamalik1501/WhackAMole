import java.util.Random;

class GameEngine implements Runnable {

    private final WhackAMole board;
    private final Random rnd = new Random();

    public GameEngine(WhackAMole b) {
        this.board = b;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted() && board.getTimeLeft() > 0) {

                board.decrementTime();

                if (rnd.nextDouble() < 0.6) {
                    int idx = rnd.nextInt(board.getHoleCount());
                    double r = rnd.nextDouble();

                    HoleOccupant occ;
                    int lifespan = 2 + rnd.nextInt(3);

                    if (r < 0.75) occ = new Mole(lifespan);
                    else if (r < 0.9) occ = new BonusMole(lifespan);
                    else occ = new Bomb(lifespan);

                    synchronized (board) {
                        if (board.isHoleEmpty(idx))
                            board.spawnOccupant(idx, occ);
                    }
                }

                board.tickOccupants();
                board.refreshUI();

                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            board.endGame();
        }
    }
}
