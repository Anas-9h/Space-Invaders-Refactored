/** A game action wrapped as an object, so the input code does not need to know who performs it. */
interface Command {
    void execute();
}
