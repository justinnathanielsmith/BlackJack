# 🎨 Palette's Journal

## UX Learnings

### Accessibility
- **MedallionIcon**: Ensure all icon-only buttons have a `contentDescription`. The `StartContent.kt` screen had several icons (Shop, Stats, Settings) with `null` descriptions.
- **Compose Multiplatform**: Strings are accessed via `Res.string` generated from `strings.xml`. Ensure proper imports or usage of `Res.string`.
- **Selection Controls**: Use `Modifier.selectable` with `Role.RadioButton` (or `Role.Tab`) for segmented controls or custom radio groups instead of `clickable`. This ensures screen readers announce the selection state ("Selected") and the correct role.
- **PokerButton**: Added `Role.Button` and `contentDescription` parameter to `PokerButton` to improve accessibility. This ensures that custom buttons are correctly announced as buttons and can have custom labels.
- **Icon Buttons**: Standardize on `IconButton` for top bar and other icon-only actions. It enforces the minimum touch target size (48dp) even if the visual content is smaller (e.g., in compact mode).
    - Wrap custom visual content (like `Surface` or `Box`) inside `IconButton`.
    - Ensure `contentDescription` is provided.

### Decompose
- Remember to use `componentScope` for coroutines in components.

### Tactile Feedback (Haptics)
- **HapticService**: Inject `LocalAppGraph` to access `hapticsService`. Use `LIGHT` for standard button/selection interactions and `HEAVY` for primary actions (e.g., Starting the game) to provide distinct physical feedback.
- **Consistency**: Adding haptics to base UI components (`PokerButton`, `PokerChip`, `PillSegmentedControl`) ensures a consistent tactile experience across the entire app without cluttering high-level screen code.
- **Top Bar Actions**: Added `LIGHT` haptic feedback to Game Top Bar actions (Back, Restart, Mute) to improve interactivity.

### Wallet Accessibility
- **Semantic Grouping**: When a custom component like `WalletBadge` displays multiple pieces of info (icon + text), use `Modifier.semantics { contentDescription = "..." }` on the container to provide a clear, unified description for screen readers (e.g., "Wallet: 1,000").

### Redundant Labels
- **Clearing Semantics**: When a custom component (like `PokerChip`) already includes all necessary information in its `contentDescription` (e.g., "6 pairs, Easy"), redundant text labels below it should be hidden from accessibility services using `Modifier.clearAndSetSemantics { }` to prevent double announcement and confusion during navigation.

## Accessibility Note on Custom Tap Targets

When building custom components (such as interactive `Surface` elements wrapping custom icons using `Modifier.pokerClickable`) in Compose Multiplatform, applying strict size bounds (like `Modifier.size(40.dp)`) can compromise mobile accessibility.

**Critical UX Learning:**
To ensure a minimum 48dp tap target without artificially inflating the visual size or wrapping the element in an `IconButton` (which might conflict with custom tap behaviors), apply `Modifier.minimumInteractiveComponentSize()` *before* `.size(...)`.

```kotlin
Surface(
    modifier = modifier
        .minimumInteractiveComponentSize()
        .size(if (compact) 40.dp else 48.dp)
        .pokerClickable { /* action */ }
) {
    // Custom icon content
}
```

This expands the touch bounding box for screen readers and touch interactions while maintaining the intended visual design.
