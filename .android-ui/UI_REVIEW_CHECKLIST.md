# UI Engineering Review Checklist

## Visual & Layout Ergonomics
- [ ] Visual hierarchy is clear (Primary action -> Key figures -> Sub-details).
- [ ] Spacing adheres to 4dp/8dp grid system.
- [ ] No hardcoded strings (use resources or localized string values).
- [ ] Touch targets are at least 48x48dp.

## Performance & Animations
- [ ] Continuous scroll property changes (alpha, translation, scale) use `graphicsLayer` draw-phase modifications.
- [ ] No heavy calculations or data transformations directly in Composable bodies.
- [ ] Recompositions are minimized using `remember` and stable parameters.

## Theme & Insets
- [ ] Screen renders correctly in both Light Mode and Dark Mode.
- [ ] Edge-to-edge system insets (status bar, navigation bar, IME keyboard) are consumed without double padding.
- [ ] Floating overlays (e.g. bottom navigation bar) do not obscure active scrollable content.
