import java.awt.Component;
import java.awt.Graphics;

/** All aliens were destroyed. The world is no longer drawn and the victory screen is shown. */
class VictoryState implements GameState {
    private final String message;

    VictoryState(String message) {
        this.message = message;
    }

    String message() {
        return message;
    }

    @Override
    public boolean isRunning() {
        return false;
    }

    @Override
    public void render(Board board, Graphics g) {
    }

    @Override
    public void showResult(GameResultFacade facade, Graphics g, Component owner) {
        facade.showResult(g, owner, true, message);
    }
}
