package pennywise;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

/** Page 3: the dashboard — totals, category doughnut, averages and insights. */
public class OverviewPage extends JPanel {
    private final App app;
    private final CategoryChart catChart;
    private final LineChart monthChart;
    private final JPanel insightPanel;
    private final JLabel statTx, statAvg, statWeek, statTop, statBiggest;

    public OverviewPage(App app) {
        this.app = app;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        // stat cards
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        statTx = bigStat(stats, "Transactions");
        statAvg = bigStat(stats, "Average per transaction");
        statWeek = bigStat(stats, "Weekly average spend");
        statTop = bigStat(stats, "Top category");

        // charts
        JPanel charts = new JPanel(new GridLayout(1, 2, 12, 0));
        charts.setOpaque(false);
        JPanel ringCard = Ui.card(app.theme, "Spending by category");
        catChart = new CategoryChart();
        ringCard.add(catChart, BorderLayout.CENTER);
        JPanel lineCard = Ui.card(app.theme, "Monthly spending");
        monthChart = new LineChart();
        lineCard.add(monthChart, BorderLayout.CENTER);
        charts.add(ringCard);
        charts.add(lineCard);

        // insights
        JPanel insightCard = Ui.card(app.theme, "Insights");
        insightPanel = new JPanel();
        insightPanel.setLayout(new BoxLayout(insightPanel, BoxLayout.Y_AXIS));
        insightPanel.setOpaque(false);
        insightCard.add(insightPanel, BorderLayout.CENTER);

        statBiggest = Ui.dim(app.theme, " ", 12f);

        add(stats, BorderLayout.NORTH);
        add(charts, BorderLayout.CENTER);
        add(insightCard, BorderLayout.SOUTH);

        refresh();
    }

    private JLabel bigStat(JPanel parent, String title) {
        JPanel card = Ui.card(app.theme, null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel t = Ui.dim(app.theme, title, 12f);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel v = Ui.label(app.theme, "—", Font.BOLD, 18, app.theme.accent);
        v.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(t);
        card.add(Box.createVerticalStrut(4));
        card.add(v);
        parent.add(card);
        return v;
    }

    private void addInsight(Color dot, String text) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        JPanel dotP = new JPanel();
        dotP.setBackground(dot);
        dotP.setPreferredSize(new Dimension(8, 8));
        row.add(dotP, BorderLayout.WEST);
        JLabel l = new JLabel("<html><div style='width:520px'>" + text + "</div></html>");
        l.setForeground(app.theme.text);
        l.setFont(Theme.font(Font.PLAIN, 12.5f));
        row.add(l, BorderLayout.CENTER);
        insightPanel.add(row);
    }

    public void refresh() {
        Store s = app.store;
        statTx.setText(String.valueOf(s.tx.size()));
        int n = s.tx.size();
        statAvg.setText(n > 0 ? app.money(s.expenses() / Math.max(1,
                (int) s.tx.stream().filter(t -> t.type == Transaction.Type.EXPENSE).count()))
                : "—");
        statWeek.setText(app.money(s.dailyBurn() * 7));
        Map<String, Double> cats = s.expensesByCategory();
        statTop.setText(cats.isEmpty() ? "—" : cats.keySet().iterator().next());
        catChart.setData(cats, app.theme);

        // monthly spending bars as a line chart (each month's total expenses)
        java.util.TreeMap<String, Double> months = new java.util.TreeMap<>();
        for (Transaction t : s.tx) {
            if (t.type != Transaction.Type.EXPENSE) continue;
            String key = t.date.toString().substring(0, 7); // yyyy-MM
            months.merge(key, t.amount, Double::sum);
        }
        List<double[]> pts = new java.util.ArrayList<>();
        for (var e : months.entrySet()) {
            java.time.YearMonth ym = java.time.YearMonth.parse(e.getKey());
            pts.add(new double[]{ ym.atDay(1).toEpochDay(), e.getValue() });
        }
        monthChart.setData(pts, "Total spent per month", app.theme);

        insightPanel.removeAll();
        if (s.tx.isEmpty()) {
            addInsight(app.theme.textDim, "Nothing to summarise yet. Add records on the "
                    + "Records page, or import a bank e-statement.");
        } else {
            // biggest single expense
            Transaction big = null;
            for (Transaction t : s.tx) {
                if (t.type == Transaction.Type.EXPENSE && (big == null || t.amount > big.amount)) big = t;
            }
            if (big != null) {
                addInsight(app.theme.red, String.format(
                        "Biggest single expense: %s (%s) — %s on %s.",
                        big.description, big.category, app.money(big.amount), big.date));
            }
            if (!cats.isEmpty()) {
                double total = s.expenses();
                StringBuilder sb = new StringBuilder("Spending mix: ");
                int i = 0;
                for (var e : cats.entrySet()) {
                    if (i++ > 0) sb.append(", ");
                    sb.append(e.getKey()).append(String.format(" %.0f%%", 100 * e.getValue() / total));
                }
                addInsight(app.theme.accent, sb.toString());
            }
            double savingsRate = s.income() > 0 ? 100 * s.net() / s.income() : 0;
            addInsight(savingsRate >= 20 ? app.theme.green
                            : savingsRate >= 0 ? app.theme.accent : app.theme.red,
                    String.format("You keep %.0f%% of what you earn. Aim for 20%% or more.",
                            savingsRate));
            addInsight(app.theme.textDim, String.format(
                    "Weekly average " + app.money(s.dailyBurn() * 7) + ", monthly average about "
                            + app.money(s.dailyBurn() * 30) + "."));
        }
        insightPanel.revalidate();
        insightPanel.repaint();
    }

    public void applyTheme(Theme th) {}
}
