# TJ Finance v1.0.0 — Release Notes

## What's New in Version 1.0.0
TJ Finance is an offline, privacy-first personal finance application for Android.

### Key Highlights
- **Redesigned Fintech UI**: Built with Jetpack Compose & Material 3, supporting Light, Dark, System themes, and Classic/Glassmorphism visual styles.
- **Financial Correctness**: Money calculated in exact integer `Long` paise using lossless rupees-to-paise conversion (`CurrencyFormatter`).
- **Complete Transaction Management**: Easily add, edit, delete, search, and filter transactions with custom tags and date boundaries.
- **Advanced Financial Analytics**: Net Savings rate, average daily expense, average transaction value, period comparisons, income vs expense charts, and exportable CSV reports.
- **Budgeting & Savings Goals**: Overall and category spending limits with visual progress indicators, plus dedicated savings goal tracking.
- **Recurring Reminders & Financial Calendar**: Reminders for rent, subscriptions, and regular income, paired with an interactive monthly financial calendar grid.
- **Local Statement Import**: Import payment CSV statements from PhonePe and Banks with duplicate reference detection. 100% offline.
- **Data Security**: Formula injection protection on CSV exports, transaction-safe JSON backup/restore via Storage Access Framework, and zero internet permissions requested.
