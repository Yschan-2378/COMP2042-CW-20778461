# COMP2042 Snake Game (JavaFX)

**Author:** Chan Yi Shen  
**Student ID:** 20778461  
**Module:** COMP2042 Developing Maintainable Software  
**GitHub Repository:** https://github.com/Yschan-2378/COMP2042-CW-20778461

---

## 1. Compilation & Execution Instructions

### Prerequisites
- **JDK:** Java 21 (GraalVM JDK 21 or OpenJDK 21)
- **IDE:** IntelliJ IDEA (recommended) or any Maven-compatible IDE
- **Build Tool:** Included Maven Wrapper (`./mvnw` on macOS/Linux/Git Bash, `mvnw.cmd` on Windows)

### Running the Application
1. **Using IntelliJ IDEA:**
    - Open the project root directory as a Maven project and allow Maven to download dependencies.
    - Run `com.comp2042.Launcher` (`src/main/java/com/comp2042/Launcher.java`).
2. **Using the Command Line:**
   ```bash
   ./mvnw clean javafx:run
   ```

### Running Unit Tests
```bash
./mvnw clean test
```
All **28 JUnit 5 tests** run headlessly without opening the JavaFX window.

### Generating Javadoc
```bash
./mvnw javadoc:javadoc
```
Pre-generated API documentation is included in `Javadoc/index.html`.

---

## 2. Controls

| Key | Action |
| :--- | :--- |
| **Arrow Keys** (`↑` `↓` `←` `→`) | Start / Move / Resume Snake |
| **P** | Pause Game |
| **TAB** | Restart Current Round |
| **ESC** | Return to Main Menu |

---

## 3. Implemented and Working Properly

### Refactoring & Software Architecture
- **MVC Package Structure:** Reorganized the flat legacy codebase into `com.comp2042` (entry points), `com.comp2042.model` (game state and rules), `com.comp2042.view` (JavaFX canvas rendering and window management), and `com.comp2042.controller` (input handling and FXML binding).
- **Encapsulation & Defensive Copying:** Converted exposed mutable fields to `private` with controlled accessors and defensive `Point` / `ArrayList` copies in `Snake`, `Obstacle`, `Game`, `Coin`, and `PortalPair`.
- **Design Patterns:**
    - **Singleton (`HighScoreManager`):** Centralizes loading and persisting the all-time high score to `snake_highscore.txt`.
    - **Weighted Registry (`CoinSpawner`):** Replaces a hardcoded `if/else` chain (which had an unreachable duplicate branch bug) with an extensible registry using a `@FunctionalInterface` (`CoinCreator`), spawn weights, and obstacle predicates.
    - **Polymorphism (`Coin` Hierarchy):** Replaced `instanceof` scoring/effect chains with polymorphic `applyEffect(Game, Snake, Obstacle)` and `getSpeedModifier()` methods across `Coin` subclasses.
- **Type-Safe Enums & Code/Asset Cleanup:**
    - Introduced `Direction`, `Difficulty`, and `CoinType` enums to remove magic characters (`'U'`/`'D'`/`'L'`/`'R'`, `'E'`/`'N'`/`'H'`), collapse 4x duplicated movement logic in `Snake.move()`, and replace `instanceof` rendering branches in `GameView` with an `EnumMap<CoinType, CoinPalette>`.
    - Removed unused legacy code (`turnArray`, `turnDir()`, `clearTurns()`, and `scaleToFullscreen()` in `GameView`, `getBodyDir()` in `Snake`, and unused static fields/getters in `MainMenuController`), converted static key fields in `GameController` to an instance `Direction` field, fixed the `ViewManager.initializeMainMenu()` method name typo, and removed unreferenced legacy sprite/audio/font assets from `src/main/resources/resources/views/res/`.

### Gameplay Features & UI Enhancements
- **Main Menu Configuration:** Players can select **Difficulty** (`Easy` with wrap-around borders, `Normal`, `Hard` with faster tick rate), **Grid Size** (`Small 15x15`, `Medium 20x20`, `Large 30x30`), and **Power-Ups** (`On` / `Off`) before starting.
- **Power-Up Coins:** Standard apple (`+5`), `GoldCoin` (`+15`), `BlueCoin` (`+5`, temporary border wrapping), `RainbowCoin` (`+5`, temporary `+5.0` speed boost), `SilverCoin` (`+10`, spawns 3–5 obstacles away from the snake head and adjusts win threshold), and `PortalCoin` (`+10`, spawns linked portals).
- **Bidirectional Wormhole Portals (`PortalCoin` & `PortalPair`):** Spawns two linked portals on free tiles spaced at least `(width + height) / 2` Manhattan distance apart. Entering either portal teleports the snake's head to the exit portal while its body follows across both tiles.
- **Persistent High Score:** Displays the saved best score on the Main Menu and updates live on the gameplay HUD when beaten.
- **Redesigned UI & Responsive Layout:** Updated `MainMenu.fxml`, `styling.css`, and `GameView` with vector-rendered neon grid tiles, glowing coins/obstacles, sculpted snake graphics, an unobstructed bottom score bar (`VBox`), and responsive HUD font scaling across Small, Medium, and Large grids.

### Testing & Documentation
- **JUnit 5 Test Suite:** 28 passing unit tests covering `Snake`, `Direction`, `Game`, `Difficulty`, `Obstacle`, `CoinSpawner`, `HighScoreManager`, and `PortalPair` / `PortalCoin`.
- **Documentation:** Complete Javadocs across all source classes (0 Maven Javadoc warnings) exported to `Javadoc/`, plus an up-to-date UML class diagram with relationships and multiplicities in `Design.pdf`.

---

## 4. Implemented but Not Working Properly
- None. All gameplay mechanics, menu configurations, responsive grid layouts, and all 28 unit tests work as expected.

---

## 5. Features Not Implemented
- **Sound Effects / Background Audio:** Not implemented to avoid platform-specific JavaFX Media codec issues across different operating systems and keep the build lightweight.
- **Custom Key Bindings / Local Multiplayer:** Excluded to focus on clean single-player architecture, refactoring quality, and automated test coverage.

---

## 6. New Java Classes

| Class | Location | Purpose |
| :--- | :--- | :--- |
| `Launcher` | `src/main/java/com/comp2042/Launcher.java` | Non-`Application` entry point delegating to `Main.main(args)` so JavaFX launches cleanly under JDK 21 and Maven. |
| `HighScoreManager` | `src/main/java/com/comp2042/model/HighScoreManager.java` | Singleton managing reading and writing the persistent high score (`snake_highscore.txt`). |
| `CoinSpawner` | `src/main/java/com/comp2042/model/CoinSpawner.java` | Weighted registry spawner (`CoinCreator` + obstacle predicates) for creating standard and power-up coins without a hardcoded `if/else` chain. |
| `Direction` | `src/main/java/com/comp2042/model/Direction.java` | Enum storing movement deltas (`dx`, `dy`), head rotation angles, and `isOpposite()` validation. |
| `Difficulty` | `src/main/java/com/comp2042/model/Difficulty.java` | Enum storing speed and border-wrapping presets (`EASY`, `NORMAL`, `HARD`). |
| `CoinType` | `src/main/java/com/comp2042/model/CoinType.java` | Enum categorizing coin variants so `GameView` renders palettes via `EnumMap` without `instanceof`. |
| `PortalPair` | `src/main/java/com/comp2042/model/PortalPair.java` | Manages active wormhole portal coordinates, minimum Manhattan distance spawning, and bidirectional teleportation. |
| `PortalCoin` | `src/main/java/com/comp2042/model/PortalCoin.java` | `Coin` subclass worth 10 points that activates a `PortalPair` when eaten. |
| `CoinSpawnerTest` | `src/test/java/com/comp2042/model/CoinSpawnerTest.java` | JUnit 5 tests for weighted spawning, custom registration, obstacle fallback, and polymorphic coin effects. |
| `GameTest` | `src/test/java/com/comp2042/model/GameTest.java` | JUnit 5 tests for `Difficulty` presets, board multiplier, scoring, win-threshold restoration on reset, and overshoot handling. |
| `HighScoreManagerTest` | `src/test/java/com/comp2042/model/HighScoreManagerTest.java` | JUnit 5 tests for Singleton identity, boundary scores, file persistence, and corrupted-file fallback. |
| `ObstacleTest` | `src/test/java/com/comp2042/model/ObstacleTest.java` | JUnit 5 tests for safe obstacle spawning, defensive copying, and reset behavior. |
| `PortalTest` | `src/test/java/com/comp2042/model/PortalTest.java` | JUnit 5 tests for portal coin spawning, Manhattan distance constraints, bidirectional teleportation, and reset. |
| `SnakeTest` | `src/test/java/com/comp2042/model/SnakeTest.java` | JUnit 5 tests for `Direction` movement, opposite checks, wall/self/obstacle collisions, coin collection, border wrapping, and defensive copies. |

---

## 7. Modified Java Classes

| Class | Key Changes |
| :--- | :--- |
| `Main` | Moved to `com.comp2042`, updated `initializeMainMenu()` call, added explicit constructor and Javadoc. |
| `MainMenuController` | Connected FXML `RadioButton` toggles to `Difficulty`, board size, and power-up flags; displayed `HighScoreManager` best score; removed unused static dimension fields/getters; placed `#scoreLabel` below the canvas in a `VBox`. |
| `GameController` | Replaced static `KeyCode` fields with an instance `Direction`, integrated `CoinSpawner`, polymorphic coin effects, portal teleportation, high-score updates, removed legacy fullscreen key handlers, and cleared obstacles before respawning on `TAB` reset. |
| `Game` | Encapsulated state, switched constructor from `char` to `Difficulty`, integrated `PortalPair`, preserved `initialMaxScore` for `resetScore()`, updated `gameWon()` to `score >= maxScore`, and added Javadoc. |
| `Snake` | Encapsulated head/body with defensive copies, refactored `move(Direction)` to remove 4x duplicated switch branches, fixed wrap-before-obstacle collision ordering, removed dead `getBodyDir()`, and added `teleportTo(Point)`. |
| `Obstacle` | Encapsulated obstacle coordinates, added 3-tile head safety buffer during spawning, and returned defensive list copies. |
| `Coin`, `GoldCoin`, `BlueCoin`, `SilverCoin`, `RainbowCoin` | Refactored into a polymorphic hierarchy with `CoinType`, `applyEffect(Game, Snake, Obstacle)`, and `getSpeedModifier()`. |
| `GameView` | Replaced sprite images with JavaFX vector rendering, removed dead `turnArray`/`turnDir()`/`clearTurns()` and legacy `scaleToFullscreen()` code, replaced `instanceof` checks with `EnumMap<CoinType, CoinPalette>`, and added `applyResponsiveHudStyle()`. |
| `ViewManager` | Moved to `com.comp2042.view`, fixed `initializeMainMenu()` typo, updated FXML resource path, and added explicit constructor and Javadoc. |

---

## 8. Unexpected Problems & Solutions

1. **JavaFX Runtime Components Missing on JDK 21:** Running `Main` (which extends `javafx.application.Application`) directly caused module-path startup errors. Resolved by introducing `Launcher.java` as a separate entry point delegating to `Main.main(args)` and aligning `pom.xml`.
2. **HUD Overlap and Truncated Banners on Small Grids:** The original floating score label overlapped playable tiles near the bottom of the board, and the `GAME OVER` banner clipped on `15x15` grids. Resolved by placing `#scoreLabel` in a `VBox` beneath the canvas `StackPane` and adding `applyResponsiveHudStyle()` in `GameView` (removing hardcoded font overrides in `GameController`).
3. **Win Threshold Drift After `TAB` Reset:** Eating a `SilverCoin` reduced `maxScore` via `decMaxScore()`, and pressing `TAB` cleared obstacles without restoring `maxScore`. Resolved by storing `initialMaxScore` in `Game`, restoring it in `resetScore()`, and checking `score >= maxScore` in `gameWon()`.
4. **Intermittent Failures in `PortalTest`:** Random tile sampling occasionally failed to place `portalB` at the minimum Manhattan distance when `portalA` spawned near the board center. Resolved by updating `PortalPair.findFreeTile()` to track the farthest unoccupied `bestCandidate` across up to 500 attempts.
5. **Java Final-Field Initialization Order in `GameController`:** Initializing the `Timeline` lambda directly as a field referenced `final` fields (`game`, `gameView`, `obstacle`) before the constructor assigned them. Resolved by extracting `createAnimation()` and calling it at the end of the constructor.

---

## 9. SOLID Principles Mapping

| Principle | Application in Project |
| :--- | :--- |
| **Single Responsibility (SRP)** | Responsibilities are separated across MVC packages (`controller`, `model`, `view`), with dedicated classes for persistence (`HighScoreManager`), hazard placement (`Obstacle`), portal state (`PortalPair`), and weighted coin creation (`CoinSpawner`). |
| **Open/Closed (OCP)** | `CoinSpawner` uses a weighted registry (`register(weight, condition, CoinCreator)`) and `GameView` maps `CoinType` palettes via `EnumMap`, allowing new coin types to be added without modifying existing spawning or rendering logic. |
| **Liskov Substitution (LSP)** | All collectible subclasses (`GoldCoin`, `BlueCoin`, `SilverCoin`, `RainbowCoin`, `PortalCoin`) inherit from `Coin` and override `applyEffect(...)` / `getSpeedModifier()`, so `GameController` and `Snake` interact with any coin uniformly via the `Coin` base type. |
| **Interface Segregation (ISP)** | `CoinSpawner.CoinCreator` is a focused `@FunctionalInterface` defining a single `create(...)` method rather than forcing implementations to depend on unrelated spawner or game lifecycle methods. |
| **Dependency Inversion (DIP)** | `CoinSpawner` depends on the `CoinCreator` functional interface and `Predicate<Obstacle>` abstractions rather than hardcoding concrete coin constructors inside an `if/else` chain. |

---

## 10. Test Plan & Results Summary

All **28 JUnit 5 unit tests** execute cleanly via `./mvnw test` (`0 failures, 0 errors`):

| Test Suite | Tests | Verified Scenarios | Result |
| :--- | :---: | :--- | :---: |
| `CoinSpawnerTest` | 5 | Default weighted spawning, custom `CoinCreator` registration, obstacle-gated `SilverCoin` fallback, and polymorphic coin effects | **5 / 5 Passed** |
| `GameTest` | 5 | `Difficulty` presets, board multiplier, scoring, `maxScore` win-threshold restoration on `resetScore()`, and overshoot handling (`score >= maxScore`) | **5 / 5 Passed** |
| `HighScoreManagerTest` | 4 | Singleton identity, boundary scores, file persistence (`snake_highscore.txt`), and corrupted-file fallback | **4 / 4 Passed** |
| `ObstacleTest` | 2 | Safe obstacle spawning (3-tile head buffer, avoiding snake head, body, and active coin), defensive list copying, and `reset()` behavior | **2 / 2 Passed** |
| `PortalTest` | 4 | `PortalCoin` spawning, minimum Manhattan distance constraints, bidirectional teleportation (`PortalA` ↔ `PortalB`), and `reset()` cleanup | **4 / 4 Passed** |
| `SnakeTest` | 8 | `Direction` movement and `isOpposite()`, wall/self/obstacle collisions, `ateCoin()` detection, border wrapping, and defensive copies | **8 / 8 Passed** |