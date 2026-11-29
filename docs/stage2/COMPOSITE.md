# Stage 2 — Composite checkpoint

Baseline: Space-Invaders-Refactored-Stage1-GitHub.zip (Prototype and Builder).

## Original problem
Board.animationCycle() contains two nearly identical loops for descending the entire alien formation when it meets a horizontal boundary. It also individually tests each visible alien for ground invasion and moves each visible alien horizontally. Group movement belongs to a formation abstraction rather than to the main game loop.

## Refactoring
- Component: FormationMember, defining moveHorizontally(int), moveDown(int), and hasReachedGround(int).
- Leaf: Alien, which preserves its original act(int) and copyAt(int, int) methods and implements the common operations.
- Composite: AlienFormation, which delegates the same operations to its list of FormationMember objects and returns true from the ground query when any member returns true. The production group references Board's existing list of aliens; no duplicate alien objects or collection are introduced. Groups can also contain other groups, as tested, but production gameplay uses the existing flat formation.
- Client: Board. Boundary-detection order, horizontal direction, collision detection and bombing remain in Board. Ground detection is performed before horizontal movement, which does not change the Y coordinate or visibility. Invisible aliens continue to descend but do not move horizontally or trigger ground invasion, as in the baseline.

Modified production files: Board.java, Alien.java. Added: FormationMember.java, AlienFormation.java. Other production files unchanged.

## Complexity
Nonblank production lines: 712 to 748. Board.java: 288 to 275. Production Java types: 12 to 14. Trade-off: one small interface and one composite class, with an extra traversal of the formation for the separated movement and invasion queries in the no-invasion case. This is a structural improvement, not a performance optimization. No new gameplay features or dependencies.

## Verification
OpenJDK 21. Both baseline and checkpoint compiled. Each passed 392 formation, 14 Prototype, 80 window, and 526 new movement assertions (1,012 each). The shared test output logs are byte-for-byte identical. Seven additional Composite assertions passed on the checkpoint, covering nested groups, visibility rules, movement, ground queries and empty groups. Full interactive gameplay and concurrency behavior were not exhaustively tested. Existing unrelated compiler warnings remain. The subsequent Facade implementation is documented separately in FACADE.md; final UML diagrams are in uml/.

Pattern reference: https://refactoring.guru/design-patterns/composite
