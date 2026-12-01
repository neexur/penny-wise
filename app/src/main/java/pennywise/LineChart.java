package pennywise;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** A line chart of the balance over time, drawn with plain Java 2D. */
public class LineChart extends JComponent {
    private List<double[]> points = List.of(); // {epochDay, value}
    private String title = "";
    private Theme theme;

    public void setData(List<double[]> points, String title, Theme theme) {
        this.points = points;
        this.title = title;
        this.theme = theme;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        if (theme == null) return;
        Graphics2D g = (Graphics2D) g0.create();
        Theme.polish(g);
        int w = getWidth(), h = getHeight();
        int padL = 64, padR = 16, padT = 14, padB = 30;
        int cw = w - padL - padR, ch = h - padT - padB;

        g.setColor(theme.card);
        g.fillRect(0, 0, w, h);

        if (points.isEmpty()) {
            g.setColor(theme.textDim);
            g.setFont(Theme.font(Font.PLAIN, 13));
            g.drawString("No data yet — add transactions on the Records page.",
                    (w - g.getFontMetrics().stringWidth("No data yet — add transactions on the Records page.")) / 2, h / 2);
            g.dispose();
            return;
        }

        double minV = Double.MAX_VALUE, maxV = -Double.MAX_VALUE;
        long minD = Long.MAX_VALUE, maxD = Long.MIN_VALUE;
        for (double[] p : points) {
            minV = Math.min(minV, p[1]); maxV = Math.max(maxV, p[1]);
            minD = Math.min(minD, (long) p[0]); maxD = Math.max(maxD, (long) p[0]);
        }
        if (minV == maxV) { minV -= 1; maxV += 1; }
        if (minV > 0) minV = 0;
        if (maxV < 0) maxV = 0;
        long span = Math.max(1, maxD - minD);

        // grid + y labels
        g.setFont(Theme.font(Font.PLAIN, 11));
        for (int i = 0; i <= 4; i++) {
            double v = minV + (maxV - minV) * i / 4.0;
            int y = padT + ch - (int) Math.round(ch * i / 4.0);
            g.setColor(theme.cardBorder);
            g.drawLine(padL, y, padL + cw, y);
            g.setColor(theme.textDim);
            String lbl = money(v);
            g.drawString(lbl, padL - 8 - g.getFontMetrics().stringWidth(lbl), y + 4);
        }

        // zero line
        if (minV < 0 && maxV > 0) {
            int y0 = padT + ch - (int) Math.round(ch * (0 - minV) / (maxV - minV));
            g.setColor(theme.red);
            g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[]{4, 4}, 0f));
            g.drawLine(padL, y0, padL + cw, y0);
            g.setStroke(new BasicStroke(1f));
        }

        // x labels: first, middle, last date
        g.setColor(theme.textDim);
        for (int i = 0; i <= 2; i++) {
            long d = minD + span * i / 2;
            String lbl = java.time.LocalDate.ofEpochDay(d).toString();
            int x = padL + (int) Math.round(cw * i / 2.0);
            if (i == 0) { /* left aligned */ }
            else if (i == 2) x -= g.getFontMetrics().stringWidth(lbl);
            else x -= g.getFontMetrics().stringWidth(lbl) / 2;
            g.drawString(lbl, x, h - 8);
        }

        // area fill + line
        int n = points.size();
        int[] xs = new int[n], ys = new int[n];
        for (int i = 0; i < n; i++) {
            double[] p = points.get(i);
            xs[i] = padL + (int) Math.round(cw * (p[0] - minD) / (double) span);
            ys[i] = padT + ch - (int) Math.round(ch * (p[1] - minV) / (maxV - minV));
        }
        if (n >= 2) {
            g.setColor(theme.accentSoft);
            g.fillPolygon(xs, ys, n);
        }
        g.setColor(theme.accent);
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (n == 1) {
            g.fillOval(xs[0] - 3, ys[0] - 3, 6, 6);
        } else {
            g.drawPolyline(xs, ys, n);
            g.fillOval(xs[n - 1] - 4, ys[n - 1] - 4, 8, 8);
        }

        // title
        if (!title.isEmpty()) {
            g.setColor(theme.text);
            g.setFont(Theme.font(Font.BOLD, 13));
            g.drawString(title, padL, g.getFontMetrics().getAscent() + 2);
        }
        g.dispose();
    }

    private String money(double v) {
        String cur = theme != null ? "RM" : "RM";
        if (Math.abs(v) >= 1000) return String.format(cur + "%.0fk", v / 1000.0);
        return String.format(cur + "%.0f", v);
    }
}
