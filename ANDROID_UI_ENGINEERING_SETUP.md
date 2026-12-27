# Android UI Engineering Skill Stack — Complete Setup Guide

## Overview
This document describes the Android UI Engineering Skill Stack configured for Android Studio and AI Agent Mode.

It provides a comprehensive, reusable product design and Jetpack Compose engineering framework.

---

## Folder & Specification Structure

```
Expensetracker/
├── AGENTS.md                                   # Master AI Agent Instructions (Persona, Roles, Precedence)
├── ANDROID_UI_ENGINEERING_SETUP.md             # Complete Environment Setup & Usage Guide
├── .agents/
│   └── skills/
│       ├── android-ui-ux/SKILL.md              # Mobile UI/UX Design & Ergonomics
│       ├── compose-engineering/SKILL.md        # Jetpack Compose State & ViewModel Architecture
│       ├── android-motion/SKILL.md             # 120 FPS Motion, Springs & Draw-Phase Animations
│       ├── adaptive-compose/SKILL.md           # Responsive Layouts, Multi-Window & Insets
│       ├── ui-quality/SKILL.md                 # Compose Previews, Screenshot QA & Testing
│       ├── android-design-system/SKILL.md      # Design Tokens, Shapes & Component Libraries
│       ├── android-ui-research/SKILL.md        # Documentation & API Evaluation
│       └── figma-design-engineer/SKILL.md      # Figma Inspection, Token Extraction & Compose Translation
└── .android-ui/
    ├── DESIGN_BRIEF.md                         # Product Design Brief Template
    ├── DESIGN_SYSTEM_TEMPLATE.md               # Compose Design Token Spec Template
    ├── UI_REVIEW_CHECKLIST.md                  # Engineering UI Code Review Checklist
    ├── SCREEN_IMPLEMENTATION_TEMPLATE.md       # Standard Composable Screen Template
    ├── VISUAL_QA_CHECKLIST.md                  # Visual Verification Protocol
    └── FIGMA_INTEGRATION_GUIDE.md              # Figma & MCP Setup Guide
```

---

## Installed Agent Skills & Triggers

| Skill Name | Purpose | Activation Condition |
| :--- | :--- | :--- |
| `android-ui-ux` | Professional mobile UI/UX design, visual direction & ergonomics | Activated when designing new screens, visual layouts, or user flows |
| `compose-engineering` | Production Jetpack Compose, state hoisting, UDF & ViewModel | Activated during Compose coding, state flow setup, and architecture |
| `android-motion` | Jank-free 120 FPS animations, spring physics & `graphicsLayer` | Activated when building transitions, scroll effects, and micro-interactions |
| `adaptive-compose` | Responsive multi-window layouts, foldables, tablets & insets | Activated when optimizing for multiple screen sizes & orientation |
| `ui-quality` | Visual QA, Compose Previews, screenshots & accessibility | Activated during testing, preview generation, and visual verification |
| `android-design-system` | Tokens, color palettes, shapes, and glassmorphism | Activated when building or extending app design tokens and component libraries |
| `android-ui-research` | Developer.android.com docs research & API compatibility | Activated when evaluating new Compose APIs or verifying SDK support |
| `figma-design-engineer` | Figma frame inspection, design token extraction & Compose conversion | Activated when translating Figma designs, Auto Layouts & assets to Compose |

---

## How to Invoke & Use

### Automated Invocation
The AI Agent automatically discovers master rules in `AGENTS.md` and specialist skills in `.agents/skills/` during UI development tasks.

### Manual Skill Triggering
You can explicitly reference any skill in your prompts:
- *"Use `figma-design-engineer` to convert this Figma frame URL into a Compose screen."*
- *"Use `android-motion` to create a 120 FPS scroll animation for these cards."*
- *"Use `android-design-system` to define glassmorphism theme tokens."*
- *"Use `ui-quality` to perform visual QA using Compose Previews."*

---

## Visual Verification Workflow

1. **Compose Previews**: Render UI using `@Preview` and `render_compose_preview`.
2. **Device Deployment**: Build & deploy using `deploy` tool.
3. **Screenshot Inspection**: Capture viewport screenshots via `take_screenshot` to verify layout alignment, padding, and dark/light mode contrast.

---

## Figma & MCP Integration Status
- **MCP Connection Status**: Not actively connected (Requires manual personal access token setup or MCP server endpoint configuration).
- **Fallback Workflow**: Export Figma design PNGs into `.android-ui/mocks/` and specify tokens in `DESIGN_BRIEF.md`.

---

## Reusing in Other Android Projects
To apply this skill stack to any other Android project:
1. Copy `AGENTS.md` to the target project root directory.
2. Copy `.agents/skills/` directory into the target project root.
3. Copy `.android-ui/` templates directory into the target project root.
