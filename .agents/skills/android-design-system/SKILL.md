---
name: android-design-system
description: Framework for creating and maintaining application-specific design tokens, color systems, typography scales, shape curves, glassmorphism surfaces, and reusable component libraries in Jetpack Compose.
license: Apache-2.0
metadata:
  author: TJ Finance Platform Engineering
  version: 1.0.0
---

# Android Design System Skill

## Overview
This skill outlines how to architect, document, and maintain application-specific design systems and token structures in Jetpack Compose.

## Core Responsibilities
1. **Design Token Hierarchy**:
   - **Color Tokens**: Primary, Secondary, Background, Surface, Container, On-Surface, Accent Green/Red.
   - **Typography Scales**: Display, Headline, Title, Body, Label (using scalable `sp` units).
   - **Shape Tokens**: Smooth curvy bubble radii (`RoundedCornerShape(26.dp)`, `CircleShape`, `RoundedCornerShape(18.dp)`).
   - **Elevation & Shadow Tokens**: Tonal elevation vs drop shadow specifications.
2. **Visual Style Support**:
   - **Classic Material 3**: Solid cards, elevation shadows, crisp borders.
   - **Glassmorphism**: Frosted translucent surfaces (`Haze` / glass backdrop, subtle borders, ambient blur).
3. **Component Standardization**:
   - Standardize inputs (`FinanceTextField`), buttons (`FinancePrimaryButton`), cards (`FinanceSurface`), chips (`FinanceChipGroup`), and floating navigation bars (`FinanceBottomNavigation`).

## Official Technical References
- Material 3 Design Tokens: https://developer.android.com/develop/ui/compose/designsystems/material3
