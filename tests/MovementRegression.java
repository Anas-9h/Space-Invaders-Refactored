import java.lang.reflect.Field;
import java.util.List;

/** Runs the same deterministic movement scenarios on Stage 1 and Stage 2. */
public class MovementRegression implements Commons {
    private static int checks;
    private static class TestBoard extends Board {
        @Override public void run() { }
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }
    private static Object field(Board board, String name) throws Exception {
        Field field = Board.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(board);
    }
    private static void set(Board board, String name, Object value) throws Exception {
        Field field = Board.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(board, value);
    }
    @SuppressWarnings("unchecked")
    private static List<Alien> aliens(Board board) throws Exception {
        return (List<Alien>) field(board, "aliens");
    }
    private static void scenario(int scenario) throws Exception {
        Board board = new TestBoard();
        List<Alien> aliens = aliens(board);
        ((Shot) field(board, "shot")).die();
        // Keep active bombs well away from the player. No random launch is possible.
        for (Alien a : aliens) {
            a.getBomb().setDestroyed(false);
            a.getBomb().setX(0);
            a.getBomb().setY(10);
        }
        int direction = -1, drops = 0;
        Alien first = aliens.get(0), second = aliens.get(1);
        second.die();
        if (scenario == 1) { first.setX(BORDER_LEFT); direction = 1; drops = 1; }
        if (scenario == 2) { set(board, "direction", 1); first.setX(BOARD_WIDTH - BORDER_RIGHT); drops = 1; }
        if (scenario == 3) { first.setY(GROUND - ALIEN_HEIGHT + 1); }
        if (scenario == 4) { second.setY(GROUND - ALIEN_HEIGHT + 1); }
        if (scenario == 5) { first.setY(GROUND - ALIEN_HEIGHT); }
        // Two opposing boundaries preserve the original order-sensitive behavior.
        if (scenario == 6) { first.setX(BORDER_LEFT); second.setX(BOARD_WIDTH-BORDER_RIGHT); drops = 2; }
        int[] xs = new int[24], ys = new int[24];
        for (int i=0; i<24; i++) { xs[i]=aliens.get(i).getX(); ys[i]=aliens.get(i).getY(); }
        board.animationCycle();
        for (int i=0; i<24; i++) {
            Alien a = aliens.get(i);
            check(a.getX() == xs[i] + (a.isVisible() ? direction : 0), "horizontal " + scenario + ":" + i);
            check(a.getY() == ys[i] + drops*GO_DOWN, "vertical " + scenario + ":" + i);
            check(a.getBomb().getY() == 11 && !a.getBomb().isDestroyed(), "bomb unaffected " + i);
        }
        check((int)field(board,"direction") == direction,"direction");
        GameState state = (GameState) field(board, "state");
        check(state.isRunning() == (scenario != 3), "game state");
        check(!(state instanceof DefeatState) == (scenario != 3), "outcome");
        if (scenario == 3) check(((DefeatState) state).message().contains("Aliens"), "invasion message");
    }
    public static void main(String[] args) throws Exception {
        for (int i=0; i<7; i++) scenario(i);
        System.out.println("Movement assertions passed: " + checks);
    }
}
