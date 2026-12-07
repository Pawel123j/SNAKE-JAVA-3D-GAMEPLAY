# Screenshots

These images are real frames from the running game, captured by
`src/test/java/com/pawel/snake3d/ScreenshotTest.java`:

| File | What the test checks before saving |
|---|---|
| `01-menu.png` | state `READY` |
| `02-gameplay.png` | state `RUNNING`, centre message card hidden |
| `03-pauza.png` | state `PAUSED` |
| `04-tryb-planszy.png` | board mode `OBSTACLES` |
| `05-koniec-gry.png` | state `GAME_OVER` (classic board, snake hit a wall) |

Each shot composes a snapshot of the 3D `SubScene` with a snapshot of the 2D
HUD, because `Scene.snapshot()` alone leaves the 3D world empty. The test
refuses to save if `ConditionalFeature.SCENE3D` is unavailable or the 3D frame
is a near-uniform colour.

## Regenerating

Linux without a GPU (what produced the committed images, Mesa llvmpipe):

```bash
LIBGL_ALWAYS_SOFTWARE=1 xvfb-run -a -s "-screen 0 1600x1000x24 +extension GLX" \
  mvn -B test -Dtest=ScreenshotTest -Dsnake.screenshots=true \
  -Dsnake.screenshots.dir=docs/screenshots -DfailIfNoTests=false \
  -Dprism.order=es2 -DargLine=-Dprism.forceGPU=true
```

On a desktop with a GPU, drop `LIBGL_ALWAYS_SOFTWARE`, `xvfb-run` and
`-DargLine=...`, but keep `-Dprism.order=es2` (or `d3d` on Windows): the
project-wide default `sw` pipeline cannot render 3D.

Game data for the run goes to a temporary directory unless `snake.dataDir` is
set, so saved settings or scores do not change the images. The snake moves on
its own, so positions differ slightly between runs.
