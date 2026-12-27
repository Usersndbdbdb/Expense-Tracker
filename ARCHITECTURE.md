# TJ Finance — Technical Architecture

## Overview
TJ Finance is a 100% offline, privacy-first personal finance application for Android built using modern Jetpack libraries and Kotlin.

## Key Architectural Principles
1. **100% Offline & Private**: Zero network dependencies, zero telemetry, zero cloud auto-backup.
2. **Lossless Money Math**: Money amounts are stored as integer `Long` paise. Currency formatting is strictly performed at the presentation layer using `CurrencyFormatter`.
3. **MVVM & Reactive Data Flow**: Repository pattern wrapping Room DAOs returning `Kotlin Flow` streams to `ViewModels`.
4. **Declarative UI**: Built using Jetpack Compose & Material 3 with support for Light/Dark/System themes and Classic/Glassmorphism visual styles.

## High-Level Component Diagram
```
[ Jetpack Compose UI ] 
        │
        ▼
[ ViewModels (TransactionViewModel, FinancialPlanningViewModel) ]
        │
        ▼
[ Repositories (TransactionRepository, FinancialPlanningRepository, DataManagementService) ]
        │
        ▼
[ Room SQLite Database (AppDatabase Version 4) ]
```
