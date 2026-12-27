---
name: android-motion
description: Instructions for implementing jank-free 120 FPS animations, screen transitions, micro-interactions, graphicsLayer draw-phase animations, spring physics, and reduced-motion support in Jetpack Compose.
license: Apache-2.0
metadata:
  author: TJ Finance Platform Engineering
  version: 1.0.0
---

# Android Motion & Animation Skill

## Overview
This skill guides the design and implementation of fluid, performance-conscious animations and micro-interactions in Jetpack Compose applications.

## Core Responsibilities
1. **Jank-Free Draw-Phase Animations**:
   - Use `Modifier.graphicsLayer { ... }` for properties changing during scroll or continuous user interactions (`translationX`, `translationY`, `alpha`, `scaleX`, `scaleY`).
   - Reading `LazyListState.firstVisibleItemScrollOffset` or scroll positions lazily inside `graphicsLayer` bypasses Compose recomposition and executes on the GPU render node.
2. **Spring Physics & Easing**:
   - Use `spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)` for natural, organic pop and entrance effects.
   - Use `tween(durationMillis, easing = FastOutSlowInEasing)` for clean fade and slide transitions.
3. **Viewport-Triggered Pop Animations**:
   - Track `LazyListState.layoutInfo.visibleItemsInfo` to trigger entrance animations ONLY when items enter the visible viewport.
4. **Animated Visibility & Content**:
   - Use `AnimatedVisibility(enter = slideInVertically + fadeIn, exit = slideOutVertically + fadeOut)` for dynamic UI expansion and collapsible banners.

## Official Technical References
- Jetpack Compose Animation: https://developer.android.com/develop/ui/compose/animation

## Best Practices
- Never trigger state recompositions on every scroll pixel.
- Keep animation durations between 150ms and 350ms for responsive UI feel.
