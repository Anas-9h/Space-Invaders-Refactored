# Stage 1.2 — Builder checkpoint

## Problem and implementation

In the original SpaceInvaders constructor and HelpButton.actionPerformed(), the intro and Help windows separately create centered labels, set Helvetica bold fonts (12 for message and 20 for heading), place the labels and footer in BorderLayout, set dimensions, center and disable resizing. The two windows differ in their content, footer components, size and close behavior.

WindowBuilder is a small concrete builder that assembles an existing JFrame step by step: message(), heading(), footer(), then build(width, height). Its private label() method centralizes label construction and formatting. The existing client remains responsible for the content, button listeners, Help close policy and displaying the resulting frame. No Director, interface, new theme, or widget hierarchy is introduced; the existing frames and event handlers are retained. The game window and all gameplay code remain unchanged from the Prototype checkpoint. The intro's setResizable(false) call now occurs before display; final content rendering and frame properties match the original in testing.

The Builder adds one production type (31 nonblank lines), while SpaceInvaders.java drops from 115 to 100 nonblank lines. Total production nonblank lines increase from 696 to 712 compared with Prototype alone (2.3%). The benefit is shared construction and formatting rather than a net reduction in lines. A single helper method would be shorter for exactly two windows, but would not demonstrate staged Builder construction.

## Verification (OpenJDK 21, Xvfb 1280x1024)

- Original, Prototype-only, and Prototype+Builder compile and pass 392 formation and 80 window assertions each. Their formation and window logs are byte-for-byte identical.
- Prototype-only and final versions additionally pass 14 prototype-specific assertions (486 checks total per refactored version).
- WindowRegression checks both frame titles, sizes, centering, resizability, close policies, exact Portuguese text, label alignment/fonts, footer button order, listeners, Help open/close/reopen, and Start opening the Board and closing intro/help. The content-pane rendering hashes match for the intro and both Help openings.
- No full interactive game playthrough, victory/defeat scenario, OS-native frame decoration, or performance benchmark was performed. Existing unchecked compiler warnings remain. Pre-existing UI lifecycle behavior beyond tested navigation was not refactored.

Sources: https://github.com/tatilattanzi/java-space-invaders (supplied original commit cf4307cb684eafd4733358baea41dc012f5c39c4); https://refactoring.guru/design-patterns/builder.
