import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.HexFormat;

/** Exercises the public Board result-rendering methods on both versions. */
public class ResultRegression implements Commons {
    private static int checks;
    private static class TestBoard extends Board {
        private final BufferedImage image = new BufferedImage(BOARD_WIDTH, BOARD_HEIGTH, BufferedImage.TYPE_INT_ARGB);
        @Override public void run() { }
        @Override public Graphics getGraphics() { return image.createGraphics(); }
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }
    private static void set(Board board, String name, Object value) throws Exception {
        Field f = Board.class.getDeclaredField(name);
        f.setAccessible(true); f.set(board, value);
    }
    private static String hash(BufferedImage image) throws Exception {
        ByteBuffer bytes = ByteBuffer.allocate(image.getWidth()*image.getHeight()*4);
        for (int y=0;y<image.getHeight();y++)
            for (int x=0;x<image.getWidth();x++) bytes.putInt(image.getRGB(x,y));
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes.array()));
    }
    public static void main(String[] args) throws Exception {
        TestBoard board = new TestBoard();
        String[] messages = {"Parab\u00e9ns! Voc\u00ea salvou a gal\u00e1xia!", "Seu planeta nos pertence agora...", "Aliens est\u00e3o invadindo a gal\u00e1xia!"};
        String[] hashes = new String[3];
        for (int i=0;i<3;i++) {
            set(board,"havewon",i==0); set(board,"message",messages[i]);
            board.gameOver();
            check(board.image.getRGB(50, BOARD_WIDTH/2-30)==Color.WHITE.getRGB(),"border");
            check(board.image.getRGB(51, BOARD_WIDTH/2-29)==new Color(0,32,48).getRGB(),"message background");
            check((board.image.getRGB(0,0) >>> 24)==255,"opaque screen");
            hashes[i]=hash(board.image);
            board.gameOver(); check(hashes[i].equals(hash(board.image)),"repeat result");
            System.out.println("Result "+i+" SHA-256: "+hashes[i]);
        }
        check(!hashes[0].equals(hashes[1]),"win and loss differ");
        check(!hashes[1].equals(hashes[2]),"loss messages differ");
        BufferedImage actual = new BufferedImage(BOARD_WIDTH,BOARD_HEIGTH,BufferedImage.TYPE_INT_ARGB);
        BufferedImage expected = new BufferedImage(BOARD_WIDTH,BOARD_HEIGTH,BufferedImage.TYPE_INT_ARGB);
        Graphics2D ga=actual.createGraphics(), ge=expected.createGraphics();
        board.drawGameEnd(ga); ge.drawImage(new GameOver().getImage(),0,0,board); ga.dispose(); ge.dispose();
        check(hash(actual).equals(hash(expected)),"legacy drawGameEnd unchanged");
        System.out.println("Legacy screen SHA-256: "+hash(actual));
        System.out.println("Result assertions passed: "+checks);
    }
}
