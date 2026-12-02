# PennyWise — Financial Tracker

A financial tracker built in **pure Java**, now with a **mobile-first JavaFX
UI**: a phone-shaped window (414×896) with a bottom tab bar like a real app,
built for thumbs. It runs anywhere a Java runtime is installed.

## The four tabs

1. **Records** — add transactions (description, amount, expense/income,
   category, date) or import a bank e-statement (CSV/text) which auto-fills
   the records; duplicate lines are skipped. Every record has a working
   **Delete** button.
2. **Balance** — current balance, income, spending, a line chart of your
   money over time, savings goal, and plain-English advice.
3. **Overview** — dashboard: totals, doughnut chart of spending by category,
   monthly spending chart, weekly/monthly averages, insights.
4. **Profile** — display name, app theme (applies instantly), currency,
   reminders toggle, delete-all danger zone.

## Build & run

```
java -jar target\PennyWise.jar
```

To rebuild (a copy of Maven is bundled in `maven/`; `mvn` also works):

```
build.bat      (runs: mvn -DskipTests clean package)
```

The build pulls **JavaFX 21** from Maven Central and packs it inside the jar,
so the single jar runs on any machine with Java 21+ — no separate JavaFX
install. For phones specifically: the same code compiles to Android via
**Gluon Mobile** (`client-maven-plugin`) — the UI is already mobile-first.

## Where's the source code?

All source lives in **`src/main/java/pennywise/`**:

| File | What it is |
|------|------------|
| `Main.java` | entry point (parses --screenshot, starts JavaFX) |
| `App.java` | the phone-shaped shell: header, tab bar, tab switching, screenshot mode |
| `Page.java` | small interface every tab implements |
| `RecordsPage` / `BalancePage` / `OverviewPage` / `ProfilePage` | the four tabs |
| `Transaction.java` / `Store.java` | the data: one money movement, and saving/loading all |
| `StatementParser.java` | reads bank e-statements into records |
| `LineChart.java` / `CategoryChart.java` | charts drawn on JavaFX Canvas |
| `Theme.java` / `Ui.java` | colours/themes and shared mobile-style UI helpers |

## Screenshot mode (used by automated checks)

```
java -jar target\PennyWise.jar --screenshot shots/now.png
```

Opens without stealing focus, waits for the UI to settle, saves a picture of
the window to the file and exits. Check data is isolated in
`build/pennywise-data/` so it never touches your real records.
