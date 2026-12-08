import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;

/**
 * Prints a trace of game flow and input behavior. It uses only members that exist in both the
 * Stage 2 and Stage 3 code (reflection for the rest), so the same file can be compiled against
 * each version and the two printed traces compared line by line.
 */
public class BehaviorProbe implements Commons {
    private static class TestBoard extends Board {
        final BufferedImage image = new BufferedImage(BOARD_WIDTH, BOARD_HEIGTH, BufferedImage.TYPE_INT_ARGB);
        @Override public void run() { }
        @Override public Graphics getGraphics() { return image.createGraphics(); }
    }

    private static Object get(Object target, String name) throws Exception {
        Field f = Board.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
    private static void set(Object target, String name, Object value) throws Exception {
        Field f = Board.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }
    private static boolean hasField(String name) {
        try { Board.class.getDeclaredField(name); return true; } catch (NoSuchFieldException e) { return false; }
    }

    /** Game flow as (running, won, message), read from the Stage 2 flags or the Stage 3 state object. */
    private static String outcome(Board board) throws Exception {
        if (hasField("ingame")) {
            return get(board, "ingame") + "," + get(board, "havewon") + "," + get(board, "message");
        }
        Object state = get(board, "state");
        Method running = state.getClass().getDeclaredMethod("isRunning");
        running.setAccessible(true);
        boolean won = state.getClass().getSimpleName().equals("VictoryState");
        Object message = "";
        if (!state.getClass().getSimpleName().equals("PlayingState")) {
            Method m = state.getClass().getDeclaredMethod("message");
            m.setAccessible(true);
            message = m.invoke(state);
        }
        // The Stage 2 flags kept havewon == true and the default message while playing.
        boolean playing = (boolean) running.invoke(state);
        return playing + "," + (playing || won) + "," + (playing ? "Seu planeta nos pertence agora..." : message);
    }

    private static String hash(BufferedImage image) throws Exception {
        ByteBuffer bytes = ByteBuffer.allocate(image.getWidth() * image.getHeight() * 4);
        for (int y = 0; y < image.getHeight(); y++)
            for (int x = 0; x < image.getWidth(); x++) bytes.putInt(image.getRGB(x, y));
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes.array()));
    }

    /** A board whose shot is gone and whose bombs are parked, so no random event can occur. */
    private static TestBoard quietBoard() throws Exception {
        TestBoard board = new TestBoard();
        ((Shot) get(board, "shot")).die();
        for (Alien a : aliens(board)) {
            a.getBomb().setDestroyed(false);
            a.getBomb().setX(0);
            a.getBomb().setY(10);
        }
        return board;
    }
    @SuppressWarnings("unchecked")
    private static List<Alien> aliens(Board board) throws Exception { return (List<Alien>) get(board, "aliens"); }

    private static String screen(TestBoard board) throws Exception {
        board.gameOver();
        return hash(board.image);
    }

    private static void flow() throws Exception {
        TestBoard b = quietBoard();
        System.out.println("initial            " + outcome(b));

        b = quietBoard(); set(b, "deaths", 24); b.animationCycle();
        System.out.println("all aliens killed  " + outcome(b) + " screen=" + screen(b));

        b = quietBoard(); aliens(b).get(0).setY(GROUND - ALIEN_HEIGHT + 1); b.animationCycle();
        System.out.println("aliens invade      " + outcome(b) + " screen=" + screen(b));

        b = quietBoard(); set(b, "deaths", 24); aliens(b).get(0).setY(GROUND - ALIEN_HEIGHT + 1); b.animationCycle();
        System.out.println("kill + invade      " + outcome(b) + " screen=" + screen(b));

        b = quietBoard(); ((Player) get(b, "player")).setDying(true);
        Graphics2D g = new BufferedImage(BOARD_WIDTH, BOARD_HEIGTH, BufferedImage.TYPE_INT_ARGB).createGraphics();
        b.drawPlayer(g); g.dispose();
        System.out.println("player destroyed   " + outcome(b) + " screen=" + screen(b));

        b = quietBoard();
        BufferedImage playing = new BufferedImage(BOARD_WIDTH, BOARD_HEIGTH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pg = playing.createGraphics(); b.paint(pg);
        System.out.println("paint while playing " + hash(playing));
        set(b, "deaths", 24); b.animationCycle();
        BufferedImage ended = new BufferedImage(BOARD_WIDTH, BOARD_HEIGTH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D eg = ended.createGraphics(); b.paint(eg);
        System.out.println("paint after the end " + hash(ended));
    }

    private static KeyEvent key(Board board, int id, int code) {
        return new KeyEvent(board, id, 0L, 0, code, KeyEvent.CHAR_UNDEFINED);
    }
    private static void send(Board board, int id, int code) {
        for (KeyListener l : board.getKeyListeners()) {
            if (id == KeyEvent.KEY_PRESSED) l.keyPressed(key(board, id, code));
            else l.keyReleased(key(board, id, code));
        }
    }
    private static String player(Board board) throws Exception {
        Player p = (Player) get(board, "player");
        Shot s = (Shot) get(board, "shot");
        return "x=" + p.getX() + " shotVisible=" + s.isVisible() + " shotAt=" + s.getX() + "," + s.getY();
    }
    private static void step(Board board, String label, int id, int code) throws Exception {
        send(board, id, code);
        ((Player) get(board, "player")).act();
        System.out.println(String.format("%-28s %s", label, player(board)));
    }

    private static void input() throws Exception {
        TestBoard b = quietBoard();
        int P = KeyEvent.KEY_PRESSED, R = KeyEvent.KEY_RELEASED;
        step(b, "idle", P, KeyEvent.VK_UP);
        step(b, "press LEFT", P, KeyEvent.VK_LEFT);
        step(b, "press LEFT again (repeat)", P, KeyEvent.VK_LEFT);
        step(b, "act", P, KeyEvent.VK_UP);
        step(b, "release LEFT", R, KeyEvent.VK_LEFT);
        step(b, "act", P, KeyEvent.VK_UP);
        step(b, "press RIGHT", P, KeyEvent.VK_RIGHT);
        step(b, "press LEFT while RIGHT", P, KeyEvent.VK_LEFT);
        step(b, "release RIGHT", R, KeyEvent.VK_RIGHT);
        step(b, "act", P, KeyEvent.VK_UP);
        step(b, "press SPACE", P, KeyEvent.VK_SPACE);
        b.animationCycle();
        System.out.println(String.format("%-28s %s", "cycle (shot flies)", player(b)));
        step(b, "press SPACE while shot flies", P, KeyEvent.VK_SPACE);
        step(b, "release SPACE", R, KeyEvent.VK_SPACE);
        step(b, "press unrelated key A", P, KeyEvent.VK_A);
        for (int i = 0; i < 60; i++) b.animationCycle();
        System.out.println(String.format("%-28s %s", "60 cycles later", player(b)));
        step(b, "press SPACE (shot gone)", P, KeyEvent.VK_SPACE);
        // Keep the player at the left wall to check the clamp still applies.
        for (int i = 0; i < 200; i++) { send(b, P, KeyEvent.VK_LEFT); ((Player) get(b, "player")).act(); }
        System.out.println(String.format("%-28s %s", "200 x LEFT (wall)", player(b)));
        for (int i = 0; i < 400; i++) { send(b, P, KeyEvent.VK_RIGHT); ((Player) get(b, "player")).act(); }
        System.out.println(String.format("%-28s %s", "400 x RIGHT (wall)", player(b)));

        // After the game ends, movement still reacts but firing must not.
        b = quietBoard(); set(b, "deaths", 24); b.animationCycle();
        step(b, "ended: press SPACE", P, KeyEvent.VK_SPACE);
        step(b, "ended: press LEFT", P, KeyEvent.VK_LEFT);

        // gameInit() replaces the player; keys must control the new one.
        b = quietBoard();
        Object before = get(b, "player");
        b.gameInit();
        System.out.println("gameInit replaces player   " + (before != get(b, "player")));
        step(b, "after gameInit: press LEFT", P, KeyEvent.VK_LEFT);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("== game flow");
        flow();
        System.out.println("== input");
        input();
    }
}
