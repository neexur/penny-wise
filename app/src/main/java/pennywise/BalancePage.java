package pennywise;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Page 2: current money, the timeline chart, and advice for the future. */
public class BalancePage extends JPanel {
    private final App app;
    private final JLabel balanceValue, incomeValue, expenseValue, goalValue, goalText;
    private final LineChart chart;
    private final JPanel advicePanel;
    private final JTextField goalField;
    private final JLabel runwayValue;

    public BalancePage(App app) {
        this.app = app;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        // ---------- top stat cards ----------
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        balanceValue = bigStat(stats, "Current balance", app.theme.accent);
        incomeValue = bigStat(stats, "Total income", app.theme.green);
        expenseValue = bigStat(stats, "Total spending", app.theme.red);
        runwayValue = bigStat(stats, "Money left / day of data", app.theme.accent);

        // ---------- chart ----------
        chart = new LineChart();

        // ---------- advice ----------
        advicePanel = new JPanel();
        advicePanel.setLayout(new BoxLayout(advicePanel, BoxLayout.Y_AXIS));
        advicePanel.setOpaque(false);

        JPanel bottom = new JPanel(new BorderLayout(14, 0));
        bottom.setOpaque(false);

        JPanel adviceCard = Ui.card(app.theme, "Advice for your next decisions (future)");
        JScrollPane adviceScroll = new JScrollPane(advicePanel);
        adviceScroll.setBorder(null);
        adviceScroll.setOpaque(false);
        adviceScroll.getViewport().setOpaque(false);
        adviceScroll.setPreferredSize(new Dimension(320, 220));
        adviceCard.add(adviceScroll, BorderLayout.CENTER);
        bottom.add(adviceCard, BorderLayout.EAST);

        JPanel chartCard = Ui.card(app.theme, "Your money over time");
        chartCard.add(chart, BorderLayout.CENTER);
        bottom.add(chartCard, BorderLayout.CENTER);

        // ---------- savings goal ----------
        JPanel goalCard = Ui.card(app.theme, "Savings goal");
        JPanel goalRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        goalRow.setOpaque(false);
        goalValue = Ui.label(app.theme, "", Font.BOLD, 15, app.theme.accent);
        goalText = Ui.dim(app.theme, " ", 12f);
        goalRow.add(goalValue);
        goalRow.add(goalText);
        goalField = Ui.field(app.theme, String.valueOf((int) app.store.savingsGoal));
        goalField.setPreferredSize(new Dimension(110, 30));
        goalField.setToolTipText("Set a savings goal in RM");
        JButton setGoal = Ui.button(app.theme, "Set goal", false);
        setGoal.addActionListener(e -> {
            try {
                app.store.savingsGoal = Double.parseDouble(goalField.getText().trim());
                app.store.save();
                refresh();
            } catch (Exception ex) {
                goalText.setText("Enter a number, e.g. 5000");
            }
        });
        goalRow.add(goalField);
        goalRow.add(setGoal);
        goalCard.add(goalRow, BorderLayout.CENTER);

        add(stats, BorderLayout.NORTH);
        add(bottom, BorderLayout.CENTER);
        add(goalCard, BorderLayout.SOUTH);

        refresh();
    }

    private JLabel bigStat(JPanel parent, String title, Color color) {
        JPanel card = Ui.card(app.theme, null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel t = Ui.dim(app.theme, title, 12f);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel v = Ui.label(app.theme, "RM0.00", Font.BOLD, 20, color);
        v.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(t);
        card.add(Box.createVerticalStrut(4));
        card.add(v);
        parent.add(card);
        return v;
    }

    private void addAdvice(Color dot, String text) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        JPanel dotP = new JPanel();
        dotP.setBackground(dot);
        dotP.setPreferredSize(new Dimension(8, 8));
        dotP.setBorder(null);
        row.add(dotP, BorderLayout.WEST);
        JLabel l = new JLabel("<html><div style='width:250px'>" + text + "</div></html>");
        l.setForeground(app.theme.text);
        l.setFont(Theme.font(Font.PLAIN, 12.5f));
        row.add(l, BorderLayout.CENTER);
        advicePanel.add(row);
    }

    public void refresh() {
        Store s = app.store;
        balanceValue.setText(app.money(s.net()));
        incomeValue.setText(app.money(s.income()));
        expenseValue.setText(app.money(s.expenses()));
        long days = daysOfData();
        runwayValue.setText(days > 0 ? app.money(s.net() / days) : "—");
        balanceValue.setForeground(s.net() >= 0 ? app.theme.green : app.theme.red);
        chart.setData(s.balanceTimeline(), "Balance after every transaction", app.theme);

        double goal = s.savingsGoal;
        double net = s.net();
        goalValue.setText(app.money(net) + " of " + app.money(goal));
        double pct = goal > 0 ? Math.min(100, 100 * net / goal) : 0;
        goalText.setText(String.format("— %.0f%% of the goal reached", pct));

        advicePanel.removeAll();
        if (s.tx.isEmpty()) {
            addAdvice(app.theme.textDim, "Add a few transactions and this page will "
                    + "start giving you advice.");
        } else {
            double daily = s.dailyBurn();
            if (daily > 0) {
                double daysLeft = net / daily;
                addAdvice(app.theme.green, String.format(
                        "You spend about " + app.money(daily) + " a day. At this pace your "
                        + "money lasts about %s more.", daysLeft >= 10000 ? "forever" :
                        String.format("%,.0f days", daysLeft)));
            }
            var cats = s.expensesByCategory();
            if (!cats.isEmpty()) {
                String top = cats.keySet().iterator().next();
                double share = 100 * cats.get(top) / Math.max(1, s.expenses());
                addAdvice(app.theme.accent, String.format(
                        "Your biggest spending is %s (%.0f%% of everything you spend). "
                        + "Trim it to boost your savings.", top, share));
            }
            if (net < 0) {
                addAdvice(app.theme.red, "You are spending more than you earn. "
                        + "Start by cutting the largest category above.");
            } else if (net >= goal) {
                addAdvice(app.theme.green, "Goal reached! Consider moving the surplus "
                        + "into savings or an investment.");
            } else {
                addAdvice(app.theme.textDim, String.format(
                        "Saving " + app.money(Math.max(1, goal - net) / 30) + " a day gets you "
                        + "to your goal in about a month."));
            }
        }
        advicePanel.revalidate();
        advicePanel.repaint();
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

    public void applyTheme(Theme th) {}
}
