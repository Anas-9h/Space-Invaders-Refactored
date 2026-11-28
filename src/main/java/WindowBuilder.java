import java.awt.*;
import javax.swing.*;

/** Assembles the game's introductory and help windows. */
class WindowBuilder {
    private final JFrame frame;

    WindowBuilder(JFrame frame) {
        this.frame = frame;
    }

    WindowBuilder message(String text) {
        return label(text, 12, BorderLayout.CENTER);
    }

    WindowBuilder heading(String text) {
        return label(text, 20, BorderLayout.PAGE_START);
    }

    private WindowBuilder label(String text, int size, String position) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Helvetica", Font.BOLD, size));
        frame.add(label, position);
        return this;
    }

    WindowBuilder footer(Component component) {
        frame.add(component, BorderLayout.PAGE_END);
        return this;
    }

    JFrame build(int width, int height) {
        frame.setSize(width, height);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        return frame;
    }
}
