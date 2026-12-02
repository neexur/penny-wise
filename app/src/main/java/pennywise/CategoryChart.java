package pennywise;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.Map;

/** A doughnut chart of spending by category, on a JavaFX canvas. */
public class CategoryChart extends Canvas {
    private Map<String, Double> data = Map.of();
    private Theme theme;

    private static final Color[] PALETTE = {
            Color.web("#4f9cf9"), Color.web("#3ddc97"), Color.web("#f6b93b"),
            Color.web("#ef5350"), Color.web("#a55eea"), Color.web("#00b8a9"),
            Color.web("#ff7849"), Color.web("#5c6bc0"), Color.web("#c9d1d9"),
            Color.web("#e84393"), Color.web("#88c999"), Color.web("#706fd3"),
    };

    public CategoryChart() {
        widthProperty().addListener((o, ov, nv) -> draw());
        heightProperty().addListener((o, ov, nv) -> draw());
    }

    public void setData(Map<String, Double> data, Theme theme) {
        this.data = data;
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

        if (data.isEmpty()) {
            g.setFill(theme.textDim);
            g.setFont(Font.font(13));
            g.fillText("No expenses yet.", 20, h / 2);
            return;
        }

        double total = 0;
        for (double v : data.values()) total += v;

        // ring
        double outer = Math.min(w - 8, h - 8);
        double ringCx = (w - outer / 2) / 2 - outer / 4 + outer / 2; // centered
        ringCx = w / 2;
        double ringCy = h / 2;
        double inner = outer * 0.60;

        double start = -90;
        int i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            double ang = 360.0 * e.getValue() / total;
            g.setFill(PALETTE[i % PALETTE.length]);
            g.fillArc(ringCx - outer / 2, ringCy - outer / 2, outer, outer,
                    start, ang, javafx.scene.shape.ArcType.ROUND);
            start += ang;
            i++;
        }
        // hole + total in the middle
        g.setFill(theme.card);
        g.fillOval(ringCx - inner / 2, ringCy - inner / 2, inner, inner);
        g.setFill(theme.text);
        g.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        String t = String.format("RM%.0f", total);
        g.fillText(t, ringCx - 30, ringCy + 5);

        // legend under the ring
        g.setFont(Font.font(11));
        double ly = h - Math.min(20 * data.size() + 4, h - outer / 2) + 12;
        double lx = 16;
        i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            g.setFill(PALETTE[i % PALETTE.length]);
            g.fillRect(lx, ly, 10, 10);
            g.setFill(theme.text);
            String pct = String.format("%.0f%%", 100.0 * e.getValue() / total);
            g.fillText(e.getKey() + "  " + pct, lx + 16, ly + 10);
            ly += 20;
            i++;
        }
    }
}
