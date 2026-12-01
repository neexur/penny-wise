package pennywise;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;

/** The main PennyWise window: sidebar + the four pages. */
public class App extends JFrame {
    static final int W = 1180, H = 760;

    final Store store;
    Theme theme;

    /** Starts the app: opens the window normally, or takes a screenshot and exits. */
    static void launch(String[] args) {
        String shot = null;
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equalsIgnoreCase("--screenshot")) shot = args[i + 1];
        }
        File home;
        if (shot != null) {
            // keep check data away from the user's real data
            home = new File(new File("build"), "pennywise-data");
        } else {
            home = new File(System.getProperty("user.home"), ".pennywise");
        }
        if (!home.exists()) home.mkdirs();
        Store store = new Store(home.toPath());
        if (shot != null) seedDemo(store);
        final String shotPath = shot;
        SwingUtilities.invokeLater(() -> new App(store, shotPath).setVisible(true));
    }

    private final JPanel sidebar = new JPanel();
    private final JLabel header;
    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);
    private final JButton[] navButtons = new JButton[4];
    private final String[] navNames = {"Records", "Balance", "Overview", "Profile"};

    private RecordsPage recordsPage;
    private BalancePage balancePage;
    private OverviewPage overviewPage;
    private ProfilePage profilePage;

    private final String shotPath;
    private int framesDrawn = 0;

    public App(Store store, String shotPath) {
        this.store = store;
        this.shotPath = shotPath;
        applyThemeFromStore();

        setTitle("PennyWise — Financial Tracker" + (store.userName.isEmpty() ? "" :
                " (" + store.userName + ")"));
        setSize(W, H);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationByPlatform(!isScreenshot());
        if (isScreenshot()) {
            // open without taking focus: a non-focusable window never activates
            setFocusableWindowState(false);
            setType(Window.Type.UTILITY);
        }

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        header = new JLabel();
        header.setBorder(BorderFactory.createEmptyBorder(0, 4, 12, 4));
        content.add(header, BorderLayout.NORTH);
        content.add(pages, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        buildSidebar();
        buildPages();

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { onShown(); }
        });
        if (isScreenshot()) {
            // Keep painting even when the window is never focused.
            setIgnoreRepaint(false);
            new javax.swing.Timer(16, e -> repaint()).start();
        }
    }

    private boolean isScreenshot() { return shotPath != null; }

    private void applyThemeFromStore() {
        Theme[] all = Theme.all();
        int i = store.themeIndex;
        if (i < 0 || i >= all.length) i = 0;
        theme = all[i];
        getContentPane().setBackground(theme.bg);
    }

    private void buildPages() {
        recordsPage = new RecordsPage(this);
        balancePage = new BalancePage(this);
        overviewPage = new OverviewPage(this);
        profilePage = new ProfilePage(this);
        pages.setOpaque(false);
        pages.add(recordsPage, "Records");
        pages.add(balancePage, "Balance");
        pages.add(overviewPage, "Overview");
        pages.add(profilePage, "Profile");
        show("Overview"); // start on the dashboard
    }

    private void buildSidebar() {
        sidebar.setBackground(theme.sidebar);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("PennyWise") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.polish(g2);
                g2.setColor(theme.accent);
                g2.fillOval(8, 10, 34, 34);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.font(Font.BOLD, 17));
                g2.drawString("P", 21, 34);
                super.paintComponent(g);
            }
        };
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 12, 4, 0));
        brand.setForeground(Color.WHITE);
        brand.setFont(Theme.font(Font.BOLD, 19));
        sidebar.add(Box.createVerticalStrut(16));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(24));

        for (int i = 0; i < navNames.length; i++) {
            final String name = navNames[i];
            JButton b = new JButton(name) {
                @Override public void paintComponent(Graphics g) {
                    if (App.this.isSelected(this)) {
                        g.setColor(new Color(255, 255, 255, 30));
                        g.fillRect(0, 0, getWidth(), getHeight());
                        g.setColor(theme.accent);
                        g.fillRect(0, 0, 4, getHeight());
                    }
                    super.paintComponent(g);
                }
            };
            boolean sel = isSelected(b);
            b.setForeground(sel ? Color.WHITE : theme.sidebarText);
            b.setOpaque(false);
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 8));
            b.setFont(Theme.font(sel ? Font.BOLD : Font.PLAIN, 14));
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> show(name));
            navButtons[i] = b;
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(b);
            sidebar.add(Box.createVerticalStrut(6));
        }

        sidebar.add(Box.createVerticalGlue());
        JLabel version = new JLabel("PennyWise 1.0  •  Java Swing");
        version.setForeground(new Color(0x6b7889));
        version.setFont(Theme.font(Font.PLAIN, 11));
        version.setBorder(BorderFactory.createEmptyBorder(0, 24, 14, 0));
        sidebar.add(version);
    }

    private boolean isSelected(JButton b) {
        int i = java.util.Arrays.asList(navButtons).indexOf(b);
        return i >= 0 && navNames[i].equals(current);
    }

    private String current = "";

    private void show(String name) {
        current = name;
        cards.show(pages, name);
        String subtitle = switch (name) {
            case "Records" -> "Every transaction, entered by hand or imported from a bank e-statement.";
            case "Balance" -> "Your money now, how it moved, and what to do next.";
            case "Overview" -> "A quick dashboard of your spending.";
            default -> "Settings for you and the app.";
        };
        header.setText("<html><div style='font-size:20px; font-weight:bold'>"
                + name + "</div><div style='font-size:12px; color:#6b7889'>"
                + subtitle + "</div></html>");
        header.setForeground(theme.text);
        header.setFont(Theme.font(Font.BOLD, 20));
        for (JButton b : navButtons) b.repaint();
        switch (name) {
            case "Records" -> recordsPage.refresh();
            case "Balance" -> balancePage.refresh();
            case "Overview" -> overviewPage.refresh();
            default -> profilePage.refresh();
        }
    }

    private void onShown() {
        if (isScreenshot()) {
            // save a shot after about 120 frames of drawing, then exit
            final Timer t = new Timer(80, null);
            t.addActionListener(e -> {
                framesDrawn++;
                if (framesDrawn >= 120) {
                    t.stop();
                    saveShot();
                }
            });
            t.start();
        }
    }

    private void saveShot() {
        try {
            BufferedImage img = new BufferedImage(getWidth(), getHeight(),
                    BufferedImage.TYPE_INT_RGB);
            paint(img.getGraphics());
            javax.imageio.ImageIO.write(img, "png", new File(shotPath));
        } catch (Exception ignored) {
        } finally {
            System.exit(0);
        }
    }

    // ----- things the pages tell us about -----

    void dataChanged() {
        balancePage.refresh();
        overviewPage.refresh();
    }

    void themeChanged() {
        rebuildAll();
    }

    void currencyChanged(String symbol) {
        store.currency = symbol;
        store.save();
        balancePage.refresh();
        overviewPage.refresh();
        recordsPage.refresh();
    }

    void titleChanged() { refreshTitle(); }

    /** Money formatted with the user's chosen currency symbol. */
    String money(double v) {
        return (v < 0 ? "-" : "") + store.currency
                + String.format(java.util.Locale.US, "%,.2f", Math.abs(v));
    }

    private void refreshTitle() {
        setTitle("PennyWise — Financial Tracker (" + store.userName + ")");
    }

    private void rebuildAll() {
        applyThemeFromStore();
        getContentPane().removeAll();
        buildSidebar();
        buildPages();
        revalidate();
        repaint();
    }

    // ----- demo data so a fresh app isn't empty -----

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
}
