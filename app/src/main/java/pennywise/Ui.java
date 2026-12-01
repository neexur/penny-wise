package pennywise;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Small helpers so all pages share one look. */
public class Ui {
    public static JPanel card(Theme th, String title) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(th.card);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(th.cardBorder, 1, true),
                new EmptyBorder(14, 16, 14, 16)));
        if (title != null) {
            JLabel l = new JLabel(title);
            l.setForeground(th.text);
            l.setFont(Theme.font(Font.BOLD, 14));
            p.add(l, BorderLayout.NORTH);
        }
        return p;
    }

    public static JLabel label(Theme th, String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setForeground(color != null ? color : th.text);
        l.setFont(Theme.font(style, size));
        return l;
    }

    public static JLabel dim(Theme th, String text, float size) {
        return label(th, text, Font.PLAIN, size, th.textDim);
    }

    public static JButton button(Theme th, String text, boolean primary) {
        JButton b = new JButton(text);
        b.setFont(Theme.font(Font.BOLD, 12.5f));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (primary) {
            b.setBackground(th.accent);
            b.setForeground(Color.WHITE);
        } else {
            b.setBackground(th.accentSoft);
            b.setForeground(th.accent);
        }
        b.setOpaque(true);
        return b;
    }

    public static JTextField field(Theme th, String hint) {
        JTextField f = hint == null ? new JTextField() : new JTextField(hint);
        f.setFont(Theme.font(Font.PLAIN, 13));
        f.setBackground(th.bg);
        f.setForeground(th.text);
        f.setCaretColor(th.text);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(th.cardBorder, 1, true),
                new EmptyBorder(7, 10, 7, 10)));
        return f;
    }

    public static JComboBox<String> combo(Theme th, String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(Theme.font(Font.PLAIN, 13));
        c.setBackground(th.card);
        c.setForeground(th.text);
        c.setBorder(BorderFactory.createLineBorder(th.cardBorder, 1, true));
        return c;
    }

    public static final Color TABLE_HEAD_BG = new Color(0, 0, 0, 0);

    /** Style a table so it matches the theme. */
    public static void styleTable(JTable table, Theme th) {
        table.setRowHeight(30);
        table.setFont(Theme.font(Font.PLAIN, 12.5f));
        table.setForeground(th.text);
        table.setBackground(th.card);
        table.setGridColor(th.cardBorder);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(th.accentSoft);
        table.setSelectionForeground(th.text);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(Theme.font(Font.BOLD, 12));
        table.getTableHeader().setBackground(th.sidebar);
        table.getTableHeader().setForeground(th.sidebarText);
        ((JLabel) table.getTableHeader().getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.LEFT);
    }

    public static String money(double v) {
        return String.format("RM%,.2f", v);
    }
}
