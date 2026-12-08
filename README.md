# Space Invaders
A simple Java 2D game clone.


# The game
Space Invaders is an arcade video game designed by Tomohiro Nishikado. It was first released in 1978. The player controls a cannon. He is about to save the Earth from invasion of evil space 
invaders.


# Controls
Go Left: Left Arrowkey;

Go Right: Right Arrowkey;

Shot: Spacebar;



# Have fun! ;)


# Game Screens

![Initial Screen](https://raw.githubusercontent.com/tatilattanzi/space-invaders/master/screens/space-invaders-initial-screen.png)

![Game Screen](https://raw.githubusercontent.com/tatilattanzi/space-invaders/master/screens/space-invaders-game-screen.png)

![GameOver](https://raw.githubusercontent.com/tatilattanzi/space-invaders/master/screens/space-invaders-gameover-screen.png)

![Won](https://raw.githubusercontent.com/tatilattanzi/space-invaders/master/screens/space-invaders-won-screen.png)

---

## CCSW 413 — Stage 1 — Prototype and Builder

Repository: https://github.com/Anas-9h/Space-Invaders-Refactored

Upstream: https://github.com/tatilattanzi/java-space-invaders

Original commit (from the provided ZIP): `cf4307cb684eafd4733358baea41dc012f5c39c4`.
Original README and assets retained. No explicit upstream license was present in the supplied archive. Confirm permission to publish derivative code before uploading publicly.

Both creational patterns are implemented. See `docs/PROTOTYPE.md` and `docs/BUILDER.md` for the designs, limitations and tests. Final UML diagrams (PNG and editable SVG) are in `docs/uml/`. Stages 1 to 3 are complete.

### Compile and run (PowerShell, JDK 21)

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding ISO-8859-1 -d out (Get-ChildItem src/main/java -Filter *.java).FullName
Copy-Item src/main/java/img -Destination out -Recurse -Force
java -cp out SpaceInvaders
```

### Run tests (PowerShell)

```powershell
javac -cp out -d out tests/FormationRegression.java tests/PrototypeRegression.java tests/WindowRegression.java
java -Djava.awt.headless=true -cp out FormationRegression
java -Djava.awt.headless=true -cp out PrototypeRegression
java -cp out WindowRegression
```

Expected: 392 formation assertions, 14 prototype-specific assertions and 80 window assertions. WindowRegression requires a graphical desktop; on Linux CI use xvfb-run. The test runner stops the real-time loop for deterministic checks. Original source files containing Portuguese text retain their ISO-8859-1 encoding.


## CCSW 413 — Stage 2 — Composite

`FormationMember` defines three operations for individual aliens and groups. `Alien` implements the leaf behavior; `AlienFormation` delegates to its members. `Board` uses the composite for descent, horizontal movement and ground-invasion detection. The existing alien list remains available for collision detection and bombing; the composite references that same list rather than copying it.

The Stage 1 Prototype and Builder behavior is preserved. See `docs/stage2/COMPOSITE.md` for the design and verification. Final diagrams are in `docs/stage2/uml/`.

Additional tests after compiling (PowerShell):

```powershell
javac -cp out -d out tests/MovementRegression.java tests/CompositeRegression.java
java -Djava.awt.headless=true -cp out MovementRegression
java -Djava.awt.headless=true -cp out CompositeRegression
```

## CCSW 413 — Stage 2 — Facade

`GameResultFacade` encapsulates end-screen rendering and coordinates `GameOver`, `Won` and AWT drawing operations. `Board` delegates presentation to the facade and retains the existing game rules and public methods. Prototype, Builder and Composite are preserved. See `docs/stage2/FACADE.md`. Stage 2 UML diagrams are finalized in `docs/stage2/uml/`; Stage 3 is documented below.

Additional regression test (PowerShell, after compiling):

```powershell
javac -cp out -d out tests/ResultRegression.java
java -Djava.awt.headless=true -cp out ResultRegression
```

Expected: 15 result assertions; all 1,034 assertions across six suites pass on the Stage 2 code. WindowRegression requires a graphical desktop.

## CCSW 413 — Stage 3 — Command and State

Input handling now uses **Command** (`Command`, `MoveCommand`, `FireCommand`, `InputHandler`; the key methods of `Player` and the `TAdapter` inner class were removed). The game flow now uses **State** (`GameState`, `PlayingState`, `VictoryState`, `DefeatState`; the `ingame`, `havewon` and `message` fields of `Board` were removed). Earlier patterns are preserved. See `docs/stage3/COMMAND.md` and `docs/stage3/STATE.md`; diagrams are in `docs/stage3/uml/`.

```
javac -encoding ISO-8859-1 -d out src/main/java/*.java
cp -r src/main/java/img out/
javac -encoding ISO-8859-1 -cp out -d out tests/*.java
for t in FormationRegression PrototypeRegression MovementRegression CompositeRegression ResultRegression StateRegression CommandRegression; do java -Djava.awt.headless=true -cp out $t; done
java -cp out WindowRegression
java -Djava.awt.headless=true -cp out BehaviorProbe
```

Expected: 24 state and 17 command assertions in addition to the earlier suites (1,075 in total with WindowRegression). `BehaviorProbe` prints a trace of game flow and key handling; it compiles against both the Stage 2 and the Stage 3 code and prints identical output (`docs/stage3/behavior-probe-*.txt`).
