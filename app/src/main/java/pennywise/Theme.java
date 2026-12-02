package pennywise;

import javafx.scene.paint.Color;

/** Colour schemes the user can pick on the Profile page. */
public class Theme {
    public final String name;
    public final Color bg, card, cardBorder, text, textDim, accent, green, red;
    public String currency = "RM";

    public Theme(String name, boolean dark, Color accent) {
        this.name = name;
        this.bg      = dark ? Color.web("#10141c") : Color.web("#f2f5f9");
        this.card    = dark ? Color.web("#1a2029") : Color.WHITE;
        this.cardBorder = dark ? Color.web("#2a3341") : Color.web("#dde4ec");
        this.text    = dark ? Color.web("#e8edf4") : Color.web("#1c2733");
        this.textDim = dark ? Color.web("#8b97a8") : Color.web("#6b7889");
        this.accent  = accent;
        this.green   = Color.web("#2fbf71");
        this.red     = Color.web("#ef5350");
    }

    public static Theme[] all() {
        return new Theme[] {
            new Theme("Midnight", true,  Color.web("#4f9cf9")),
            new Theme("Forest",   true,  Color.web("#3ddc97")),
            new Theme("Daylight", false, Color.web("#2f7ae5")),
            new Theme("Rose",     false, Color.web("#d9497c")),
        };
    }

    /** CSS-style rgba() string with alpha, for stylesheets. */
    public String toRgba(Color c, double alpha) {
        return String.format("rgba(%d, %d, %d, %.2f)",
                (int) (c.getRed() * 255), (int) (c.getGreen() * 255),
                (int) (c.getBlue() * 255), alpha);
    }

    public String hex(Color c) {
        return String.format("#%02x%02x%02x",
                (int) (c.getRed() * 255), (int) (c.getGreen() * 255), (int) (c.getBlue() * 255));
    }
}
