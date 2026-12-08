/** Sets the player's horizontal speed. A speed of 0 stops the player. */
class MoveCommand implements Command {
    private final Player player;
    private final int speed;

    MoveCommand(Player player, int speed) {
        this.player = player;
        this.speed = speed;
    }

    @Override
    public void execute() {
        player.setSpeed(speed);
    }
}
