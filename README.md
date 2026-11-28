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

Both creational patterns are implemented. See `docs/PROTOTYPE.md` and `docs/BUILDER.md` for the designs, limitations and tests. Final UML diagrams (PNG and editable SVG) are in `docs/uml/`. Later stages are not implemented.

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
