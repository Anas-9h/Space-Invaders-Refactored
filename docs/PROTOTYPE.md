# Stage 1.1 — Prototype checkpoint

## Problem and refactoring

`Board.gameInit()` originally creates a separate ImageIcon, constructs 24 Alien instances (each constructing an ImageIcon and a Bomb), and replaces each alien's image with the board's image. Every Bomb constructor also constructs an ImageIcon. Thus formation setup executes 49 ImageIcon constructors (excluding player and shot), with 24 alien and 24 bomb objects.

The new implementation creates one initialized Alien prototype and calls `copyAt(x, y)` 24 times. Alien's private copy constructor calls the protected Sprite copy constructor and creates an independent Bomb through its copy constructor. `copyAt` moves the copy and its bomb by the same offset. Image references are shared, but all mutable entity state belongs to independent objects. The game changes an image by assigning a new reference (not by modifying shared pixels). The template is local to gameInit and is never put in the formation.

This is concrete Prototype via copy constructors, not Java Object.clone, an enum, or a factory hierarchy. No new production Java types are needed. The trade-off is 21 additional nonblank production lines and one temporary alien/bomb pair. The formation now executes only two ImageIcon constructors. These are source-level counts, not a measured disk-read or performance improvement; Swing/AWT may cache images even in the original. A simpler image cache could also reduce initialization work, but would not demonstrate Prototype.

## Scope and evidence

- Only Alien.java, Bomb.java, Sprite.java and Board.java changed in production.
- FormationRegression ran on the original and refactored source; 392 checks each and byte-identical logs, including initial, modified and reset rendering hashes.
- PrototypeRegression ran on the refactored source: 14 checks, including resource sharing, independent state and copying a modified alien with a relocated bomb.
- GUI launch smoke: virtual display, no startup exception during a three-second run; full interactive gameplay and victory/defeat paths were not tested.
- The upstream unchecked warnings and game-loop concurrency behavior were not altered.
- Builder, structural and behavioral patterns are not part of this checkpoint.

Sources: original repository https://github.com/tatilattanzi/java-space-invaders (commit cf4307cb684eafd4733358baea41dc012f5c39c4); Prototype pattern https://refactoring.guru/design-patterns/prototype.
