# PennyWise — Financial Tracker

A financial tracker built in **pure Java** (Java Swing, no external libraries),
exactly as the project assignment asks. It runs anywhere a Java runtime is
installed — Windows, macOS, Linux.

Builds with **Maven** (a copy is bundled in `maven/`, so nothing extra to
install). `mvn.exe` in this folder is a tiny forwarder to that bundled Maven,
so `mvn` works here even with nothing installed — `build.bat` uses it and
produces `target/PennyWise.jar`.

## The four pages

1. **Records** — add transactions one by one (ID, description, expense/income,
   category, date) or import a bank e-statement (CSV or text) which fills the
   records in automatically. Duplicate lines are skipped, headers and totals
   are ignored. Every record can be removed.
2. **Balance** — your current balance, income and spending, a line chart of the
   balance over time, a savings goal, and plain-English advice (spending pace,
   how long the money lasts, what to trim).
3. **Overview** — a dashboard: totals, average per transaction, weekly and
   monthly averages, a doughnut chart of spending by category, monthly
   spending chart and insights (biggest expense, savings rate…).
4. **Profile** — display name, app theme (two dark, two light), currency
   symbol, reminders toggle, and a "delete all records" danger zone.

## Build & run

Run the built jar from a terminal in this folder:

```
java -jar target\PennyWise.jar
```

To rebuild from source (needs a JDK; Maven is bundled in `maven/`):

```
build.bat        (or: maven\apache-maven-3.9.9\bin\mvn -DskipTests package)
```

Source lives in `src/main/java/pennywise/`. Your data is saved in your user
folder under `.pennywise/` (transactions.csv + settings.txt) and survives
restarts.

## Where's the source code?

All 13 source files live in **`src/main/java/pennywise/`** inside this
project folder:

| File | What it is |
|------|------------|
| `Main.java` | the entry point (starts the app) |
| `App.java` | the main window: sidebar + the four pages |
| `RecordsPage.java` / `BalancePage.java` / `OverviewPage.java` / `ProfilePage.java` | the four pages from the assignment |
| `Transaction.java` / `Store.java` | the data: one money movement, and saving/loading all of them |
| `StatementParser.java` | reads bank e-statements into records |
| `LineChart.java` / `CategoryChart.java` | the charts, drawn from scratch with plain Java 2D |
| `Theme.java` / `Ui.java` | colours/themes and shared UI helpers |

Open any of them in a text editor (Notepad works; VS Code is nicer) — it's
plain Java with no hidden files.

## Screenshot mode (used by automated checks)

```
java -jar target\PennyWise.jar --screenshot shots/now.png
```

Opens the window without taking focus, draws about 120 frames, saves a picture
of the window to the file and exits.
