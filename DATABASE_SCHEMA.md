# TJ Finance — Database Schema Documentation

## Database Information
- Database Name: `expense_tracker_database`
- Current Version: `4`

## Table Specifications

### 1. `transactions`
- `id` (INTEGER, Primary Key, Auto-increment)
- `amount` (INTEGER, Long paise)
- `type` (TEXT, "Income" or "Expense")
- `timestamp` (INTEGER, Unix epoch millis)
- `category` (TEXT)
- `account` (TEXT)
- `note` (TEXT, Nullable)
- **Indices**: `index_transactions_timestamp`, `index_transactions_category`, `index_transactions_type`

### 2. `balance`
- `id` (INTEGER, Primary Key)
- `amount` (INTEGER, Long paise)

### 3. `budgets`
- `id` (INTEGER, Primary Key, Auto-increment)
- `category` (TEXT)
- `limitPaise` (INTEGER, Long paise)
- `monthYear` (TEXT, "YYYY-MM")

### 4. `savings_goals`
- `id` (INTEGER, Primary Key, Auto-increment)
- `name` (TEXT)
- `targetAmountPaise` (INTEGER, Long paise)
- `savedAmountPaise` (INTEGER, Long paise)
- `targetDate` (INTEGER, Unix epoch millis)

### 5. `recurring_transactions`
- `id` (INTEGER, Primary Key, Auto-increment)
- `name` (TEXT)
- `amountPaise` (INTEGER, Long paise)
- `type` (TEXT, "Income" or "Expense")
- `category` (TEXT)
- `account` (TEXT)
- `interval` (TEXT, "DAILY", "WEEKLY", "MONTHLY", "YEARLY")
- `nextDueDate` (INTEGER, Unix epoch millis)
- `isPaused` (INTEGER, Boolean flag)

### 6. `accounts`
- `id` (INTEGER, Primary Key, Auto-increment)
- `name` (TEXT)
- `type` (TEXT, "Cash", "Bank", "UPI", "Other")
- `openingBalancePaise` (INTEGER, Long paise)
- `currentBalancePaise` (INTEGER, Long paise)
- `isArchived` (INTEGER, Boolean flag)

### 7. `transfers`
- `id` (INTEGER, Primary Key, Auto-increment)
- `fromAccount` (TEXT)
- `toAccount` (TEXT)
- `amountPaise` (INTEGER, Long paise)
- `timestamp` (INTEGER, Unix epoch millis)
- `note` (TEXT, Nullable)

## Migration History
- **MIGRATION 1 -> 2**: Created `balance` table.
- **MIGRATION 2 -> 3**: Created `budgets`, `savings_goals`, `recurring_transactions`, `accounts`, and `transfers` tables.
- **MIGRATION 3 -> 4**: Added composite indices on `transactions(timestamp)`, `transactions(category)`, and `transactions(type)`.
