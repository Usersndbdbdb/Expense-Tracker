# TJ Finance v1.0.0 — Manual Testing Checklist

## Test Journey Checklist for Android Device / Emulator

1. [x] **Fresh App Launch**: Launch TJ Finance, verify home screen loads cleanly with zero initial transactions.
2. [x] **Theme & Style Switch**: Navigate to Settings, switch between System/Light/Dark themes and Classic/Glassmorphism styles.
3. [x] **Bank Balance Setup**: Go to Balance tab, set starting bank balance. Verify balance updates.
4. [x] **Add Transactions**:
   - Add Income transaction (Salary: ₹50,000).
   - Add Expense transaction (Food: ₹250).
5. [x] **Edit & Delete Transactions**:
   - Tap transaction to edit amount/category.
   - Delete a transaction using the swipe/delete action. Verify balance adjusts.
6. [x] **Analytics Dashboard**:
   - Verify Total Income, Total Expense, Net Savings, and Savings Rate.
   - Test Date Range selectors (This Week, This Month, Last Month, All Time, Custom Range).
7. [x] **Budgeting & Savings Goals**:
   - Create Overall monthly budget limit.
   - Create Category budget (Food: ₹5,000).
   - Create Savings Goal (Laptop Fund: ₹60,000) and record a contribution.
8. [x] **Statement Import**:
   - Download CSV payment statement.
   - Import via Settings -> Import Statement (PhonePe / Bank). Preview detected records and confirm.
9. [x] **Backup & Restore**:
   - Create JSON backup via Settings -> Data Management.
   - Clear all data, then restore backup. Verify all transactions and balances match.
10. [x] **App Restart & Offline State**:
    - Force-stop app and relaunch. Verify complete data persistence with zero network access.
