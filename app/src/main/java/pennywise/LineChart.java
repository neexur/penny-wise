package pennywise;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.List;

/** A line chart of the balance over time, drawn on a JavaFX canvas. */
public class LineChart extends Canvas {
    private List<double[]> points = List.of();
    private String title = "";
    private Theme theme;
    private double[] minMax = new double[]{0, 1};

    public LineChart() {
        widthProperty().addListener((o, ov, nv) -> draw());
        heightProperty().addListener((o, ov, nv) -> draw());
    }

    public void setData(List<double[]> points, String title, Theme theme) {
        this.points = points;
        this.title = title;
        this.theme = theme;
        draw();
    }

    private void draw() {
        if (theme == null) return;
        double w = getWidth(), h = getHeight();
        if (w < 10 || h < 10) return;
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0, 0, w, h);
        g.setFill(theme.card);
        g.fillRect(0, 0, w, h);

        if (points.isEmpty()) {
            g.setFill(theme.textDim);
            g.setFont(Font.font(13));
            g.fillText("No data yet — add transactions on the Records tab.", 20, h / 2);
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

        double padL = 56, padR = 12, padT = 26, padB = 26;
        double cw = w - padL - padR, ch = h - padT - padB;

        // grid + y labels
        g.setFont(Font.font(11));
        for (int i = 0; i <= 4; i++) {
            double v = minV + (maxV - minV) * i / 4.0;
            double y = padT + ch - ch * i / 4.0;
            g.setStroke(theme.cardBorder);
            g.strokeLine(padL, y, padL + cw, y);
            g.setFill(theme.textDim);
            g.fillText(money(v), 6, y + 4);
        }

        // zero line
        if (minV < 0 && maxV > 0) {
            double y0 = padT + ch - ch * (0 - minV) / (maxV - minV);
            g.setStroke(theme.red);
            g.setLineWidth(1);
            g.setLineDashes(6, 6);
            g.strokeLine(padL, y0, padL + cw, y0);
            g.setLineDashes();
        }

        // x labels
        g.setFill(theme.textDim);
        for (int i = 0; i <= 2; i++) {
            long d = minD + span * i / 2;
            String lbl = java.time.LocalDate.ofEpochDay(d).toString();
            double x = padL + cw * i / 2.0;
            if (i == 2) x -= 60;
            else if (i == 1) x -= 30;
            g.fillText(lbl, x, h - 6);
        }

        // area + line
        int n = points.size();
        double[] xs = new double[n], ys = new double[n];
        for (int i = 0; i < n; i++) {
            double[] p = points.get(i);
            xs[i] = padL + cw * (p[0] - minD) / (double) span;
            ys[i] = padT + ch - ch * (p[1] - minV) / (maxV - minV);
        }
        if (n >= 2) {
            g.setFill(new Color(theme.accent.getRed(), theme.accent.getGreen(),
                    theme.accent.getBlue(), 0.15));
            g.beginPath();
            g.moveTo(xs[0], ys[0]);
            for (int i = 1; i < n; i++) g.lineTo(xs[i], ys[i]);
            g.lineTo(xs[n - 1], padT + ch);
            g.lineTo(xs[0], padT + ch);
            g.closePath();
            g.fill();
        }
        g.setStroke(theme.accent);
        g.setLineWidth(2.4);
        g.beginPath();
        g.moveTo(xs[0], ys[0]);
        for (int i = 1; i < n; i++) g.lineTo(xs[i], ys[i]);
        g.stroke();
        g.setFill(theme.accent);
        g.fillOval(xs[n - 1] - 4, ys[n - 1] - 4, 8, 8);

        // title
        if (!title.isEmpty()) {
            g.setFill(theme.text);
            g.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            g.fillText(title, padL, 14);
        }
    }

    private String money(double v) {
        if (Math.abs(v) >= 1000) return String.format("RM%.0fk", v / 1000.0);
        return String.format("RM%.0f", v);
    }
}
