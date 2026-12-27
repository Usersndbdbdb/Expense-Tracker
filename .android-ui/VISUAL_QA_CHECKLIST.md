# Visual QA & Verification Protocol

## Pre-Release Verification Protocol

1. **Compose Previews**:
   - Run `@Preview` checks on component files to verify basic render layout.
2. **Device / Emulator Deployment**:
   - Deploy app to physical device or emulator using `deploy` tool.
3. **Screenshot Verification**:
   - Capture device viewport screenshots using `take_screenshot`.
   - Verify layout alignment, card padding, text scaling, and theme colors.
4. **Interactive Scrolling & Animation Audit**:
   - Test scrolling performance (must achieve 60/120 FPS jank-free rendering).
   - Test dialog popups, keyboard IME insets, and bottom bar floating alignment.
5. **Theme Switching Audit**:
   - Toggle Light, Dark, and System default theme modes.
   - Verify text contrast legibility against background surfaces.
