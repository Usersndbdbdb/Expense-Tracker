# TJ Finance — Backup & Restore Specification

## Overview
TJ Finance supports JSON-based backup and restore via Storage Access Framework (SAF).

## Backup Format Specification
```json
{
  "format": "expense_tracker_backup",
  "version": 1,
  "transactions": [
    {
      "id": 1,
      "amount": 25000,
      "type": "Expense",
      "timestamp": 1700000000000,
      "category": "Food",
      "account": "UPI",
      "note": "Lunch order"
    }
  ],
  "balance": {
    "id": 1,
    "amount": 1000000
  }
}
```

## Security & CSV Injection Protection
- All CSV exports (`exportCsv` and `exportFinancialReportCsv`) escape fields starting with `=`, `+`, `-`, `@`, `\t`, `\r` by prefixing a single quote `'`.
