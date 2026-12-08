/** Asks the board to fire the player's shot. */
class FireCommand implements Command {
    private final Board board;

    FireCommand(Board board) {
        this.board = board;
    }

    @Override
    public void execute() {
        board.fire();
    }
}
