import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.swing.*;

/** Compare existing intro/help layouts and navigation on a graphical display. */
public class WindowRegression {
    private static int checks;
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }
    private static Component component(JFrame frame, String position) {
        Container pane = frame.getContentPane();
        return ((BorderLayout) pane.getLayout()).getLayoutComponent(position);
    }
    private static void label(JFrame frame, String position, String text, int size) {
        Component c = component(frame, position);
        check(c instanceof JLabel, "label " + position);
        JLabel label = (JLabel)c;
        check(label.getText().equals(text), "label text " + position);
        check(label.getHorizontalAlignment() == SwingConstants.CENTER, "alignment");
        check(label.getFont().getName().equals("Helvetica"), "font name");
        check(label.getFont().getStyle() == Font.BOLD, "font style");
        check(label.getFont().getSize() == size, "font size");
    }
    private static void frame(JFrame f, String title, int width, int height, int closeOp) {
        check(f.isVisible(), "visible " + title);
        check(f.getTitle().equals(title), "title");
        check(f.getWidth() == width && f.getHeight() == height, "size");
        check(!f.isResizable(), "resizability");
        check(f.getDefaultCloseOperation() == closeOp, "close operation");
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        check(f.getX() == (screen.width-width)/2 && f.getY() == (screen.height-height)/2, "centering");
    }
    private static void snapshot(JFrame f, String name) throws Exception {
        f.validate();
        Container p = f.getContentPane();
        BufferedImage image = new BufferedImage(p.getWidth(), p.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        p.printAll(g);
        g.dispose();
        ByteBuffer bytes = ByteBuffer.allocate(image.getWidth()*image.getHeight()*4);
        for (int y=0; y<image.getHeight(); y++) for (int x=0; x<image.getWidth(); x++) bytes.putInt(image.getRGB(x,y));
        System.out.println(name + " SHA-256: " + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes.array())));
    }
    private static JButton button(Component c, String title) {
        check(c instanceof JButton, "button");
        JButton b = (JButton)c;
        check(b.getText().equals(title), "button label");
        check(b.getActionListeners().length == 1, "button listener");
        return b;
    }
    private static void help(SpaceInvaders app, JButton help) throws Exception {
        help.doClick(0);
        JFrame f = app.frame3;
        frame(f,"Ajuda",250,290,JFrame.EXIT_ON_CLOSE);
        label(f,BorderLayout.PAGE_START,"<html><br>Ajuda</html>",20);
        label(f,BorderLayout.CENTER,"<html>Controles: <br><br>Movimento \u00e0 Esquerda: <br>Seta Esquerda do teclado<br><br>Movimento \u00e0 Direita: <br>Seta Direita do teclado<br><br>Atirar: <br>Barra de espa\u00e7o</html> ",12);
        JButton close = button(component(f,BorderLayout.PAGE_END),"Fechar");
        snapshot(f,"Help");
        close.doClick(0);
        check(!f.isVisible() && !f.isDisplayable(),"help close");
        check(app.frame2.isVisible(),"intro remains visible");
    }
    private static void run() throws Exception {
        SpaceInvaders app = new SpaceInvaders();
        try {
            JFrame f = app.frame2;
            frame(f,"Space Invaders",500,500,JFrame.HIDE_ON_CLOSE);
            label(f,BorderLayout.PAGE_START,"<html><br><br>Space Invaders <br> Java Version</html>",20);
            label(f,BorderLayout.CENTER,"<html>Ajude-nos, capit\u00e3o impressionante!!<br>Os alien\u00edgenas est\u00e3o tentando invadir nosso planeta.<br><br><br>Sua miss\u00e3o:<br><br>Matar todos os alien\u00edgenas invasores antes que eles consigam invadir o planeta Terra.<br>E, de prefer\u00eancia, n\u00e3o morra durante a batalha!<br><br><br>BOA SORTE!!!</html>",12);
            Component footer = component(f,BorderLayout.PAGE_END);
            check(footer instanceof JPanel,"intro footer");
            JPanel panel = (JPanel)footer;
            check(panel.getComponentCount()==2,"footer count");
            JButton help = button(panel.getComponent(0),"Ajuda");
            JButton start = button(panel.getComponent(1),"Iniciar Miss\u00e3o");
            snapshot(f,"Intro");
            help(app,help);
            help(app,help);
            start.doClick(0);
            frame(app.frame,"Space Invaders",Commons.BOARD_WIDTH,Commons.BOARD_HEIGTH,JFrame.EXIT_ON_CLOSE);
            check(!app.frame2.isVisible() && !app.frame3.isVisible(),"intro/help close when starting");
            check(app.frame.getContentPane().getComponent(0) instanceof Board,"game board opens");
            System.out.println("Window assertions passed: " + checks);
        } finally {
            app.frame.dispose(); app.frame2.dispose(); app.frame3.dispose(); app.dispose();
        }
    }
    public static void main(String[] args) {
        try {
            SwingUtilities.invokeAndWait(() -> {
                try { run(); } catch(Exception e) { throw new RuntimeException(e); }
            });
            System.exit(0); // Board owns a game-loop thread.
        } catch(Throwable e) {
            e.printStackTrace(); System.exit(1);
        }
    }
}
