# Snake 3D Deluxe

Snake written in Java 21 and JavaFX 3D. It has three difficulty levels, three
board modes, buffered movement, combo scoring, generated sound, a leaderboard,
saved settings, pause/restart, and a win state when the arena is full.

## Run and verify

Requirements: JDK 21 and Maven 3.9 or newer.

```bash
./run.sh
mvn -B verify
```

`mvn verify` runs the JUnit logic and persistence tests and builds the
application JAR. `SmokeTest` can also exercise JavaFX startup under Xvfb:

```bash
xvfb-run -a mvn -B test -Dtest=SmokeTest -Dsnake.smoke.headless=true
```

The smoke test checks startup and game-loop behavior; it does not prove that a
renderer drew the 3D world. JavaFX must report `ConditionalFeature.SCENE3D` for
the screenshot test to accept an image as gameplay.

## Controls

| Key | Action |
|---|---|
| `WASD` / arrows | Steer |
| `Space` | Start or restart |
| `R` | Restart |
| `P` | Pause / resume |
| `1` / `2` / `3` | Difficulty |
| `B` | Cycle board mode |
| `M` | Toggle sound |

Choose a difficulty with `1`, `2`, or `3` while paused. The new speed takes
effect when you press `P` to resume.

Classic mode ends at a wall. Wrap mode connects opposite edges. Obstacles mode
adds fixed pylons. A regular food grows the snake and earns combo-scaled points;
the golden bonus adds points without growth.

## Screenshots

Frames captured from the running game by `ScreenshotTest` (JavaFX 3D through
the Prism ES2 pipeline on Mesa llvmpipe under Xvfb, 1280×820):

![Gameplay: the snake moving across the 3D arena](docs/screenshots/02-gameplay.png)

| Start | Pause | Obstacles board | Game over |
|---|---|---|---|
| ![Start screen](docs/screenshots/01-menu.png) | ![Paused](docs/screenshots/03-pauza.png) | ![Obstacles board](docs/screenshots/04-tryb-planszy.png) | ![Game over](docs/screenshots/05-koniec-gry.png) |

## Data and screenshots

By default, settings, high score, and leaderboard are stored in `~/.snake3d/`.
Set `-Dsnake.dataDir=/path/to/data` to use a separate directory.

The screenshot test drives the real JavaFX scene with key presses, checks the
game state before each shot (start, running, paused, obstacles board, game over)
and refuses to save an image when `SCENE3D` is missing or the 3D world is a
uniform background. To regenerate the images on Linux without a GPU:

```bash
LIBGL_ALWAYS_SOFTWARE=1 xvfb-run -a -s "-screen 0 1600x1000x24 +extension GLX" \
  mvn -B test -Dtest=ScreenshotTest -Dsnake.screenshots=true \
  -Dsnake.screenshots.dir=docs/screenshots -DfailIfNoTests=false \
  -Dprism.order=es2 -DargLine=-Dprism.forceGPU=true
```

`-Dprism.order=es2` matters: the project default is the `sw` pipeline, which
cannot draw 3D. The `screenshots` CI job runs the same command and uploads the
images as an Actions artifact. See
[docs/screenshots/README.md](docs/screenshots/README.md) for details.

## Current validation

On 2026-12-07 (Linux, JDK 21, Maven 3.9) `mvn -B verify` passed (53 tests, 3
skipped on-demand UI tests) and `ScreenshotTest` passed with the command above,
producing the images in `docs/screenshots/`. Rendering was software OpenGL
(Mesa llvmpipe); audio, Windows, macOS and hardware GPUs remain unverified.

## Project layout

- `SnakeGame` — game rules, movement, collisions, scoring, and win state.
- `Snake3DApp` — JavaFX scene, input, HUD, animation, and sound.
- `AtomicFiles`, `Settings`, `HighScoreStore`, `Leaderboard` — persistent data.
- `src/test/java` — JUnit logic, settings, persistence, smoke, and screenshot tests.
- `docs/ARCHITECTURE.md` — design and platform notes.

All rights reserved. © 2026 Paweł Jankowicz. No use, copying, modification or distribution without written permission. See [LICENSE](LICENSE).
