package pennywise;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/** Shared mobile-style look: cards, buttons, fields. */
public class Ui {

    public static void applyGlobalStyles(Parent root, Theme th) {
        root.setStyle("-fx-font-family: 'Segoe UI', 'San Francisco', system-ui, sans-serif;"
                + "-fx-font-size: 14px; -fx-background-color: " + hex(th.bg) + ";");
    }

    /** A rounded card with a title. */
    public static VBox card(Theme th, String title) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(14, 16, 14, 16));
        card.setStyle("-fx-background-color: " + hex(th.card) + ";"
                + "-fx-background-radius: 16;"
                + "-fx-border-color: " + hex(th.cardBorder) + ";"
                + "-fx-border-radius: 16;");
        if (title != null) {
            Label l = new Label(title);
            l.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
            l.setTextFill(th.text);
            card.getChildren().add(l);
        }
        return card;
    }

    /** The filled, thumb-friendly primary button. */
    public static Button primary(Theme th, String text) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setMinHeight(48);
        b.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        b.setStyle("-fx-background-color: " + hex(th.accent) + ";"
                + "-fx-text-fill: white;"
                + "-fx-background-radius: 24;"
                + "-fx-cursor: hand;");
        return b;
    }

    /** A quieter secondary button. */
    public static Button secondary(Theme th, String text) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setMinHeight(48);
        b.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        b.setStyle("-fx-background-color: " + th.toRgba(th.accent, 0.15) + ";"
                + "-fx-text-fill: " + hex(th.accent) + ";"
                + "-fx-background-radius: 24;"
                + "-fx-cursor: hand;");
        return b;
    }

    /** A danger button used on rows to delete things. */
    public static Button danger(Theme th, String text) {
        Button b = new Button(text);
        b.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        b.setPadding(new Insets(4, 10, 4, 10));
        b.setStyle("-fx-background-color: " + th.toRgba(th.red, 0.15) + ";"
                + "-fx-text-fill: " + hex(th.red) + ";"
                + "-fx-background-radius: 14;"
                + "-fx-cursor: hand;");
        return b;
    }

    public static Label label(String text, Theme th, FontWeight weight, double size) {
        Label l = new Label(text);
        l.setFont(Font.font("Segoe UI", weight, size));
        l.setTextFill(th.text);
        l.setWrapText(true);
        return l;
    }

    public static Label dim(String text, Theme th, double size) {
        Label l = label(text, th, FontWeight.NORMAL, size);
        l.setTextFill(th.textDim);
        return l;
    }

    /** A text field with the mobile look. */
    public static TextField field(Theme th, String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setMaxWidth(Double.MAX_VALUE);
        f.setMinHeight(44);
        f.setFont(Font.font(14));
        f.setStyle("-fx-background-color: " + hex(th.bg) + ";"
                + "-fx-text-fill: " + hex(th.text) + ";"
                + "-fx-prompt-text-fill: " + th.toRgba(th.textDim, 0.7) + ";"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: " + hex(th.cardBorder) + ";"
                + "-fx-border-radius: 12;");
        return f;
    }

    public static ComboBox<String> combo(Theme th, String... items) {
        ComboBox<String> c = new ComboBox<>(javafx.collections.FXCollections
                .observableArrayList(items));
        c.setMaxWidth(Double.MAX_VALUE);
        c.setMinHeight(44);
        c.setStyle("-fx-background-color: " + hex(th.card) + ";"
                + "-fx-text-fill: " + hex(th.text) + ";"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: " + hex(th.cardBorder) + ";"
                + "-fx-border-radius: 12;");
        return c;
    }

    public static String money(Theme th, double v) {
        String sym = th.currency;
        return (v < 0 ? "-" : "") + sym
                + String.format(java.util.Locale.US, "%,.2f", Math.abs(v));
    }

    /** Colour to CSS hex (used by pages that build style strings). */
    public static String hex(javafx.scene.paint.Color c) {
        return String.format("#%02x%02x%02x",
                (int) (c.getRed() * 255), (int) (c.getGreen() * 255), (int) (c.getBlue() * 255));
    }

    public static HBox row(Node... children) {
        HBox r = new HBox(10, children);
        r.setAlignment(Pos.CENTER_LEFT);
        return r;
    }
}
