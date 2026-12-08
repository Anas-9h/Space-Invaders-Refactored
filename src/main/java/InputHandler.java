import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;

/** Invoker: turns key events into commands without knowing what the commands do. */
class InputHandler extends KeyAdapter {
    private final Map<Integer, Command> onPress = new HashMap<>();
    private final Map<Integer, Command> onRelease = new HashMap<>();

    /** Binding a key again replaces its previous commands. A null command leaves that event unbound. */
    void bind(int keyCode, Command pressed, Command released) {
        store(onPress, keyCode, pressed);
        store(onRelease, keyCode, released);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        run(onPress.get(e.getKeyCode()));
    }

    @Override
    public void keyReleased(KeyEvent e) {
        run(onRelease.get(e.getKeyCode()));
    }

    private static void store(Map<Integer, Command> bindings, int keyCode, Command command) {
        if (command == null) {
            bindings.remove(keyCode);
        } else {
            bindings.put(keyCode, command);
        }
    }

    private static void run(Command command) {
        if (command != null) {
            command.execute();
        }
    }
}
