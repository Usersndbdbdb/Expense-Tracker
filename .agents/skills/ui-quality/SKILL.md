---
name: ui-quality
description: Guidelines for visual quality assurance, Compose Previews, screenshot inspection, automated UI testing, accessibility validation, and defect remediation in Android Compose apps.
license: Apache-2.0
metadata:
  author: TJ Finance Platform Engineering
  version: 1.0.0
---

# UI Quality & Testing Skill

## Overview
This skill governs visual verification, accessibility auditing, Compose preview generation, and automated UI testing.

## Core Responsibilities
1. **Compose Preview Verification**:
   - Create `@Preview` composables for all key UI components and screens.
   - Render previews using `render_compose_preview` or Android Studio Preview tooling for both Light and Dark modes.
2. **Visual Inspection**:
   - Deploy build to connected emulator/device using `deploy` tool.
   - Capture device screenshots using `take_screenshot` to verify layout bounds, color contrast, and padding alignment.
3. **Accessibility Audit**:
   - Verify minimum 48x48dp touch targets for interactive controls.
   - Verify screen reader `contentDescription` on non-text elements.
4. **Automated Compose Testing**:
   - Write Compose UI tests (`createComposeRule()`) verifying node existence, text content, click behavior, and state changes.

## Official Technical References
- Testing Compose Layouts: https://developer.android.com/develop/ui/compose/testing
- Accessibility Testing: https://developer.android.com/guide/topics/ui/accessibility
