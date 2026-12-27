---
name: android-ui-ux
description: Guidance for professional mobile UI/UX design, visual direction selection, color palettes, typography scales, spacing systems, and screen layout ergonomics in Android Jetpack Compose applications.
license: Apache-2.0
metadata:
  author: TJ Finance Platform Engineering
  version: 1.0.0
---

# Android Mobile UI/UX Design Skill

## Overview
This skill guides the design of intuitive, visually compelling, and ergonomic mobile interfaces for Android applications built with Jetpack Compose.

## Core Responsibilities
1. **Product & User Context Analysis**: Analyze domain requirements to choose an appropriate visual direction (e.g., Finance & Productivity, Minimal & Elegant, Material You, Premium Commercial).
2. **Visual Hierarchy & Ergonomics**: Structure screens so primary actions are within natural thumb reach, key data stands out clearly, and visual noise is minimized.
3. **Color & Contrast Strategy**: Establish functional color palettes with high contrast ratios for legibility in both Light and Dark themes.
4. **Typography & Spacing Scales**: Apply predictable typographic hierarchies and standard 4dp/8dp grid spacing systems.
5. **Screen State Design**: Explicitly design all four core UI states for every screen:
   - **Loading State**: Shimmer placeholders or subtle indicators.
   - **Success State**: Rich, clean layout displaying data.
   - **Empty State**: Friendly illustrations/icons with actionable guidance.
   - **Error State**: Informative messaging with retry actions.

## Official Technical References
- Android UI Guidelines: https://developer.android.com/develop/ui/compose
- Material 3 Design System: https://developer.android.com/develop/ui/compose/designsystems/material3

## Execution Workflow
1. **Define Design Direction**: Document chosen color tokens, surface styles, and corner radius scales.
2. **Draft Component Hierarchy**: Identify primary header, main content cards, and bottom action bars.
3. **Validate Touch & Accessibility**: Ensure interactive elements meet the minimum 48x48dp touch target requirement.
4. **Deliver UI Specification**: Provide complete Jetpack Compose implementation code adhering to the chosen design tokens.
