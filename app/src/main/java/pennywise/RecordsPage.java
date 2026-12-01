package pennywise;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

/** Page 1: enter transactions by hand or import a bank e-statement. */
public class RecordsPage extends JPanel {
    private final App app;
    private final JTextField descField, amountField, filterField;
    private final JComboBox<String> typeCombo, catCombo;
    private final JSpinner dateSpinner;
    private final DefaultTableModel model;
    private final JLabel status;
    private final JTable table;

    public RecordsPage(App app) {
        this.app = app;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        // ---------- form ----------
        JPanel formCard = Ui.card(app.theme, "Add a transaction");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        descField = Ui.field(app.theme, "");
        amountField = Ui.field(app.theme, "");
        typeCombo = Ui.combo(app.theme, new String[]{"Expense", "Income"});
        catCombo = Ui.combo(app.theme, Store.CATEGORIES.toArray(new String[0]));
        SpinnerDateModel dm = new SpinnerDateModel();
        dateSpinner = new JSpinner(dm);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        dateSpinner.setFont(Theme.font(Font.PLAIN, 13));
        dateSpinner.setValue(new java.util.Date());

        typeCombo.addActionListener(e -> refreshCategories());

        String[] labels = {"Description", "Amount (RM)", "Type", "Category", "Date"};
        JComponent[] fields = {descField, amountField, typeCombo, catCombo, dateSpinner};
        for (int i = 0; i < labels.length; i++) {
            gc.gridx = 0; gc.gridy = i; gc.weightx = 0;
            form.add(Ui.dim(app.theme, labels[i], 12.5f), gc);
            gc.gridx = 1; gc.weightx = 1;
            form.add(fields[i], gc);
        }

        JButton add = Ui.button(app.theme, "Add transaction", true);
        add.addActionListener(e -> addTransaction());
        JButton browse = Ui.button(app.theme, "Import bank e-statement", false);
        browse.addActionListener(e -> importStatement());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(add);
        buttons.add(browse);

        gc.gridx = 0; gc.gridy = labels.length; gc.gridwidth = 2; gc.weightx = 1;
        form.add(buttons, gc);

        status = Ui.dim(app.theme, " ", 12f);
        gc.gridx = 0; gc.gridy = labels.length + 1;
        form.add(status, gc);
        formCard.add(form, BorderLayout.CENTER);

        // ---------- table ----------
        JPanel tableCard = Ui.card(app.theme, "Your records");
        model = new DefaultTableModel(new Object[]{"ID", "Date", "Description", "Type",
                "Category", "Amount (RM)", ""}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Ui.styleTable(table, app.theme);
        table.getColumnModel().getColumn(6).setPreferredWidth(60);
        refreshTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(app.theme.card);
        scroll.setOpaque(false);

        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);
        topRow.add(Ui.dim(app.theme, "Click a row's Remove to delete it", 12f), BorderLayout.WEST);
        filterField = Ui.field(app.theme, "");
        filterField.setToolTipText("Type to filter by description or category");
        filterField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
        });
        JPanel filterWrap = new JPanel(new BorderLayout());
        filterWrap.setOpaque(false);
        filterWrap.setPreferredSize(new Dimension(260, 30));
        filterWrap.add(filterField, BorderLayout.CENTER);
        topRow.add(filterWrap, BorderLayout.EAST);

        tableCard.add(topRow, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);

        add(formCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    private void refreshCategories() {
        boolean income = typeCombo.getSelectedIndex() == 1;
        String[] cats = income
                ? new String[]{"Salary", "Investment", "Other"}
                : Store.CATEGORIES.toArray(new String[0]);
        catCombo.removeAllItems();
        for (String c : cats) catCombo.addItem(c);
    }

    private void addTransaction() {
        String desc = descField.getText().trim();
        String amtS = amountField.getText().trim();
        if (desc.isEmpty()) { status.setText("Please write a description."); return; }
        double amt;
        try {
            amt = Double.parseDouble(amtS.replace(",", ""));
            if (amt <= 0) throw new NumberFormatException();
        } catch (Exception e) {
            status.setText("Amount must be a positive number, e.g. 12.50");
            return;
        }
        java.util.Date d = (java.util.Date) dateSpinner.getValue();
        LocalDate date = d.toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        Transaction.Type type = typeCombo.getSelectedIndex() == 1
                ? Transaction.Type.INCOME : Transaction.Type.EXPENSE;
        String cat = (String) catCombo.getSelectedItem();
        Transaction t = app.store.add(date, type, cat, desc, amt);
        status.setText("Saved transaction #" + t.id + ".");
        descField.setText("");
        amountField.setText("");
        refreshTable();
        app.dataChanged();
    }

    private void importStatement() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a bank e-statement (CSV or text)");
        int r = chooser.showOpenDialog(this);
        if (r != JFileChooser.APPROVE_OPTION) return;
        File f = chooser.getSelectedFile();
        try {
            StatementParser.ImportReport rep =
                    StatementParser.importFile(app.store, f.toPath());
            String msg = String.format("Imported %d statement line(s). Skipped %d duplicate(s), "
                            + "%d unreadable line(s) (headers and totals don't import).",
                    rep.added, rep.skipped, rep.unreadable);
            status.setText(msg);
            refreshTable();
            app.dataChanged();
        } catch (Exception ex) {
            status.setText("Couldn't read that file: " + ex.getMessage());
        }
    }

    private void refreshTable() {
        String q = filterField == null ? "" : filterField.getText().trim().toLowerCase();
        model.setRowCount(0);
        List<Transaction> sorted = new java.util.ArrayList<>(app.store.tx);
        sorted.sort((a, b) -> {
            int c = b.date.compareTo(a.date);
            if (c != 0) return c;
            return Long.compare(b.id, a.id);
        });
        for (Transaction t : sorted) {
            if (!q.isEmpty() && !t.description.toLowerCase().contains(q)
                    && !t.category.toLowerCase().contains(q)) continue;
            model.addRow(new Object[]{
                    t.id, t.date, t.description,
                    t.type == Transaction.Type.INCOME ? "Income" : "Expense",
                    t.category, String.format("%,.2f", t.amount), "Remove"
            });
        }
    }

    /** Called when a Remove button is clicked in the table. */
    void removeById(long id) {
        app.store.delete(id);
        refreshTable();
        app.dataChanged();
    }

    public void refresh() {
        refreshTable();
        status.setText(" ");
    }

    public void applyTheme(Theme th) {
        // Theme changes rebuild the whole window, so nothing to do here.
    }
}
