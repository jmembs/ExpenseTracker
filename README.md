# Lab 2: Personal Expense Tracker

Android Development Lab Manual, Lab 2 (Dr. Isah Charles Saidu)

| | |
|---|---|
| **Name** | Damiete Membere |
| **Matric Number** | U23SE1005 |
| **N** | 1005 (last four digits of matric number) |

## Personalised parameters

| Exercise | Parameter | Formula | Value |
|---|---|---|---|
| 2.1 Filter by date range | K (default range, months) | K = 1 + (N mod 6) = 1 + 3 | **4 months** |
| 2.2 Date picker | D (default date, days before today) | D = 1 + (N mod 28) = 1 + 25 | **26 days** |
| 2.3 Undo delete | W (undo window, seconds) | W = 3 + (N mod 6) = 3 + 3 | **6 seconds** |

All three values are defined in one place, `app/src/main/java/com/example/expensetracker/Personal.kt`, and computed from `N` using the formulas above.

## What the app does

An offline expense tracker built with Room, ViewModel, StateFlow and Navigation Compose.

- Add, edit and delete expenses (amount, category, date, note). Data is stored locally in Room.
- The list shows the total for this month and filter chips for each category.
- **Exercise 2.1:** The list is filtered by a from/to date range. On first launch the range covers the **last 4 months** (K = 4), and the list and the running total are pre-filtered to it. The total for the selected range is shown next to the monthly total. *Change range* opens a Material 3 date-range picker. *Show all* removes the range.
- **Exercise 2.2:** The add/edit form has a date field with a Material 3 `DatePickerDialog`. For a new expense, the field and the picker both start at **26 days before today** (D = 26). The chosen date appears on the form and on each list row.
- **Exercise 2.3:** Deleting an expense shows a snackbar that reads **"Deleted. Undo (6s)"**. Tapping Undo within **6 seconds** (W = 6) puts the expense back.

## Where each exercise lives in the code

| Exercise | Files |
|---|---|
| 2.1 | `ui/ExpenseViewModel.kt` (`setDateRange`, default range, `observeBetween`), `ui/ExpenseListScreen.kt` (range card and totals), `ui/Components.kt` (`DateRangeDialog`) |
| 2.2 | `ui/AddEditExpenseScreen.kt` (date field and `DatePickerDialog`), `ui/Components.kt` (`ExpenseRow` shows the date) |
| 2.3 | `ui/AppNavHost.kt` (`onDelete`: snackbar, 6-second timeout and re-insert) |

## Project structure

```
app/src/main/java/com/example/expensetracker/
├── MainActivity.kt
├── Personal.kt              # N, K, D, W
├── data/                    # Expense entity, DAO, database, repository
├── ui/                      # UI state, ViewModel + factory, screens, navigation
│   └── theme/Theme.kt
└── util/DateUtils.kt        # date and money formatting helpers
```

## Build and run

1. Clone the repository and open the `ExpenseTracker` folder in Android Studio (Koala or newer).
2. Let Gradle sync finish. It downloads Gradle 8.9 and the dependencies.
3. Start an emulator (for example, a Pixel 7 running API 34) and press **Run ▶**.

Requirements: JDK 17 (bundled with Android Studio), minimum SDK 24, compile/target SDK 34.

## SCREENSHOTS

