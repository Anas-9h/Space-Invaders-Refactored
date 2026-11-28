import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.security.MessageDigest;
import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public class FormationRegression {
    private static int checks;
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }

    // Disable the real-time loop for a deterministic formation test.
    private static class TestBoard extends Board {
        @Override public void run() { }
    }

    private static List<?> aliens(Board board) throws Exception {
        Field field = Board.class.getDeclaredField("aliens");
        field.setAccessible(true);
        return (List<?>) field.get(board);
    }

    private static String hash(Board board, boolean bombs) throws Exception {
        BufferedImage image = new BufferedImage(640, 480, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        board.drawAliens(graphics);
        if (bombs) board.drawBombing(graphics);
        graphics.dispose();
        ByteBuffer data = ByteBuffer.allocate(640 * 480 * 4);
        for (int y = 0; y < 480; y++)
            for (int x = 0; x < 640; x++) data.putInt(image.getRGB(x, y));
        return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data.array()));
    }

    private static void verifyFormation(List<?> list) {
        check(list.size() == 24, "formation size");
        Set<Alien> distinctAliens = Collections.newSetFromMap(new IdentityHashMap<>());
        Set<Bomb> distinctBombs = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int i = 0; i < 24; i++) {
            Alien a = (Alien) list.get(i);
            Bomb b = a.getBomb();
            int x = 150 + 18 * (i % 6), y = 25 + 18 * (i / 6);
            check(distinctAliens.add(a), "unique alien");
            check(distinctBombs.add(b), "unique bomb");
            check(a.getX() == x && a.getY() == y, "alien position");
            check(b.getX() == x && b.getY() == y, "bomb position");
            check(a.isVisible() && !a.isDying(), "alien initial state");
            check(b.isVisible() && !b.isDying() && b.isDestroyed(), "bomb initial state");
            check(a.getImage().getWidth(null) > 0 && a.getImage().getHeight(null) > 0, "alien image");
            check(b.getImage().getWidth(null) > 0 && b.getImage().getHeight(null) > 0, "bomb image");
        }
    }

    public static void main(String[] args) throws Exception {
        Board board = new TestBoard();
        List<?> list = aliens(board);
        verifyFormation(list);
        System.out.println("Initial formation SHA-256: " + hash(board, false));
        Alien first = (Alien) list.get(0);
        Alien second = (Alien) list.get(1);
        first.act(3);
        first.setDying(true);
        first.getBomb().setDestroyed(false);
        first.getBomb().setX(180);
        first.getBomb().setY(90);
        check(second.getX() == 168 && second.getY() == 25, "independent position");
        check(!second.isDying() && second.isVisible(), "independent alien state");
        check(second.getBomb().isDestroyed() && second.getBomb().getX() == 168 && second.getBomb().getY() == 25, "independent bomb state");
        System.out.println("Modified formation SHA-256: " + hash(board, true));
        check(!first.isVisible(), "dying alien removed on drawing");
        check(second.isVisible(), "other alien remains visible");
        board.gameInit();
        verifyFormation(aliens(board));
        check(aliens(board).get(0) != first, "new game uses fresh aliens");
        System.out.println("Reset formation SHA-256: " + hash(board, false));
        System.out.println("Formation assertions passed: " + checks);
    }
}
