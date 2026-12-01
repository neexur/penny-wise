package pennywise;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

/** A doughnut chart showing where the money goes, by category. */
public class CategoryChart extends JComponent {
    private Map<String, Double> data = Map.of();
    private Theme theme;

    private static final Color[] PALETTE = {
            new Color(0x4f9cf9), new Color(0x3ddc97), new Color(0xf6b93b),
            new Color(0xef5350),  new Color(0xa55eea), new Color(0x00b8a9),
            new Color(0xff7849),  new Color(0x5c6bc0), new Color(0xc9d1d9),
            new Color(0xe84393),  new Color(0x88c999), new Color(0x706fd3),
    };

    public void setData(Map<String, Double> data, Theme theme) {
        this.data = data;
        this.theme = theme;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        if (theme == null) return;
        Graphics2D g = (Graphics2D) g0.create();
        Theme.polish(g);
        int w = getWidth(), h = getHeight();
        g.setColor(theme.card);
        g.fillRect(0, 0, w, h);

        if (data.isEmpty()) {
            g.setColor(theme.textDim);
            g.setFont(Theme.font(Font.PLAIN, 13));
            g.drawString("No expenses yet.", 20, h / 2);
            g.dispose();
            return;
        }

        double total = 0;
        for (double v : data.values()) total += v;

        int legendW = 150;
        int ringCx = (w - legendW) / 2, ringCy = h / 2;
        int outer = Math.min(w - legendW - 40, h - 40);
        int inner = (int) (outer * 0.58);

        // ring
        double start = -90;
        int i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            double ang = 360.0 * e.getValue() / total;
            Color c = PALETTE[i % PALETTE.length];
            g.setColor(c);
            g.fillArc(ringCx - outer / 2, ringCy - outer / 2, outer, outer,
                    (int) Math.round(start), (int) Math.ceil(ang));
            start += ang;
            i++;
        }
        // hole
        g.setColor(theme.card);
        g.fillOval(ringCx - inner / 2, ringCy - inner / 2, inner, inner);
        g.setColor(theme.text);
        g.setFont(Theme.font(Font.BOLD, 15));
        String t = String.format("RM%.0f", total);
        g.drawString(t, ringCx - g.getFontMetrics().stringWidth(t) / 2, ringCy + 5);

        // legend
        int lx = w - legendW, ly = 16;
        g.setFont(Theme.font(Font.PLAIN, 12));
        i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            Color c = PALETTE[i % PALETTE.length];
            g.setColor(c);
            g.fillRect(lx, ly, 10, 10);
            g.setColor(theme.text);
            String pct = String.format("%.0f%%", 100.0 * e.getValue() / total);
            g.drawString(e.getKey() + "  " + pct, lx + 16, ly + 10);
            ly += 20;
            i++;
        }
        g.dispose();
    }
}
