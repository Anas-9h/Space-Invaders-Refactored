# Facade — Stage 2 checkpoint

## Intent (CCSW 413 Chapter 3, Facade)
Provide a unified, higher-level interface to a subsystem and shield the client from its implementation components.

## Original problem
`Board.gameOver()` both handled end-screen presentation and coordinated `GameOver`, `Won`, graphics operations, font metrics, and the message overlay. `Board.drawGameEnd()` also directly accessed the defeat image.

## Refactored design
`Board` keeps one `GameResultFacade` field. `gameOver()` delegates to `showResult(Graphics, Component, boolean, String)`; the existing public `drawGameEnd(Graphics)` method delegates to the facade's corresponding method. The facade initializes the original `GameOver` and `Won` objects, selects the correct image and renders the original message overlay. Both result classes remain unchanged. Gameplay and the determination of victory/defeat remain with Board.

Pattern participants: Board (client); GameResultFacade (facade); GameOver, Won and Java AWT graphics services (subsystem). There is a navigable association from Board to GameResultFacade and from GameResultFacade to its two result objects. The facade uses Graphics, Component and FontMetrics. The result classes retain their existing Sprite inheritance. The facade implements Commons to access board dimensions.

## Consequences
The Board no longer directly references either result-screen implementation or their formatting details. One small class separates presentation from game control. Existing public methods remain callable. No new game modes, dependencies, or rule changes are introduced. Existing graphics-lifecycle behavior is intentionally preserved; this is not a rewrite of Swing painting. Both result images are still initialized as before; no caching or Flyweight behavior is introduced.

## Verification
JDK 21; the Composite checkpoint and Facade checkpoint were independently compiled and tested with identical outputs (see composite-before-facade-regression.txt and facade-regression.txt). 1,034 assertions passed on each. ResultRegression exercises victory, defeat and invasion messages, repeated rendering, and the existing drawGameEnd operation. Pixel hashes match for each of these outputs. Full real-time gameplay and concurrency are not exhaustively tested.
