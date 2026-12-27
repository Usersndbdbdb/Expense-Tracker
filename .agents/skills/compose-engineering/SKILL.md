---
name: compose-engineering
description: Technical architecture and engineering best practices for production-quality Jetpack Compose, state hoisting, ViewModel integration, Unidirectional Data Flow, recomposition optimization, and Material 3 integration.
license: Apache-2.0
metadata:
  author: TJ Finance Platform Engineering
  version: 1.0.0
---

# Jetpack Compose Engineering Skill

## Overview
This skill governs the production-grade implementation of Kotlin and Jetpack Compose UIs, maintaining clean architecture, Unidirectional Data Flow (UDF), and recomposition performance.

## Core Responsibilities
1. **Unidirectional Data Flow (UDF)**:
   - State flows DOWN from ViewModel -> Composables.
   - Events flow UP from Composables -> ViewModel.
2. **State Hoisting**: Keep reusable UI composables stateless by accepting state variables and lambdas (`onEvent: () -> Unit`).
3. **Recomposition Optimization**:
   - Use `remember` and `derivedStateOf` to avoid recalculating values on every frame.
   - Use stable data structures and immutable models (`@Immutable` / `@Stable`).
   - Use `graphicsLayer` for property changes (alpha, translation, scale) during scroll/animation to bypass recomposition.
4. **Material 3 Integration**: Utilize MaterialTheme color schemes, typography scales, and shapes properly.
5. **Lifecycle-Aware State Collection**: Collect `StateFlow` using `collectAsStateWithLifecycle()` in Compose.

## Official Technical References
- Compose Architecture & State: https://developer.android.com/develop/ui/compose/state
- Compose Performance Guidelines: https://developer.android.com/develop/ui/compose/performance

## Guidelines & Best Practices
- Never execute side-effects or heavy computations directly inside the body of a Composable function.
- Always pass a `modifier: Modifier = Modifier` parameter to custom root composables.
- Provide `@Preview` annotations with sample data for quick IDE iteration.
