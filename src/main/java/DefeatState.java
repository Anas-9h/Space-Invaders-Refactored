import java.awt.Component;
import java.awt.Graphics;

/** The player lost, either destroyed or because the aliens invaded. The message tells which. */
class DefeatState implements GameState {
    private final String message;

    DefeatState(String message) {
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
        facade.showResult(g, owner, false, message);
    }
}
