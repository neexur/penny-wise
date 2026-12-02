package pennywise;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Tab 1: enter transactions by hand or import a bank e-statement. */
public class RecordsPage implements Page {
    private final App app;
    private VBox root;
    private TextField descField, amountField, filterField;
    private ComboBox<String> typeCombo, catCombo;
    private DatePicker datePicker;
    private VBox listHolder;
    private Label status;

    public RecordsPage(App app) {
        this.app = app;
        build();
    }

    private void build() {
        root = new VBox(10);
        root.setPadding(new Insets(12));

        // ---- add form card ----
        VBox form = Ui.card(app.theme, "Add a transaction");

        descField = Ui.field(app.theme, "e.g. Lunch at cafe");
        amountField = Ui.field(app.theme, "e.g. 12.50");
        typeCombo = Ui.combo(app.theme, "Expense", "Income");
        catCombo = Ui.combo(app.theme, Store.CATEGORIES.toArray(new String[0]));
        typeCombo.getSelectionModel().select(0);
        catCombo.getSelectionModel().select(0);
        datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setMinHeight(44);
        datePicker.setStyle("-fx-background-color: " + Ui.hex(app.theme.bg) + ";"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: " + Ui.hex(app.theme.cardBorder) + ";"
                + "-fx-border-radius: 12;");

        typeCombo.getSelectionModel().selectedItemProperty().addListener((o, ov, nv) -> {
            boolean income = "Income".equals(nv);
            catCombo.getItems().setAll(income
                    ? FXCollections.observableArrayList("Salary", "Investment", "Other")
                    : FXCollections.observableArrayList(Store.CATEGORIES));
            catCombo.getSelectionModel().select(0);
        });

        form.getChildren().addAll(
                Ui.dim("Description", app.theme, 12), descField,
                Ui.dim("Amount (RM)", app.theme, 12), amountField,
                Ui.dim("Type", app.theme, 12), typeCombo,
                Ui.dim("Category", app.theme, 12), catCombo,
                Ui.dim("Date", app.theme, 12), datePicker);

        Button add = Ui.primary(app.theme, "Add transaction");
        add.setOnAction(e -> addTransaction());
        Button importBtn = Ui.secondary(app.theme, "Import bank e-statement");
        importBtn.setOnAction(e -> importStatement());
        form.getChildren().addAll(add, importBtn);

        status = Ui.dim(" ", app.theme, 12);
        form.getChildren().add(status);

        // ---- records list card ----
        VBox listCard = Ui.card(app.theme, "Your records");
        filterField = Ui.field(app.theme, "Search records…");
        filterField.textProperty().addListener((o, ov, nv) -> refreshList());
        listCard.getChildren().add(filterField);
        listHolder = new VBox(6);
        listCard.getChildren().add(listHolder);

        ScrollPane scroll = new ScrollPane(new VBox(10, form, listCard));
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        root.getChildren().add(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        refreshList();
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
        LocalDate date = datePicker.getValue() == null ? LocalDate.now() : datePicker.getValue();
        Transaction.Type type = "Income".equals(typeCombo.getSelectionModel().getSelectedItem())
                ? Transaction.Type.INCOME : Transaction.Type.EXPENSE;
        String cat = catCombo.getSelectionModel().getSelectedItem();
        if (cat == null) cat = "Other";
        Transaction t = app.store.add(date, type, cat, desc, amt);
        status.setText("Saved transaction #" + t.id + ".");
        descField.clear();
        amountField.clear();
        refreshList();
        app.dataChanged();
    }

    private void importStatement() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a bank e-statement (CSV or text)");
        java.io.File f = chooser.showOpenDialog(app.getStage());
        if (f == null) return;
        try {
            StatementParser.ImportReport rep =
                    StatementParser.importFile(app.store, f.toPath());
            status.setText(String.format(
                    "Imported %d line(s). Skipped %d duplicate(s), %d unreadable (headers/totals don't import).",
                    rep.added, rep.skipped, rep.unreadable));
            refreshList();
            app.dataChanged();
        } catch (Exception ex) {
            status.setText("Couldn't read that file: " + ex.getMessage());
        }
    }

    void refreshList() {
        listHolder.getChildren().clear();
        String q = filterField.getText() == null ? "" : filterField.getText().trim().toLowerCase();

        List<Transaction> sorted = new ArrayList<>(app.store.tx);
        sorted.sort((a, b) -> {
            int c = b.date.compareTo(a.date);
            if (c != 0) return c;
            return Long.compare(b.id, a.id);
        });

        for (Transaction t : sorted) {
            if (!q.isEmpty() && !t.description.toLowerCase().contains(q)
                    && !t.category.toLowerCase().contains(q)) continue;
            listHolder.getChildren().add(row(t));
        }
        if (listHolder.getChildren().isEmpty()) {
            Label empty = Ui.dim("No records yet.", app.theme, 13);
            listHolder.getChildren().add(empty);
        }
    }

    /** One row in the records list, with a working Delete button. */
    private HBox row(Transaction t) {
        HBox r = new HBox(10);
        r.setPadding(new Insets(8, 10, 8, 10));
        r.setStyle("-fx-background-color: " + Ui.hex(app.theme.bg) + ";"
                + "-fx-background-radius: 12;");

        VBox info = new VBox(2);
        Label desc = Ui.label(t.description, app.theme, javafx.scene.text.FontWeight.BOLD, 13);
        Label meta = Ui.dim(t.date + "  •  " + t.category + "  •  #" + t.id, app.theme, 11);
        info.getChildren().addAll(desc, meta);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        boolean income = t.type == Transaction.Type.INCOME;
        Label amt = Ui.label(Ui.money(app.theme, income ? t.amount : -t.amount),
                app.theme, javafx.scene.text.FontWeight.BOLD, 13);
        amt.setTextFill(income ? app.theme.green : app.theme.red);

        Button del = Ui.danger(app.theme, "Delete");
        del.setOnAction(e -> {
            app.store.delete(t.id);
            refreshList();
            app.dataChanged();
            status.setText("Deleted transaction #" + t.id + ".");
        });

        VBox right = new VBox(4, amt, del);
        right.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        r.getChildren().addAll(info, spacer, right);
        return r;
    }

    public VBox getRoot() { return root; }

    public void refresh() { refreshList(); }
}
