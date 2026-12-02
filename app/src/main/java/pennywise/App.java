package pennywise;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.File;
import java.time.LocalDate;

/** The PennyWise app: a phone-shaped window with a bottom tab bar. */
public class App extends Application {

    static final double PHONE_W = 414, PHONE_H = 896;

    Store store;
    Theme theme;
    private String shotPath;

    private RecordsPage recordsPage;
    private BalancePage balancePage;
    private OverviewPage overviewPage;
    private ProfilePage profilePage;

    private Stage stage;
    private BorderPane shell;
    private VBox contentHolder;
    private HBox tabBar;
    private Label headerTitle, headerSubtitle;
    private final String[] tabs = {"Records", "Balance", "Overview", "Profile"};
    private String current = "Overview";

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        store = AppShell.store;
        shotPath = AppShell.shotPath;
        applyThemeFromStore();

        shell = new BorderPane();
        shell.setTop(buildHeader());
        shell.setCenter(buildContent());
        shell.setBottom(buildTabBar());

        Scene scene = new Scene(shell, PHONE_W, PHONE_H);
        primaryStage.setTitle("PennyWise — Financial Tracker");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(360);
        primaryStage.setMinHeight(600);
        if (shotPath != null) {
            // never steal focus during automated checks
            primaryStage.setAlwaysOnTop(false);
        }
        primaryStage.show();

        showTab("Overview");
        scheduleScreenshot();
    }

    private void applyThemeFromStore() {
        Theme[] all = Theme.all();
        int i = store.themeIndex;
        if (i < 0 || i >= all.length) i = 0;
        theme = all[i];
        theme.currency = store.currency;
    }

    private VBox buildHeader() {
        VBox header = new VBox(2);
        header.setPadding(new Insets(16, 16, 12, 16));
        header.setStyle("-fx-background-color: " + Ui.hex(theme.card) + ";");
        headerTitle = new Label("Overview");
        headerTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + Ui.hex(theme.text) + ";");
        headerSubtitle = new Label("A quick dashboard of your spending.");
        headerSubtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: "
                + Ui.hex(theme.textDim) + ";");
        header.getChildren().addAll(headerTitle, headerSubtitle);
        return header;
    }

    private Pane buildContent() {
        contentHolder = new VBox();
        VBox.setVgrow(contentHolder, Priority.ALWAYS);
        return contentHolder;
    }

    private HBox buildTabBar() {
        tabBar = new HBox(0);
        tabBar.setAlignment(Pos.CENTER);
        tabBar.setStyle("-fx-background-color: " + Ui.hex(theme.card) + ";"
                + "-fx-border-color: " + Ui.hex(theme.cardBorder) + ";"
                + "-fx-border-width: 1 0 0 0; -fx-padding: 6 0 8 0;");

        for (String tab : tabs) {
            VBox tabBtn = new VBox(3);
            tabBtn.setAlignment(Pos.CENTER);
            tabBtn.setPadding(new Insets(6, 0, 6, 0));
            tabBtn.setPrefWidth(PHONE_W / 4);
            tabBtn.setUserData(tab);
            Label icon = new Label(iconFor(tab));
            icon.setStyle("-fx-font-size: 20px;");
            Label name = new Label(tab);
            name.setStyle("-fx-font-size: 10.5px;");
            tabBtn.getChildren().addAll(icon, name);
            tabBtn.setOnMouseClicked(e -> showTab(tab));
            tabBtn.setStyle("-fx-cursor: hand; -fx-padding: 6 0 6 0;");
            tabBtn.setPrefWidth(PHONE_W / 4);
            tabBtn.setAlignment(Pos.CENTER);
            tabBar.getChildren().add(tabBtn);
        }
        styleTabs();
        return tabBar;
    }

    private String iconFor(String tab) {
        return switch (tab) {
            case "Records" -> "📝";
            case "Balance" -> "💰";
            case "Overview" -> "📊";
            default -> "⚙️";
        };
    }

    private void styleTabs() {
        for (var node : tabBar.getChildren()) {
            if (node instanceof VBox tabBtn) {
                String tab = (String) tabBtn.getUserData();
                boolean sel = tab.equals(current);
                tabBtn.setStyle((sel
                        ? "-fx-background-color: " + theme.toRgba(theme.accent, 0.12) + ";"
                        : "-fx-background-color: transparent;")
                        + "-fx-cursor: hand; -fx-padding: 6 0 6 0;"
                        + "-fx-background-radius: 12;");
                for (var child : tabBtn.getChildren()) {
                    if (child instanceof Label l) {
                        l.setStyle("-fx-font-size: " + ("📊💰".contains(l.getText()) ? 20 : 10.5)
                                + "px; -fx-text-fill: "
                                + Ui.hex(sel ? theme.accent : theme.textDim) + ";");
                        if (l.getText().equals(tab)) {
                            l.setStyle("-fx-font-size: 10.5px; -fx-font-weight: "
                                    + (sel ? "bold" : "normal") + "; -fx-text-fill: "
                                    + Ui.hex(sel ? theme.accent : theme.textDim) + ";");
                        } else {
                            l.setStyle("-fx-font-size: 20px; -fx-text-fill: "
                                    + Ui.hex(sel ? theme.accent : theme.textDim) + ";");
                        }
                    }
                }
            }
        }
    }

    void showTab(String name) {
        current = name;
        switch (name) {
            case "Records" -> {
                if (recordsPage == null) recordsPage = new RecordsPage(this);
                contentHolder.getChildren().setAll(recordsPage.getRoot());
                headerTitle.setText("Records");
                headerSubtitle.setText("Every transaction, entered by hand or imported.");
            }
            case "Balance" -> {
                if (balancePage == null) balancePage = new BalancePage(this);
                contentHolder.getChildren().setAll(balancePage.getRoot());
                headerTitle.setText("Balance");
                headerSubtitle.setText("Your money now, how it moved, and what to do next.");
            }
            case "Overview" -> {
                if (overviewPage == null) overviewPage = new OverviewPage(this);
                contentHolder.getChildren().setAll(overviewPage.getRoot());
                headerTitle.setText("Overview");
                headerSubtitle.setText("A quick dashboard of your spending.");
            }
            default -> {
                if (profilePage == null) profilePage = new ProfilePage(this);
                contentHolder.getChildren().setAll(profilePage.getRoot());
                headerTitle.setText("Profile");
                headerSubtitle.setText("Settings for you and the app.");
            }
        }
        getPage(name).refresh();
        styleTabs();
    }

    private Page getPage(String name) {
        return switch (name) {
            case "Records" -> recordsPage;
            case "Balance" -> balancePage;
            case "Overview" -> overviewPage;
            default -> profilePage;
        };
    }

    void dataChanged() {
        if (balancePage != null) balancePage.refresh();
        if (overviewPage != null) overviewPage.refresh();
    }

    void themeChanged() {
        rebuildAll();
    }

    void refreshTitle() {
        stage.setTitle("PennyWise — Financial Tracker (" + store.userName + ")");
    }

    private void rebuildAll() {
        recordsPage = null;
        balancePage = null;
        overviewPage = null;
        profilePage = null;
        applyThemeFromStore();
        shell.setTop(buildHeader());
        shell.setBottom(buildTabBar());
        showTab(current);
    }

    Stage getStage() { return stage; }

    // ----- screenshot mode -----

    private void scheduleScreenshot() {
        if (shotPath == null) return;
        PauseTransition shot = new PauseTransition(Duration.millis(2500));
        shot.setOnFinished(e -> {
            try {
                WritableImage img = new WritableImage(
                        (int) stage.getWidth(), (int) stage.getHeight());
                shell.snapshot(null, img);
                java.io.ByteArrayOutputStream bytes = null;
                // write the PNG directly from the JavaFX image
                java.awt.image.BufferedImage awt =
                        new java.awt.image.BufferedImage((int) img.getWidth(),
                                (int) img.getHeight(), java.awt.image.BufferedImage.TYPE_INT_ARGB);
                var reader = img.getPixelReader();
                for (int y = 0; y < (int) img.getHeight(); y++) {
                    for (int x = 0; x < (int) img.getWidth(); x++) {
                        awt.setRGB(x, y, reader.getArgb(x, y));
                    }
                }
                javax.imageio.ImageIO.write(awt, "png", new java.io.File(shotPath));
                System.out.println("Saved screenshot to " + shotPath);
            } catch (Exception ex) {
                ex.printStackTrace();
            } finally {
                javafx.application.Platform.exit();
            }
        });
        shot.play();
    }

    // ----- demo data -----

    static void seedDemo(Store s) {
        if (!s.tx.isEmpty()) return;
        LocalDate today = LocalDate.now();
        s.add(today.minusDays(28), Transaction.Type.INCOME, "Salary", "Monthly salary", 3200);
        s.add(today.minusDays(20), Transaction.Type.EXPENSE, "Rent", "Flat rent", 900);
        s.add(today.minusDays(18), Transaction.Type.EXPENSE, "Utilities", "Electricity bill", 145.60);
        s.add(today.minusDays(16), Transaction.Type.EXPENSE, "Transport", "Fuel", 90.20);
        s.add(today.minusDays(14), Transaction.Type.EXPENSE, "Food", "Weekend dinner", 58.90);
        s.add(today.minusDays(12), Transaction.Type.EXPENSE, "Groceries", "Weekly groceries", 210.35);
        s.add(today.minusDays(9), Transaction.Type.EXPENSE, "Entertainment", "Streaming", 35.00);
        s.add(today.minusDays(7), Transaction.Type.EXPENSE, "Transport", "Train pass", 50);
        s.add(today.minusDays(5), Transaction.Type.EXPENSE, "Food", "Lunches", 76.40);
        s.add(today.minusDays(3), Transaction.Type.INCOME, "Investment", "Dividend", 120);
        s.add(today.minusDays(2), Transaction.Type.EXPENSE, "Shopping", "New shoes", 189.99);
        s.add(today.minusDays(1), Transaction.Type.EXPENSE, "Food", "Coffee", 18.70);
    }

    /** Main thread helper: holds what start() needs before JavaFX starts. */
    public static class AppShell {
        static Store store;
        static String shotPath;
    }
}
