## 2024-05-22 - PersistentList Optimization Pitfall
**Learning:** Assuming `id == index` in an immutable list is dangerous if ANY operation (like shuffling or swapping) changes order without updating IDs.
**Action:** Always verify invariants or use `indexOfFirst` (O(N) scan) before `set` (O(log N) update) when optimizing immutable list updates. The allocation savings (O(1) vs O(N)) are still worth the O(N) scan.

## 2024-05-24 - Unstable Lambdas in Frequent Updates
**Learning:** In Compose, passing unstable lambdas to expensive components (like Grids) causes full recomposition even if data is stable. This is critical when parent state updates frequently (e.g., a timer).
**Action:** Always wrap event handler lambdas in `remember(dependencies)` when passing them to complex sub-components, especially if the parent composable has high-frequency state updates.

## 2026-02-06 - Unstable Modifiers in Lists
**Learning:** `Modifier.onGloballyPositioned { ... }` creates a new `Modifier.Element` on every composition. When used in a list (like `items` or `Grid`), this forces the child component to recompose every time the parent does, even if other props are stable.
**Action:** Wrap complex modifiers (especially those with lambdas like `onGloballyPositioned`) in `remember` within the list item scope to ensure stability and enable skipping.

## 2026-10-24 - Unstable Modifiers in Frequent Parent Updates
**Learning:** Even outside of lists, `Modifier.onGloballyPositioned` forces recomposition. If a parent component recomposes frequently (e.g., due to a timer), any child with an unstabilized `onGloballyPositioned` modifier will also recompose, even if its data hasn't changed.
**Action:** Wrap modifiers containing `onGloballyPositioned` in `remember` (keyed by the callback) to allow the child composable to skip recomposition during frequent parent updates.

## 2026-02-08 - FQNs in Function Parameters and Linting
**Learning:** Using fully qualified names (FQNs) in function parameters can lead to brittle code and linting violations (like MaxLineLength) when combined with complex `remember` keys. It also violates project standards for explicit imports.
**Action:** Always use explicit imports for types used in function signatures and Composable parameters to keep signatures clean and maintainable.

## 2026-02-09 - Deferring State Reads to Draw Phase
**Learning:** Frequent animations (like rotation) cause recomposition every frame if the animated value is read in the composition phase. Passing `State<T>` to child composables and reading `.value` only inside `drawWithContent` or `graphicsLayer` skips composition and layout entirely.
**Action:** When animating visual properties (color, rotation, alpha) that don't affect layout size, pass `State<T>` and read it inside drawing modifiers.

## 2024-05-22 - [Optimized TimeProgressBar Animation]
**Learning:** Animated values in Compose (e.g., `animateFloatAsState`) cause recomposition on every frame if read in the composition scope. Using `Modifier.layout` (or `graphicsLayer`) allows reading the state value inside the layout/draw phase, skipping the composition phase entirely.
**Action:** When animating layout properties like width/height based on state, prefer `Modifier.layout` over `Modifier.width`/`fillMaxWidth` to avoid recomposition loops.

## 2024-10-24 - Canvas Path Allocation
**Learning:** Creating `Path` objects inside `Canvas` or `drawBehind` lambda allocates new native objects every frame, causing GC churn and CPU overhead.
**Action:** Use `Modifier.drawWithCache` to create `Path` objects and other drawing resources once (or when size changes), and reuse them in `onDrawBehind`.

## 2026-10-26 - Optimized AuroraEffect with drawWithCache
**Learning:** Infinite animations driven by `rememberInfiniteTransition` cause recomposition on every frame if state is read in the composition body. Moving state reads to `onDrawBehind` (inside `drawWithCache`) and caching expensive objects (Path, Brush) eliminates recomposition and allocation churn.
**Action:** For infinite visual effects, always use `drawWithCache` + deferred state reads to skip Composition and Layout phases.

## 2026-10-27 - SnapshotStateList Overhead in Animation Loops
**Learning:** Using `mutableStateListOf` for high-frequency particle systems (60fps) adds significant overhead due to state tracking and notifications on every update/removal. When the animation loop is already driven by a frame clock (e.g. `withFrameNanos`), the list's reactivity is redundant.
**Action:** Use standard `mutableListOf` (ArrayList) for internal state in high-frequency animation loops where redraws are manually triggered by a frame state or clock.

## 2026-10-28 - Brush/ShaderBrush Limitations for Animations
**Learning:** `androidx.compose.ui.graphics.Brush` is a sealed class in Compose Multiplatform and cannot be extended. Furthermore, `ShaderBrush` (the primary way to create custom shaders) internally caches the resulting `Shader` based exclusively on the `Size` of the drawing area. This means you cannot use `ShaderBrush` for continuous animations (like translation) where the animated value changes every frame but the component size remains constant—the shader will freeze after the first frame.
**Action:** When animating visual properties like translation inside a `TextStyle` or where you must provide a `Brush` instance, it cannot be easily decoupled from recomposition using standard `ShaderBrush`. Fallback to passing `State<T>` to layout/draw modifiers (e.g., `graphicsLayer`, `drawWithCache`) on container elements where possible, rather than trying to animate the `Brush` itself.

## 2026-10-29 - State Reads in Conditionals
**Learning:** Reading `MutableState` (like alpha or scale) inside an `if` statement during the composition phase (e.g., `if (alpha > 0f)`) forces recomposition on every frame of a continuous animation, defeating the purpose of deferred state reads in `graphicsLayer`.
**Action:** When animating elements to fade out or scale down, let the `graphicsLayer` handle the zero values and avoid conditional rendering based on continuous animation state to ensure the Composition phase is skipped.

## 2026-10-29 - Missing Keys in Lazy Grid/Column
**Learning:** Missing `key` parameters in `items` for `LazyColumn` and `LazyVerticalGrid` cause full recomposition of all visible items when the underlying list changes (e.g., adding/removing items or updating list order), rather than just updating the changed items.
**Action:** Always provide a stable, unique `key` (like an item ID) to `items` functions in lazy layouts to enable Compose to track items efficiently and prevent unnecessary recompositions.

## 2026-10-30 - Collection Iteration Overhead in Frame Loops
**Learning:** Using `filter` or other higher-order collection functions on an immutable `List` inside a `withFrameNanos` loop forces the creation of a new `ArrayList` object on every single 60fps frame, causing severe Garbage Collection (GC) churn.
**Action:** For collection data strictly localized to continuous animation loops, replace `immutableList` + `filter` with a standard `ArrayList` and iterate backwards (`for (i in list.lastIndex downTo 0)`) to mutate and remove expired items in-place without triggering O(N^2) element shifting or allocating memory per frame.

## 2024-11-04 - Deferring Modifier State Reads
**Learning:** Passing `State<Float>` values unpacked via `by` (like `val scale by infiniteTransition.animateFloat`) directly into composition modifiers (like `Modifier.scale(scale)`) triggers a full recomposition of that UI node on every animation frame.
**Action:** Always maintain the `State` object wrapper and read `.value` exclusively within deferred modifier blocks like `Modifier.graphicsLayer { scaleX = state.value }` or `Modifier.drawWithCache { onDrawBehind { translate(state.value) } }` to bypass the composition phase entirely.

## 2024-11-04 - Immutable Size Operations
**Learning:** In Compose, `Size` is a value class, not a standard data class, meaning `size.copy()` does not exist and will cause compilation failures.
**Action:** When updating a `Size` object inside drawing operations, create a new instance via the constructor `Size(width, height)` rather than attempting to mutate or copy an existing one.
