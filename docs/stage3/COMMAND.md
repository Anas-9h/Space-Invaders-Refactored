# Stage 3 — Command checkpoint

Baseline: Stage 2 (Prototype, Builder, Composite, Facade).

## Original problem
Keyboard handling was split between two classes. `Board.TAdapter` decided what each key does and also contained the firing rule. `Player.keyPressed(KeyEvent)` and `Player.keyReleased(KeyEvent)` mapped arrow keys to speed values, so a game entity depended on AWT input events. Changing or adding a key required editing both classes.

## Refactoring
- Command: `Command`, with `execute()`.
- ConcreteCommands: `MoveCommand(Player, speed)` sets the player's speed (0 stops the player); `FireCommand(Board)` asks the board to fire.
- Receivers: `Player.setSpeed(int)` and `Board.fire()`. `fire()` keeps the original rules: only while the game is running and only one shot in flight.
- Invoker: `InputHandler`, a `KeyAdapter` holding one map of commands for key presses and one for releases. It does not know what the commands do.
- Client: `Board`. `bindKeys()` creates the commands and registers them: LEFT and RIGHT on press, both released to stop, SPACE to fire.

`Board.gameInit()` is called twice at start-up and creates a new `Player` each time. The movement commands hold a `Player`, so `bindKeys()` runs at the end of `gameInit()` and replaces the bindings. A test covers this.

Modified production files: Board.java, Player.java (the two `KeyEvent` methods were replaced by `SPEED` and `setSpeed`). Added: Command.java, MoveCommand.java, FireCommand.java, InputHandler.java.

## Complexity
Nonblank production lines: 759 to 810. Board.java: 253 to 256. Player.java: 47 to 33. Production Java types: 15 to 19. Trade-off: four small types in exchange for removing key handling from `Player` and the inner class from `Board`. Undo, macros and key rebinding at run time were not added because the game does not need them.

## Verification
The five Stage 2 suites, unmodified, pass on this checkpoint with output byte-for-byte identical to Stage 2 (392, 14, 526, 7 and 15 assertions). `BehaviorProbe` (23 scripted input steps) prints the same trace on Stage 2 and on this code. `CommandRegression` adds 17 assertions on the final code.

Pattern reference: https://refactoring.guru/design-patterns/command
