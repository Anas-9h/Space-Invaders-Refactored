import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.lang.reflect.Field;

/** Checks the Command pattern: key events are routed through command objects to their receivers. */
public class CommandRegression implements Commons {
    private static int checks;
    private static class TestBoard extends Board {
        @Override public void run() { }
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
    private static KeyEvent event(Board source, int id, int code) {
        return new KeyEvent(source, id, 0L, 0, code, KeyEvent.CHAR_UNDEFINED);
    }
    private static void press(InputHandler input, Board source, int code) { input.keyPressed(event(source, KeyEvent.KEY_PRESSED, code)); }
    private static void release(InputHandler input, Board source, int code) { input.keyReleased(event(source, KeyEvent.KEY_RELEASED, code)); }

    public static void main(String[] args) throws Exception {
        Board board = new TestBoard();
        InputHandler input = (InputHandler) field(board, "input");
        Player player = (Player) field(board, "player");

        // 1. The board registers the invoker; Player no longer depends on AWT key events.
        boolean registered = false;
        for (KeyListener l : board.getKeyListeners()) registered |= l == input;
        check(registered, "invoker registered as key listener");
        boolean keyEventFree = true;
        for (java.lang.reflect.Method m : Player.class.getDeclaredMethods())
            for (Class<?> p : m.getParameterTypes()) keyEventFree &= p != KeyEvent.class;
        check(keyEventFree, "Player has no KeyEvent parameter");

        // 2. Movement commands act on the Player.
        int x = player.getX();
        press(input, board, KeyEvent.VK_LEFT);
        player.act();
        check(player.getX() == x - Player.SPEED, "LEFT moves left");
        release(input, board, KeyEvent.VK_LEFT);
        player.act();
        check(player.getX() == x - Player.SPEED, "release stops");
        press(input, board, KeyEvent.VK_RIGHT);
        player.act();
        check(player.getX() == x, "RIGHT moves right");
        release(input, board, KeyEvent.VK_RIGHT);
        press(input, board, KeyEvent.VK_UP);
        release(input, board, KeyEvent.VK_UP);
        player.act();
        check(player.getX() == x, "unbound keys do nothing");

        // 3. The fire command acts on the Board and respects its rules.
        Shot spent = (Shot) field(board, "shot");
        spent.die();
        press(input, board, KeyEvent.VK_SPACE);
        Shot fired = (Shot) field(board, "shot");
        check(fired != spent && fired.isVisible(), "SPACE creates a shot");
        check(fired.getX() == player.getX() + 6 && fired.getY() == player.getY() - 1, "shot starts at the player");
        press(input, board, KeyEvent.VK_SPACE);
        check(field(board, "shot") == fired, "only one shot in flight");
        release(input, board, KeyEvent.VK_SPACE);
        fired.die();
        board.setState(new DefeatState("end"));
        press(input, board, KeyEvent.VK_SPACE);
        check(field(board, "shot") == fired, "no firing when the game has ended");

        // 4. Commands can be executed directly and through any invoker binding.
        Board other = new TestBoard();
        Player otherPlayer = (Player) field(other, "player");
        new MoveCommand(otherPlayer, 2).execute();
        int start = otherPlayer.getX();
        otherPlayer.act();
        check(otherPlayer.getX() == start + 2, "MoveCommand without an invoker");
        InputHandler custom = new InputHandler();
        Command[] counter = new Command[1];
        int[] runs = {0};
        counter[0] = () -> runs[0]++;
        custom.bind(KeyEvent.VK_A, counter[0], null);
        press(custom, other, KeyEvent.VK_A);
        release(custom, other, KeyEvent.VK_A);
        check(runs[0] == 1, "bound press runs once, null release is ignored");
        custom.bind(KeyEvent.VK_A, null, counter[0]);
        press(custom, other, KeyEvent.VK_A);
        check(runs[0] == 1, "rebinding replaces the old press command");
        release(custom, other, KeyEvent.VK_A);
        check(runs[0] == 2, "rebinding adds the new release command");

        // 5. gameInit() creates a new Player, so the bindings must follow it.
        board = new TestBoard();
        input = (InputHandler) field(board, "input");
        Player old = (Player) field(board, "player");
        board.gameInit();
        Player current = (Player) field(board, "player");
        check(current != old, "gameInit replaces the player");
        int before = current.getX(), oldBefore = old.getX();
        press(input, board, KeyEvent.VK_LEFT);
        current.act();
        old.act();
        check(current.getX() == before - Player.SPEED, "keys control the new player");
        check(old.getX() == oldBefore, "the replaced player is no longer controlled");

        System.out.println("Command assertions passed: " + checks);
    }
}
