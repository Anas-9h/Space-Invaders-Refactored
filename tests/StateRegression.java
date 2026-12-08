import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.util.List;

/** Checks the State pattern: the flow flags are replaced by state objects that own the behavior. */
public class StateRegression implements Commons {
    private static int checks;
    private static class TestBoard extends Board {
        @Override public void run() { }
    }
    /** Runs the real game loop only when asked, so the constructor's animator thread stays idle. */
    private static class LoopBoard extends Board {
        final BufferedImage image = blank();
        volatile boolean real;
        @Override public void run() { if (real) super.run(); }
        @Override public java.awt.Graphics getGraphics() { return image.createGraphics(); }
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }
    private static Object field(Board board, String name) throws Exception {
        Field f = Board.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(board);
    }
    @SuppressWarnings("unchecked")
    private static List<Alien> aliens(Board board) throws Exception { return (List<Alien>) field(board, "aliens"); }

    /** Parks every bomb so that no random launch or hit can influence the cycle. */
    private static Board quietBoard() throws Exception {
        Board board = new TestBoard();
        ((Shot) field(board, "shot")).die();
        for (Alien a : aliens(board)) {
            a.getBomb().setDestroyed(false);
            a.getBomb().setX(0);
            a.getBomb().setY(10);
        }
        return board;
    }
    private static BufferedImage blank() {
        return new BufferedImage(BOARD_WIDTH, BOARD_HEIGTH, BufferedImage.TYPE_INT_ARGB);
    }
    private static boolean isBlank(BufferedImage image) {
        for (int y = 0; y < image.getHeight(); y++)
            for (int x = 0; x < image.getWidth(); x++)
                if (image.getRGB(x, y) != 0) return false;
        return true;
    }
    private static boolean sameImage(BufferedImage a, BufferedImage b) {
        for (int y = 0; y < a.getHeight(); y++)
            for (int x = 0; x < a.getWidth(); x++)
                if (a.getRGB(x, y) != b.getRGB(x, y)) return false;
        return true;
    }

    public static void main(String[] args) throws Exception {
        String victory = "Parab\u00e9ns! Voc\u00ea salvou a gal\u00e1xia!";
        String invaded = "Aliens est\u00e3o invadindo a gal\u00e1xia!";
        String destroyed = "Seu planeta nos pertence agora...";

        // 1. The context starts in the playing state and no flow flags remain.
        Board board = quietBoard();
        check(field(board, "state") instanceof PlayingState, "initial state");
        check(((GameState) field(board, "state")).isRunning(), "playing runs");
        for (String old : new String[] {"ingame", "havewon", "message"}) {
            boolean absent = false;
            try { Board.class.getDeclaredField(old); } catch (NoSuchFieldException e) { absent = true; }
            check(absent, "flag removed: " + old);
        }

        // 2. Transitions are triggered by the context.
        board = quietBoard();
        board.animationCycle();
        check(field(board, "state") instanceof PlayingState, "no transition without cause");

        board = quietBoard();
        java.lang.reflect.Field deaths = Board.class.getDeclaredField("deaths");
        deaths.setAccessible(true);
        deaths.setInt(board, NUMBER_OF_ALIENS_TO_DESTROY);
        board.animationCycle();
        Object state = field(board, "state");
        check(state instanceof VictoryState && !((GameState) state).isRunning(), "victory state");
        check(((VictoryState) state).message().equals(victory), "victory message");

        board = quietBoard();
        aliens(board).get(0).setY(GROUND - ALIEN_HEIGHT + 1);
        board.animationCycle();
        state = field(board, "state");
        check(state instanceof DefeatState && !((GameState) state).isRunning(), "invasion state");
        check(((DefeatState) state).message().equals(invaded), "invasion message");

        board = quietBoard();
        ((Player) field(board, "player")).setDying(true);
        Graphics2D scratch = blank().createGraphics();
        board.drawPlayer(scratch);
        scratch.dispose();
        state = field(board, "state");
        check(state instanceof DefeatState && ((DefeatState) state).message().equals(destroyed), "player destroyed");

        // The last transition wins when two causes occur in one cycle, as with the old flags.
        board = quietBoard();
        deaths.setInt(board, NUMBER_OF_ALIENS_TO_DESTROY);
        aliens(board).get(0).setY(GROUND - ALIEN_HEIGHT + 1);
        board.animationCycle();
        check(field(board, "state") instanceof DefeatState, "last transition wins");

        // 3. Rendering is delegated: only the playing state draws the world.
        board = quietBoard();
        Field shotField = Board.class.getDeclaredField("shot");
        shotField.setAccessible(true);
        shotField.set(board, new Shot(300, 300)); // a visible shot, so that drawShot() has something to draw
        BufferedImage playing = blank(), expected = blank();
        Graphics2D pg = playing.createGraphics(), eg = expected.createGraphics();
        pg.setColor(Color.green); eg.setColor(Color.green);
        new PlayingState().render(board, pg);
        eg.drawLine(0, GROUND, BOARD_WIDTH, GROUND);
        board.drawAliens(eg); board.drawPlayer(eg); board.drawShot(eg); board.drawBombing(eg);
        pg.dispose(); eg.dispose();
        check(!isBlank(playing), "playing draws the world");
        check(sameImage(playing, expected), "playing render equals the former inline drawing");
        for (GameState ended : new GameState[] {new VictoryState(victory), new DefeatState(invaded)}) {
            BufferedImage image = blank();
            Graphics2D g = image.createGraphics();
            ended.render(board, g);
            g.dispose();
            check(isBlank(image), "ended states draw nothing");
        }

        // The board's own paint() uses the current state: world while playing, only the background afterwards.
        board = quietBoard();
        BufferedImage painted = blank();
        Graphics2D painter = painted.createGraphics();
        board.paint(painter);
        check(painted.getRGB(10, GROUND) == Color.green.getRGB(), "paint shows the ground line while playing");
        board.setState(new VictoryState(victory));
        painted = blank();
        painter = painted.createGraphics();
        board.paint(painter);
        check(painted.getRGB(10, GROUND) == Color.black.getRGB(), "paint shows only the background after the end");

        // 4. The result screen is delegated to the Facade with the outcome that each state implies.
        GameResultFacade facade = new GameResultFacade();
        BufferedImage fromState = blank(), direct = blank();
        Graphics2D a = fromState.createGraphics(), b = direct.createGraphics();
        new VictoryState(victory).showResult(facade, a, board);
        new GameResultFacade().showResult(b, board, true, victory);
        a.dispose(); b.dispose();
        check(sameImage(fromState, direct), "victory shows the victory screen");

        fromState = blank(); direct = blank();
        a = fromState.createGraphics(); b = direct.createGraphics();
        new DefeatState(invaded).showResult(facade, a, board);
        new GameResultFacade().showResult(b, board, false, invaded);
        a.dispose(); b.dispose();
        check(sameImage(fromState, direct), "defeat shows the defeat screen");

        BufferedImage none = blank();
        Graphics2D n = none.createGraphics();
        new PlayingState().showResult(facade, n, board);
        n.dispose();
        check(isBlank(none), "no result while playing");

        // 5. Behavior that used to test 'ingame' now follows the state.
        board = quietBoard();
        board.setState(new DefeatState(invaded));
        Shot before = (Shot) field(board, "shot");
        board.fire();
        check(field(board, "shot") == before, "no firing after the end");

        // 6. The game loop follows the state: it stops by itself and then presents the result.
        LoopBoard loop = new LoopBoard();
        loop.real = true;
        ((Shot) field(loop, "shot")).die();
        for (Alien alien : aliens(loop)) { alien.getBomb().setDestroyed(false); alien.getBomb().setX(0); alien.getBomb().setY(10); }
        deaths.setInt(loop, NUMBER_OF_ALIENS_TO_DESTROY);
        loop.run();
        check(field(loop, "state") instanceof VictoryState, "loop ended in the victory state");
        check(!isBlank(loop.image), "loop presented the result");

        System.out.println("State assertions passed: " + checks);
    }
}
