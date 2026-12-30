# Vision Board collage Implementation Plan

**Goal:** Build the approved design. **Spec:** ../specs/2026-12-29-vision-collage-design.md
**Tech:** Compose 1.6, Coil, SharedPreferences. No new dependencies.

## Review Focus
- 0 items, 1 item, 50 items: pattern stays complete and the last row is reachable.
- Short/landscape screens: a diamond never exceeds the viewport.
- Background image that cannot be read: falls back to a gradient.
- Long titles: at most two lines with ellipsis, inside their own diamond.

## Task 1: Layout maths (`presentation/ui/vision/CollageMath.kt`, TDD)
- `collageSlots(itemCount: Int, narrow: Int, minRows: Int = 5): List<Slot>`; `Slot(row: Int, column: Float)`, column in diamond widths from the centre. Rows alternate narrow, narrow+1; only whole rows; at least one empty slot.
- `diamondSize(width: Float, height: Float, narrow: Int): Float` = min(width / (narrow + 1), height * 0.6)
- `snapTarget(value: Int, step: Float, max: Int): Int` nearest row, or `max` when that is closer.
- `tiltDegrees(offsetFromCentre: Float, halfViewport: Float): Float` within ±8.

## Task 2: Background choice (`data/local/BoardBackground.kt`, TDD)
- `sealed BoardBackground { Colors(top: Long, bottom: Long); Image(path: String) }`, `encode(): String`, `decode(text: String?): BoardBackground` (bad or missing text gives the default).
- `BoardBackgroundStore(context)` over SharedPreferences.

## Task 3: Screen
- `vision/VisionCollage.kt` (layout, diamonds, arrows, ticking), `vision/VisionDetail.kt`, `vision/BackgroundPicker.kt`, rewrite `VisionScreen.kt`, remove unused `VisionCard`.

## Task 4: Check on an emulator
- Screenshots: empty, with items, scrolled, picker, landscape or tablet width.
