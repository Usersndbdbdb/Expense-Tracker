---
name: adaptive-compose
description: Rules for building responsive, adaptive Android UIs supporting multiple window size classes (Compact, Medium, Expanded), phone, foldable, tablet, desktop form factors, edge-to-edge insets, and dynamic font scaling.
license: Apache-2.0
metadata:
  author: TJ Finance Platform Engineering
  version: 1.0.0
---

# Adaptive Compose & Layout Skill

## Overview
This skill covers responsive design strategies for Jetpack Compose apps running across diverse Android device form factors, screen resolutions, and orientations.

## Core Responsibilities
1. **Window Size Class Adaptation**:
   - **Compact (Phones)**: Single column lists, bottom navigation bars, full-width cards.
   - **Medium (Foldables, Small Tablets)**: Dual column grids, navigation rails.
   - **Expanded (Tablets, Desktop)**: Multi-pane list-detail layouts, persistent side navigation drawers.
2. **Edge-to-Edge & System Insets**:
   - Enable `enableEdgeToEdge()` in Activity.
   - Handle status bar, navigation bar, and IME keyboard insets safely using `Scaffold` `paddingValues` or `safeDrawingPadding()`.
   - Prevent translucent contrast scrim overlaps by setting `window.isNavigationBarContrastEnforced = false` on SDK 29+.
3. **Dynamic Font Scaling & Density**:
   - Test UI with up to 200% font scaling to prevent text clipping, line overlap, or truncated action buttons.

## Official Technical References
- Adaptive Layouts in Compose: https://developer.android.com/develop/ui/compose/layouts/adaptive
- System Bar Insets: https://developer.android.com/develop/ui/compose/layouts/insets
