# Stage 1 final verification

Baseline: supplied tatilattanzi/java-space-invaders ZIP, commit cf4307cb684eafd4733358baea41dc012f5c39c4.

Prototype changes: Board.java, Alien.java, Bomb.java, Sprite.java.
Builder changes: SpaceInvaders.java; new WindowBuilder.java.
No other production source changes. Four scoped class diagrams are provided in uml/ as PNG and editable SVG files (multiplicity labels omitted).

Original and final independently compiled on OpenJDK 21 with ISO-8859-1 source encoding. Both passed 392 formation assertions and 80 window assertions; their logs matched byte-for-byte. The final version passed 14 additional Prototype assertions (486 total). Window tests used Xvfb at 1280x1024. Full gameplay, victory/defeat and runtime performance were not benchmarked. Existing unchecked warnings remain.

No explicit upstream license was included. Confirm permission for public redistribution before publishing. Submission repository: https://github.com/Anas-9h/Space-Invaders-Refactored. Structural and behavioral stages are not included.
