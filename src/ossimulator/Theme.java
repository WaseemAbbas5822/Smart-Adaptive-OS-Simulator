package ossimulator;

import java.awt.*;

public class Theme {
    public static final Color BG        = new Color(0x0d0f14);
    public static final Color SURFACE   = new Color(0x141720);
    public static final Color SURFACE2  = new Color(0x1c2030);
    public static final Color SURFACE3  = new Color(0x232840);
    public static final Color BORDER    = new Color(0x1e2230);
    public static final Color ACCENT    = new Color(0x4ade80);
    public static final Color ACCENT2   = new Color(0x38bdf8);
    public static final Color ACCENT3   = new Color(0xf472b6);
    public static final Color ACCENT4   = new Color(0xfb923c);
    public static final Color TEXT      = new Color(0xe8ecf4);
    public static final Color MUTED     = new Color(0x6b7280);
    public static final Color MUTED2    = new Color(0x9ca3af);
    public static final Color DANGER    = new Color(0xf87171);
    public static final Color WARNING   = new Color(0xfbbf24);
    public static final Color PURPLE    = new Color(0xa78bfa);

    public static final Font MONO    = new Font("JetBrains Mono", Font.PLAIN, 13);
    public static final Font MONO_B  = new Font("JetBrains Mono", Font.BOLD,  13);
    public static final Font MONO_SM = new Font("JetBrains Mono", Font.PLAIN, 11);
    public static final Font BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BODY_B  = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font TITLE   = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font SMALL   = new Font("Segoe UI", Font.PLAIN, 11);

    // fallback to system fonts
    static {
        // nothing needed – JVM will substitute gracefully
    }
}
