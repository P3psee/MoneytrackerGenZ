# DuitKu Android

Native Android personal finance tracker, rebuilt to match the supplied DuitKu
Material 3 HTML prototype (`reference/duitku-html-prototype.html`).

## Prototype parity (implemented)

The in-phone prototype has been ported to native Java/Views:

- Material 3 emerald + gold palette, including light and dark themes
- Bilingual English / Bahasa Malaysia UI with persistent selection
- Home screen: gradient balance hero, wallet carousel, monthly budget health,
  smart spending insight, upcoming bills with one-tap Mark Paid, recent list
- History: live search, All/Expense/Income filter chips, delete with Undo
  snackbar
- Reports: category donut chart, category legend, 4-month income/expense bars
- Budgets: per-category progress bars with 80% warning state, savings-goal rings
- More: debts (lent/borrowed), 3-step setup guide, security/export/backup rows
- Quick Add bottom sheet: expense/income/transfer, sen keypad, category chips,
  wallet picker, note, RM 6.50 template, save
- Floating Add button, custom five-destination bottom navigation, toast messages
- SQLite sample data mirrors the prototype: RM 4,768.00 net balance, Maybank MAE,
  Touch 'n Go, Cash, CIMB Visa, six transactions, two bills, two debts, two goals

Money is still stored as integer sen, and wallet balances are updated atomically
when a transaction is added, deleted, restored, or a bill is paid.

## Not implemented

These remain prototype-only demo behaviour, not native features:

- Biometric/PIN lock (the UI row is informational)
- CSV/PDF export and encrypted backup/restore
- Wallet CRUD and wallet-to-wallet transfers (transfer type is recorded as an
  outgoing movement only)
- Editable budgets/debts/goals and configurable alert thresholds
- Signed release configuration and automated tests

## Requirements

- Android Studio Ladybug or newer (recommended)
- JDK 17
- Android SDK Platform 35 and Build Tools 35.0.0
- Gradle 8.9

Minimum Android version: API 26 (Android 8.0). Target SDK: 35.

## Build locally

```bash
gradle --version
gradle :app:assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Install with ADB:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions

Push this project to a public repository named `DuitKu-Android`. The workflow at
`.github/workflows/android.yml` builds a debug APK on every push and pull request.
Download it from GitHub -> Actions -> successful workflow run -> Artifacts.

Do not commit signing keys, passwords, real personal finance data, or private
backups. A public GitHub repository exposes its source code to everyone.

## Database notes

- Money is stored as integer sen (RM 12.34 = 1234). Never use `float`/`double`.
- `wallets.opening_balance_sen` is treated as the current wallet balance so the
  prototype's total (RM 4,768.00) matches exactly. It is adjusted on every add,
  delete, undo, or bill payment.
- Sample rows are inserted only when the database is first created. If you
  already installed the earlier build, clear app data (or reinstall) to load the
  prototype sample set.
- Database version 2 adds bill category/wallet columns via a non-destructive
  `onUpgrade` migration.

## Project structure

- `model/CategoryInfo.java`: prototype category keys, colours, icons, budgets
- `model/`: wallet, transaction, bill, debt and goal models
- `database/DatabaseHelper.java`: SQLite schema, seed data and queries
- `ui/MainActivity.java`: all five screens, quick-add sheet, onboarding, theme/lang
- `ui/Palette.java`: exact prototype light/dark colour roles
- `ui/I18n.java`: English and Bahasa Malaysia strings
- `ui/DonutChartView.java`, `ui/ProgressView.java`, `ui/LogoView.java`
