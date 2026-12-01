package pennywise;

import javax.swing.*;
import java.awt.*;

/** Page 4: settings — name, theme, savings goal, data reset. */
public class ProfilePage extends JPanel {
    private final App app;
    private final JTextField nameField;
    private final JLabel hello;
    private final JComboBox<String> themeCombo;
    private final JComboBox<String> currencyCombo;
    private final JCheckBox notificationsCheck, soundsCheck;

    public ProfilePage(App app) {
        this.app = app;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        JPanel card = Ui.card(app.theme, "Your profile & app settings");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        hello = Ui.label(app.theme, "Hello, " + app.store.userName + "!", Font.BOLD, 16, app.theme.accent);
        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        form.add(hello, gc);

        nameField = Ui.field(app.theme, app.store.userName);
        final JLabel saved = Ui.dim(app.theme, " ", 12f);
        JButton save = Ui.button(app.theme, "Save name", true);
        save.addActionListener(e -> {
            String n = nameField.getText().trim();
            if (!n.isEmpty()) {
                app.store.userName = n;
                app.store.save();
                hello.setText("Hello, " + n + "!");
                saved.setText("Saved!");
                app.titleChanged();
            }
        });
        int row = 1;

        gc.gridwidth = 1;
        gc.gridx = 0; gc.gridy = row;
        form.add(Ui.dim(app.theme, "Display name", 12.5f), gc);
        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nameRow.setOpaque(false);
        nameField.setPreferredSize(new Dimension(200, 30));
        nameRow.add(nameField);
        nameRow.add(save);
        gc.gridx = 1;
        form.add(nameRow, gc);
        row++;

        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2;
        form.add(saved, gc);
        row++;

        themeCombo = Ui.combo(app.theme, themeNames());
        themeCombo.addActionListener(e -> {
            int i = themeCombo.getSelectedIndex();
            if (i >= 0 && i != app.store.themeIndex) {
                app.store.themeIndex = i;
                app.store.save();
                app.themeChanged();
            }
        });
        gc.gridx = 0; gc.gridy = row;
        form.add(Ui.dim(app.theme, "App theme (applies instantly)", 12.5f), gc);
        gc.gridx = 1;
        form.add(themeCombo, gc);
        row++;

        currencyCombo = Ui.combo(app.theme, new String[]{"RM", "$", "€", "£"});
        currencyCombo.setSelectedItem(app.store.currency);
        currencyCombo.addActionListener(e -> app.currencyChanged(
                (String) currencyCombo.getSelectedItem()));
        gc.gridx = 0; gc.gridy = row;
        form.add(Ui.dim(app.theme, "Currency symbol", 12.5f), gc);
        gc.gridx = 1;
        form.add(currencyCombo, gc);
        row++;

        notificationsCheck = new JCheckBox("Remind me to record my spending");
        settingsStyle(notificationsCheck);
        soundsCheck = new JCheckBox("Play a sound when a record is saved");
        settingsStyle(soundsCheck);
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2;
        form.add(notificationsCheck, gc);
        row++;
        gc.gridx = 0; gc.gridy = row;
        form.add(soundsCheck, gc);
        row++;

        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2;
        form.add(saved, gc);
        row++;

        JSeparator sep = new JSeparator();
        sep.setForeground(app.theme.cardBorder);
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2; gc.fill = GridBagConstraints.HORIZONTAL;
        form.add(sep, gc);
        row++;

        JLabel danger = Ui.label(app.theme, "Danger zone", Font.BOLD, 13, app.theme.red);
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2;
        form.add(danger, gc);
        row++;

        JButton reset = Ui.button(app.theme, "Delete all records", false);
        reset.setBackground(new Color(app.theme.red.getRed(), app.theme.red.getGreen(),
                app.theme.red.getBlue(), 40));
        reset.setForeground(app.theme.red);
        reset.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this,
                    "Delete every transaction? This cannot be undone.",
                    "Delete all records", JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (r == JOptionPane.YES_OPTION) {
                app.store.tx.clear();
                app.store.save();
                app.dataChanged();
                saved.setText("All records deleted.");
            }
        });
        JPanel resetRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        resetRow.setOpaque(false);
        resetRow.add(reset);
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2;
        form.add(resetRow, gc);

        card.add(form, BorderLayout.CENTER);

        JPanel aboutCard = Ui.card(app.theme, "About PennyWise");
        aboutCard.add(BorderLayout.CENTER, new JLabel("<html><div style='width:600px'>"
                + "PennyWise — a pure-Java financial tracker (Java Swing, no external libraries)."
                + "<br>Source code: <b>src/main/java/pennywise/</b> in the project folder — "
                + "13 plain Java files, one class each. Build: <b>mvn -DskipTests package</b>."
                + "</div></html>") {{
            setForeground(app.theme.textDim);
            setFont(Theme.font(Font.PLAIN, 12f));
        }});
        add(card, BorderLayout.NORTH);
        add(aboutCard, BorderLayout.SOUTH);
    }

    private void settingsStyle(JCheckBox c) {
        c.setOpaque(false);
        c.setForeground(app.theme.text);
        c.setFont(Theme.font(Font.PLAIN, 12.5f));
        c.setFocusPainted(false);
    }

    private String[] themeNames() {
        String[] names = new String[Theme.all().length];
        for (int i = 0; i < names.length; i++) names[i] = Theme.all()[i].name;
        return names;
    }

    public void refresh() {
        themeCombo.setSelectedIndex(Math.max(0, Math.min(Theme.all().length - 1,
                app.store.themeIndex)));
        hello.setText("Hello, " + app.store.userName + "!");
    }

    public void applyTheme(Theme th) {}
}
