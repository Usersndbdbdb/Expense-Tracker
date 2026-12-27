---
name: android-ui-research
description: Protocol for researching official Android developer documentation, evaluating modern Jetpack Compose APIs, checking API deprecations, and verifying dependency compatibility before implementation.
license: Apache-2.0
metadata:
  author: TJ Finance Platform Engineering
  version: 1.0.0
---

# Android UI Research & API Evaluation Skill

## Overview
This skill defines the technical research workflow for evaluating new Jetpack Compose libraries, verifying API stability, avoiding deprecated methods, and aligning with official Google Android guidance.

## Core Responsibilities
1. **Official Android Documentation Research**:
   - Query authoritative resources via `search_android_docs` / `fetch_android_docs` or official developer.android.com guides.
2. **API Stability & Deprecation Checks**:
   - Verify minimum and target SDK compatibility (e.g. Android 15 / SDK 35+ edge-to-edge requirements).
   - Ensure APIs used are non-deprecated (e.g., using `Icons.AutoMirrored` instead of deprecated `Icons.Filled.ArrowBack`).
3. **Dependency Compatibility Analysis**:
   - Verify Gradle version catalog (`libs.versions.toml`) alignment for Compose BOM, Kotlin, KSP, and Room versions.

## Key Technical Reference Documentation Links
- Official Jetpack Compose Documentation: https://developer.android.com/develop/ui/compose
- Material Design 3 Guidelines: https://developer.android.com/develop/ui/compose/designsystems/material3
- Compose Animation Documentation: https://developer.android.com/develop/ui/compose/animation
- Adaptive Layouts Guidance: https://developer.android.com/develop/ui/compose/layouts/adaptive
- Compose Testing Guidelines: https://developer.android.com/develop/ui/compose/testing
- Accessibility Guidelines: https://developer.android.com/guide/topics/ui/accessibility
- Android Studio UI Check Tooling: https://developer.android.com/studio/ui-check
