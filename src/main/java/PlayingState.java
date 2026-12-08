import java.awt.Component;
import java.awt.Graphics;

/** The game is in progress: the world is drawn and there is no result to show yet. */
class PlayingState implements GameState, Commons {
    @Override
    public boolean isRunning() {
        return true;
    }

    @Override
    public void render(Board board, Graphics g) {
        g.drawLine(0, GROUND, BOARD_WIDTH, GROUND);
        board.drawAliens(g);
        board.drawPlayer(g);
        board.drawShot(g);
        board.drawBombing(g);
    }

    @Override
    public void showResult(GameResultFacade facade, Graphics g, Component owner) {
    }
}
