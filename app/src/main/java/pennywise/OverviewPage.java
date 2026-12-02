package pennywise;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.FontWeight;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Tab 3: the dashboard — totals, doughnut chart, averages, insights. */
public class OverviewPage implements Page {
    private final App app;
    private VBox root;
    private Label statTx, statAvg, statWeek, statTop;
    private CategoryChart catChart;
    private LineChart monthChart;
    private VBox insightBox;

    public OverviewPage(App app) {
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
        statTx = statCell(stats, 0, 0, "Transactions");
        statAvg = statCell(stats, 1, 0, "Avg per expense");
        statWeek = statCell(stats, 0, 1, "Weekly average");
        statTop = statCell(stats, 1, 1, "Top category");
        statsCard.getChildren().add(stats);

        VBox catCard = Ui.card(app.theme, "Spending by category");
        catChart = new CategoryChart();
        catCard.getChildren().add(catChart);

        VBox monthCard = Ui.card(app.theme, "Monthly spending");
        monthChart = new LineChart();
        monthCard.getChildren().add(monthChart);

        VBox insightCard = Ui.card(app.theme, "Insights");
        insightBox = new VBox(8);
        insightCard.getChildren().add(insightBox);

        VBox content = new VBox(10, statsCard, catCard, monthCard, insightCard);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        root.getChildren().add(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
    }

    private Label statCell(GridPane stats, int col, int row, String title) {
        Label t = Ui.dim(title, app.theme, 11);
        Label v = Ui.label("—", app.theme, FontWeight.BOLD, 16);
        v.setTextFill(app.theme.accent);
        stats.add(t, col, row * 2);
        stats.add(v, col, row * 2 + 1);
        return v;
    }

    private void addInsight(javafx.scene.paint.Color color, String text) {
        HBox line = new HBox(8);
        line.setAlignment(Pos.TOP_LEFT);
        Region d = new Region();
        d.setMinSize(8, 8);
        d.setMaxSize(8, 8);
        d.setStyle("-fx-background-color: " + Ui.hex(color) + "; -fx-background-radius: 4;");
        Label l = Ui.label(text, app.theme, FontWeight.NORMAL, 12.5);
        line.getChildren().addAll(d, l);
        insightBox.getChildren().add(line);
    }

    public void refresh() {
        Store s = app.store;
        statTx.setText(String.valueOf(s.tx.size()));
        long expCount = s.tx.stream().filter(t -> t.type == Transaction.Type.EXPENSE).count();
        statAvg.setText(expCount > 0 ? Ui.money(app.theme, s.expenses() / expCount) : "—");
        statWeek.setText(Ui.money(app.theme, s.dailyBurn() * 7));
        Map<String, Double> cats = s.expensesByCategory();
        statTop.setText(cats.isEmpty() ? "—" : cats.keySet().iterator().next());
        catChart.setData(cats, app.theme);

        java.util.TreeMap<String, Double> months = new java.util.TreeMap<>();
        for (Transaction t : s.tx) {
            if (t.type != Transaction.Type.EXPENSE) continue;
            months.merge(t.date.toString().substring(0, 7), t.amount, Double::sum);
        }
        List<double[]> pts = new ArrayList<>();
        for (var e : months.entrySet()) {
            pts.add(new double[]{
                    java.time.YearMonth.parse(e.getKey()).atDay(1).toEpochDay(), e.getValue()});
        }
        monthChart.setData(pts, "Total spent per month", app.theme);

        insightBox.getChildren().clear();
        if (s.tx.isEmpty()) {
            addInsight(app.theme.textDim, "Nothing to summarise yet. Add records on the "
                    + "Records tab, or import a bank e-statement.");
        } else {
            Transaction big = null;
            for (Transaction t : s.tx) {
                if (t.type == Transaction.Type.EXPENSE && (big == null || t.amount > big.amount))
                    big = t;
            }
            if (big != null) {
                addInsight(app.theme.red, String.format(
                        "Biggest single expense: %s (%s) — %s on %s.",
                        big.description, big.category, Ui.money(app.theme, big.amount), big.date));
            }
            if (!cats.isEmpty()) {
                double total = s.expenses();
                StringBuilder sb = new StringBuilder("Spending mix: ");
                int i = 0;
                for (var e : cats.entrySet()) {
                    if (i++ > 0) sb.append(", ");
                    sb.append(e.getKey()).append(String.format(" %.0f%%",
                            100 * e.getValue() / total));
                }
                addInsight(app.theme.accent, sb.toString());
            }
            double savingsRate = s.income() > 0 ? 100 * s.net() / s.income() : 0;
            addInsight(savingsRate >= 20 ? app.theme.green
                            : savingsRate >= 0 ? app.theme.accent : app.theme.red,
                    String.format("You keep %.0f%% of what you earn. Aim for 20%% or more.",
                            savingsRate));
            addInsight(app.theme.textDim, String.format(
                    "Weekly average " + Ui.money(app.theme, s.dailyBurn() * 7)
                            + ", monthly about " + Ui.money(app.theme, s.dailyBurn() * 30) + "."));
        }
    }

    public VBox getRoot() { return root; }
}
