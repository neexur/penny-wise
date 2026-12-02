package pennywise;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.FontWeight;

/** Tab 2: current money, the timeline chart, and advice. */
public class BalancePage implements Page {
    private final App app;
    private VBox root;
    private Label balanceValue, incomeValue, expenseValue, runwayValue;
    private LineChart chart;
    private VBox adviceBox;
    private TextField goalField;
    private Label goalValue, goalText;

    public BalancePage(App app) {
        this.app = app;
        build();
        refresh();
    }

    private void build() {
        root = new VBox(10);
        root.setPadding(new Insets(12));

        VBox statsCard = Ui.card(app.theme, null);
        GridPane stats = new GridPane();
        stats.setHgap(10);
        stats.setVgap(10);
        balanceValue = statCell(stats, 0, 0, "Current balance");
        incomeValue = statCell(stats, 1, 0, "Income");
        expenseValue = statCell(stats, 0, 1, "Spending");
        runwayValue = statCell(stats, 1, 1, "Per day of data");
        statsCard.getChildren().add(stats);

        VBox chartCard = Ui.card(app.theme, "Your money over time");
        chart = new LineChart();
        chartCard.getChildren().add(chart);

        VBox adviceCard = Ui.card(app.theme, "Advice for your next decisions");
        adviceBox = new VBox(8);
        adviceCard.getChildren().add(adviceBox);

        VBox goalCard = Ui.card(app.theme, "Savings goal");
        HBox goalRow = new HBox(8);
        goalRow.setAlignment(Pos.CENTER_LEFT);
        goalValue = Ui.label(" ", app.theme, FontWeight.BOLD, 15);
        goalValue.setTextFill(app.theme.accent);
        goalText = Ui.dim(" ", app.theme, 12);
        goalField = Ui.field(app.theme, "5000");
        goalField.setPrefWidth(100);
        Button setGoal = Ui.secondary(app.theme, "Set");
        setGoal.setMaxWidth(80);
        setGoal.setOnAction(e -> {
            try {
                app.store.savingsGoal = Double.parseDouble(goalField.getText().trim());
                app.store.save();
                refresh();
            } catch (Exception ex) {
                goalText.setText("Enter a number, e.g. 5000");
            }
        });
        goalRow.getChildren().addAll(goalField, setGoal, goalValue, goalText);
        goalCard.getChildren().add(goalRow);

        VBox content = new VBox(10, statsCard, chartCard, adviceCard, goalCard);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        root.getChildren().add(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
    }

    private Label statCell(GridPane stats, int col, int row, String title) {
        Label t = Ui.dim(title, app.theme, 11);
        Label v = Ui.label("RM0.00", app.theme, FontWeight.BOLD, 16);
        stats.add(t, col, row * 2);
        stats.add(v, col, row * 2 + 1);
        return v;
    }

    private void addAdvice(javafx.scene.paint.Color dot, String text) {
        HBox line = new HBox(8);
        line.setAlignment(Pos.TOP_LEFT);
        Region d = new Region();
        d.setMinSize(8, 8);
        d.setMaxSize(8, 8);
        d.setStyle("-fx-background-color: " + Ui.hex(dot) + "; -fx-background-radius: 4;");
        Label l = Ui.label(text, app.theme, FontWeight.NORMAL, 12.5);
        line.getChildren().addAll(d, l);
        adviceBox.getChildren().add(line);
    }

    public void refresh() {
        Store s = app.store;
        balanceValue.setText(Ui.money(app.theme, s.net()));
        balanceValue.setTextFill(s.net() >= 0 ? app.theme.green : app.theme.red);
        incomeValue.setText(Ui.money(app.theme, s.income()));
        incomeValue.setTextFill(app.theme.green);
        expenseValue.setText(Ui.money(app.theme, s.expenses()));
        expenseValue.setTextFill(app.theme.red);
        long days = daysOfData();
        runwayValue.setText(days > 0 ? Ui.money(app.theme, s.net() / days) : "—");
        runwayValue.setTextFill(app.theme.accent);

        chart.setData(s.balanceTimeline(), "Balance after every transaction", app.theme);

        double goal = s.savingsGoal;
        double net = s.net();
        goalValue.setText(Ui.money(app.theme, net) + " of " + Ui.money(app.theme, goal));
        double pct = goal > 0 ? Math.min(100, 100 * net / goal) : 0;
        goalText.setText(String.format("— %.0f%% of the goal", pct));
        if (goalField.getText() == null || goalField.getText().isBlank())
            goalField.setText(String.valueOf((int) goal));

        adviceBox.getChildren().clear();
        if (s.tx.isEmpty()) {
            addAdvice(app.theme.textDim, "Add a few transactions and this page will "
                    + "start giving you advice.");
        } else {
            double daily = s.dailyBurn();
            if (daily > 0) {
                double daysLeft = net / daily;
                addAdvice(app.theme.green, String.format(
                        "You spend about " + Ui.money(app.theme, daily) + " a day. At this pace "
                        + "your money lasts about %s more.",
                        daysLeft >= 10000 ? "forever" : String.format("%,.0f days", daysLeft)));
            }
            var cats = s.expensesByCategory();
            if (!cats.isEmpty()) {
                String top = cats.keySet().iterator().next();
                double share = 100 * cats.get(top) / Math.max(1, s.expenses());
                addAdvice(app.theme.accent, String.format(
                        "Biggest spending: %s (%.0f%% of everything you spend). "
                        + "Trim it to boost your savings.", top, share));
            }
            if (net < 0) {
                addAdvice(app.theme.red, "You are spending more than you earn. "
                        + "Start by cutting the largest category above.");
            } else if (net >= goal) {
                addAdvice(app.theme.green, "Goal reached! Consider moving the surplus "
                        + "into savings or an investment.");
            } else {
                addAdvice(app.theme.textDim, "Saving "
                        + Ui.money(app.theme, Math.max(1, goal - net) / 30)
                        + " a day gets you to your goal in about a month.");
            }
        }
    }

    private long daysOfData() {
        java.time.LocalDate min = null, max = null;
        for (Transaction t : app.store.tx) {
            if (min == null || t.date.isBefore(min)) min = t.date;
            if (max == null || t.date.isAfter(max)) max = t.date;
        }
        if (min == null) return 0;
        return Math.max(1, max.toEpochDay() - min.toEpochDay() + 1);
    }

    public VBox getRoot() { return root; }
}
