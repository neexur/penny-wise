package pennywise;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.FontWeight;
import java.util.ArrayList;
import java.util.List;

/** Tab 4: settings — name, theme, currency, data reset. */
public class ProfilePage implements Page {
    private final App app;
    private VBox root;
    private TextField nameField;
    private ComboBox<String> themeCombo, currencyCombo;
    private CheckBox notificationsCheck, soundsCheck;
    private Label hello, saved;

    public ProfilePage(App app) {
        this.app = app;
        build();
    }

    private void build() {
        root = new VBox(10);
        root.setPadding(new Insets(12));

        VBox card = Ui.card(app.theme, "Your profile & app settings");

        hello = Ui.label("Hello, " + app.store.userName + "!", app.theme, FontWeight.BOLD, 17);
        hello.setTextFill(app.theme.accent);
        card.getChildren().add(hello);

        nameField = Ui.field(app.theme, app.store.userName);
        Button save = Ui.primary(app.theme, "Save name");
        save.setOnAction(e -> {
            String n = nameField.getText().trim();
            if (!n.isEmpty()) {
                app.store.userName = n;
                app.store.save();
                hello.setText("Hello, " + n + "!");
                saved.setText("Saved!");
                app.refreshTitle();
            }
        });
        card.getChildren().addAll(Ui.dim("Display name", app.theme, 12), nameField, save);

        saved = Ui.dim(" ", app.theme, 12);
        card.getChildren().add(saved);

        themeCombo = Ui.combo(app.theme, themeNames());
        themeCombo.getSelectionModel().select(Math.max(0, app.store.themeIndex));
        themeCombo.getSelectionModel().selectedItemProperty().addListener((o, ov, nv) -> {
            int i = themeCombo.getSelectionModel().getSelectedIndex();
            if (i >= 0 && i != app.store.themeIndex) {
                app.store.themeIndex = i;
                app.store.save();
                app.themeChanged();
            }
        });
        card.getChildren().addAll(Ui.dim("App theme (applies instantly)", app.theme, 12), themeCombo);

        currencyCombo = Ui.combo(app.theme, "RM", "$", "€", "£");
        currencyCombo.getSelectionModel().select(app.store.currency);
        currencyCombo.getSelectionModel().selectedItemProperty().addListener((o, ov, nv) -> {
            app.store.currency = nv;
            app.store.save();
            app.dataChanged();
        });
        card.getChildren().addAll(Ui.dim("Currency symbol", app.theme, 12), currencyCombo);

        notificationsCheck = new CheckBox("Remind me to record my spending");
        soundsCheck = new CheckBox("Play a sound when a record is saved");
        for (CheckBox c : new CheckBox[]{notificationsCheck, soundsCheck}) {
            c.setTextFill(app.theme.text);
            c.setStyle("-fx-text-fill: " + Ui.hex(app.theme.text) + ";");
        }
        card.getChildren().addAll(notificationsCheck, soundsCheck);

        Separator sep = new Separator();
        card.getChildren().add(sep);

        Label danger = Ui.label("Danger zone", app.theme, FontWeight.BOLD, 13);
        danger.setTextFill(app.theme.red);
        card.getChildren().add(danger);

        Button reset = Ui.danger(app.theme, "Delete all records");
        reset.setFont(javafx.scene.text.Font.font("Segoe UI", FontWeight.BOLD, 14));
        reset.setMinHeight(44);
        reset.setMaxWidth(Double.MAX_VALUE);
        reset.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete every transaction? This cannot be undone.",
                    ButtonType.YES, ButtonType.NO);
            alert.setHeaderText("Delete all records");
            alert.setTitle("PennyWise");
            java.util.Optional<ButtonType> r = alert.showAndWait();
            if (r.isPresent() && r.get() == ButtonType.YES) {
                app.store.tx.clear();
                app.store.save();
                app.dataChanged();
                saved.setText("All records deleted.");
            }
        });
        card.getChildren().add(reset);

        // plain-string settings row label, kept identical to the swing version
        card.getChildren().add(Ui.dim(" ", app.theme, 1));

        VBox about = Ui.card(app.theme, "About PennyWise");
        Label aboutText = Ui.label(
                "PennyWise — a pure-Java financial tracker.\n"
                + "JavaFX mobile-style UI, no external libraries beyond JavaFX.\n"
                + "Source code: src/main/java/pennywise/ — 12 files, one class each.",
                app.theme, FontWeight.NORMAL, 12);
        aboutText.setTextFill(app.theme.textDim);
        about.getChildren().add(aboutText);

        VBox content = new VBox(10, card, about);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        root.getChildren().add(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
    }

    private String[] themeNames() {
        List<String> names = new ArrayList<>();
        for (Theme t : Theme.all()) names.add(t.name);
        return names.toArray(new String[0]);
    }

    public void refresh() {
        hello.setText("Hello, " + app.store.userName + "!");
        themeCombo.getSelectionModel().select(Math.max(0,
                Math.min(Theme.all().length - 1, app.store.themeIndex)));
        currencyCombo.getSelectionModel().select(app.store.currency);
    }

    public VBox getRoot() { return root; }
}
