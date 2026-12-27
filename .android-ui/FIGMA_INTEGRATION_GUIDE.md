# Figma & MCP Integration Workflow Guide

## Overview
This document specifies how to integrate Figma design files and MCP (Model Context Protocol) context into the Android Studio AI Agent mode.

## Integration Status
- **Current MCP Status**: Not actively connected (Requires manual user access token setup and MCP server endpoint configuration).

## Connecting Figma Designs (Manual User Steps)
When Figma MCP integration is available in your IDE environment:
1. Obtain a **Figma Personal Access Token** from your Figma Account Settings.
2. Configure the Figma MCP server endpoint in Android Studio / AI Agent settings.
3. Pass Figma file keys / node URLs in user prompts.

## Alternative Reference Workflow (When MCP is unavailable)
1. **Reference Images**: Save exported Figma PNG / SVG design mocks into `.android-ui/mocks/` or scratch directory.
2. **Design Token Extraction**: Define color hex values, font size scales, and corner radii in `DESIGN_BRIEF.md`.
3. **Compose Implementation**: Translate visual design mocks into declarative `Jetpack Compose` composables adhering to project tokens.
