import java.awt.Component;
import java.awt.Graphics;

/** Behavior that depends on where the game is in its life cycle. */
interface GameState {
    /** True while the game loop keeps running and the player may act. */
    boolean isRunning();

    /** Draws what this state shows on the board. The black background is already painted. */
    void render(Board board, Graphics g);

    /** Presents the outcome after the game loop has ended. */
    void showResult(GameResultFacade facade, Graphics g, Component owner);
}
