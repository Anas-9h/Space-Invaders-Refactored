import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

/** Provides one entry point for drawing the result screen. */
class GameResultFacade implements Commons {
    private GameOver gameend;
    private Won vunnet;

    void showResult(Graphics g, Component owner, boolean havewon, String message) {
        gameend = new GameOver();
        vunnet = new Won();

        g.fillRect(0, 0, BOARD_WIDTH, BOARD_HEIGTH);
        if (havewon) {
            g.drawImage(vunnet.getImage(), 0, 0, owner);
        } else {
            drawGameEnd(g, owner);
        }
        g.setColor(new Color(0, 32, 48));
        g.fillRect(50, BOARD_WIDTH / 2 - 30, BOARD_WIDTH - 100, 50);
        g.setColor(Color.white);
        g.drawRect(50, BOARD_WIDTH / 2 - 30, BOARD_WIDTH - 100, 50);

        Font small = new Font("Helvetica", Font.BOLD, 14);
        FontMetrics metr = owner.getFontMetrics(small);
        g.setColor(Color.white);
        g.setFont(small);
        g.drawString(message, (BOARD_WIDTH - metr.stringWidth(message)) / 2,
                BOARD_WIDTH / 2);
    }

    void drawGameEnd(Graphics g, Component owner) {
        g.drawImage(gameend.getImage(), 0, 0, owner);
    }
}
