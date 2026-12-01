package pennywise;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Colour schemes the user can pick on the Profile page. */
public class Theme {
    public final String name;
    public final Color bg;          // app background
    public final Color card;        // card background
    public final Color cardBorder;
    public final Color text;        // main text
    public final Color textDim;     // secondary text
    public final Color accent;      // brand colour
    public final Color accentSoft;  // tint of accent
    public final Color green;       // income
    public final Color red;         // expense
    public final Color sidebar;     // navigation strip
    public final Color sidebarText;

    public Theme(String name, boolean dark, Color accent, Color sidebar) {
        this.name = name;
        this.bg      = dark ? new Color(0x10141c) : new Color(0xf2f5f9);
        this.card    = dark ? new Color(0x1a2029) : Color.WHITE;
        this.cardBorder = dark ? new Color(0x2a3341) : new Color(0xdde4ec);
        this.text    = dark ? new Color(0xe8edf4) : new Color(0x1c2733);
        this.textDim = dark ? new Color(0x8b97a8) : new Color(0x6b7889);
        this.accent  = accent;
        this.accentSoft = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 36);
        this.green   = new Color(0x2fbf71);
        this.red     = new Color(0xef5350);
        this.sidebar = sidebar;
        this.sidebarText = new Color(0xc3ccd9);
    }

    public static Theme[] all() {
        return new Theme[] {
            new Theme("Midnight (dark)",  true,  new Color(0x4f9cf9), new Color(0x0b0e14)),
            new Theme("Forest (dark)",    true,  new Color(0x3ddc97), new Color(0x0d1512)),
            new Theme("Daylight (light)", false, new Color(0x2f7ae5), new Color(0x223047)),
            new Theme("Rose (light)",     false, new Color(0xd9497c), new Color(0x3a2431)),
        };
    }

    public static void polish(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    public static Font font(int style, float size) {
        return new Font("Segoe UI", style, (int) size).deriveFont(size);
    }
}
