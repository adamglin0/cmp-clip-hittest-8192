# CMP clip hit-test 8192

YouTrack issue: https://youtrack.jetbrains.com/issue/CMP-11295

Minimal Compose Multiplatform reproduction of a hit-testing bug: pointer events inside a clipped container using an `Outline.Generic` shape stop working once content extends beyond 8192px (`2^13`) from the clipped container's top-left corner.

Verified with:

- Compose Multiplatform `1.13.0`, Kotlin `2.5.0`, macOS desktop (Skiko)
- Android emulator (API 37, `android.graphics.Path` / platform Skia)

## Expected vs actual

The demo shows a scrollable card with 200 clickable rows and two buttons at the bottom:

- `Inside card bottom button` is a child of the clipped card.
- `Outside card button` is outside the clipped card.
- Header shows `Last click: ...`.

`RoundedCornerShape` (`Outline.Rounded`) works correctly in both modes and on both platforms. The bug reproduces with `GenericShape` (`Outline.Generic`):

| Shape | Desktop | Android |
| --- | --- | --- |
| `RoundedCornerShape` (`Outline.Rounded`) | bottom clicks work | bottom clicks work |
| `GenericShape` (`Outline.Generic`) | bottom clicks do nothing | bottom clicks do nothing |
| outside-card button in `GenericShape` mode | works | works |

## Run

Desktop:

```bash
./gradlew :desktopApp:run
```

Android:

```bash
./gradlew :androidApp:installDebug
adb shell am start -n com.example.clipbug/.MainActivity
```

Steps:

1. Keep `RoundedCornerShape`. Tap `Scroll to bottom`. Tap `Item 199` or `Inside card bottom button` — `Last click` updates.
2. Tap `GenericShape`. Tap `Scroll to bottom`. Tap `Item 199` or `Inside card bottom button` — nothing happens.
3. Tap `Outside card button` — `Last click` updates.

On a 2x density display the cutoff is at roughly 4096dp from the clipped card's top; at 1x density it is at 8192dp. Verified locally: a clickable child at local y = 8118px works, at local y = 8198px fails.

## Root cause

1. `Modifier.clip(shape)` creates a graphics layer with `clip = true`.
2. During hit testing, Compose checks `NodeCoordinator.withinLayerBounds` → `GraphicsLayerOwnerLayer.isInLayer` → `isInOutline(graphicsLayer.outline, x, y)`.
3. `RoundedCornerShape` produces `Outline.Rounded`; `isInOutline` handles it with plain rect/ellipse math in `isInRoundedRect`, so it works at any size.
4. `GenericShape` (and continuous/squircle shapes implemented with a custom path) produces `Outline.Generic`. `isInOutline` then calls `isInPath`, which intersects a tiny probe rect with the shape path via `Path.op(..., PathOperation.Intersect)`.
5. That path boolean operation goes through Skia's path-ops implementation on both Skiko (desktop) and Android (`android.graphics.Path.op`, Skia). Its fixed-point coordinate range breaks beyond 8192px, the intersection comes back empty, `isInLayer` returns `false`, and the entire clipped layer rejects the pointer event. Children outside the clip layer are unaffected.

The relevant Compose common code (`ShapeContainingUtil.kt`):

```kotlin
private fun isInPath(...): Boolean {
    val rect = Rect(x - 0.005f, y - 0.005f, x + 0.005f, y + 0.005f)
    ...
    opPath.op(path, touchPointPath, PathOperation.Intersect)
    return !opPath.isEmpty
}
```

Because the Android build reproduces without Skiko, this is not a Skiko-only issue: it is Compose's `Outline.Generic` clip hit-testing (common code using path boolean ops) combined with Skia path-ops behavior shared by Skiko and Android's Skia.

## Workaround

Do not put `Modifier.clip(genericShape)` on large interactive containers. Draw the background and border with the shape instead:

```kotlin
Column(
    modifier = Modifier
        .background(color, shape)
        .border(1.dp, borderColor, shape)
        .padding(16.dp),
)
```

This keeps the exact same rendering without a clipping graphics layer on the interactive subtree. `RoundedCornerShape` / `Outline.Rounded` is also unaffected.
