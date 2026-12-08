# Stage 3 — State checkpoint

Baseline: Stage 3 Command checkpoint.

## Original problem
The game flow was kept in three fields of `Board`: `ingame`, `havewon` and `message`. Their meaning was spread over six places: `paint()` drew the world only `if (ingame)`, `run()` looped `while (ingame)`, `fire()` checked `ingame`, `animationCycle()` set the flags for victory and invasion, `drawPlayer()` (a drawing method) set them when the player was destroyed, and `gameOver()` passed `havewon` and `message` to the Facade. A new outcome would require changes in all of them.

## Refactoring
- State: `GameState`, with `isRunning()`, `render(Board, Graphics)` and `showResult(GameResultFacade, Graphics, Component)`.
- ConcreteStates: `PlayingState` (running, draws the world, shows no result), `VictoryState` and `DefeatState` (not running, draw nothing, show the victory or defeat screen through the Stage 2 Facade). Both end states carry the message to display.
- Context: `Board`, which holds one `volatile GameState state` and delegates `paint()`, `run()`, `fire()` and `gameOver()` to it. `ingame`, `havewon` and `message` were removed.
- Transitions are made by the context with `setState(...)`: all aliens destroyed gives `VictoryState`; the formation reaching the ground, or the player being destroyed, gives `DefeatState` with the matching message. The last transition wins, as the last write to the old flags did.

`GameResultFacade` and its signature are unchanged; the states are now its callers.

Modified production file: Board.java. Added: GameState.java, PlayingState.java, VictoryState.java, DefeatState.java.

## Known differences
- If two end conditions are recorded in the same frame by different threads (for example the player is destroyed while the aliens invade), the screen now shows the message of the last transition. The old code could show a defeat image with the victory text. Single-cause endings, and victory plus invasion in the same cycle, behave exactly as before.
- `gameOver()` called while the game is still running used to draw the victory screen; it now draws nothing. The game only calls it after the loop ends.

## Complexity
Nonblank production lines: 810 to 878. Board.java: 256 to 247. Production Java types: 19 to 23. Trade-off: four small types and some duplication between the two end states (two one-line methods) instead of a shared base class. Whole-game logic was not moved into the states; only the behavior that depended on the flags.

## Verification
`MovementRegression` and `ResultRegression` read or set the removed fields, so they were adapted to use the state objects; the assertion counts and the result-screen hashes are unchanged and their output is byte-for-byte identical to Stage 2. `BehaviorProbe` prints the same trace on Stage 2 and Stage 3. `StateRegression` adds 24 assertions. A live run of the real game loop with simulated keys ended in `VictoryState` with no uncaught exceptions. 14 deliberate faults were each caught by at least one test (`mutation-check.txt`). Interactive play on a real display was not tested.

Pattern reference: https://refactoring.guru/design-patterns/state
