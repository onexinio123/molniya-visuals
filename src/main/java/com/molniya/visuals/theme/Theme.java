package com.molniya.visuals.theme;

/** Тема оформления. Цвета хранятся строками "#RRGGBB" или "#AARRGGBB". */
public class Theme {
    public String name = "Snowy Blue";
    public String primary = "#1E3A5F", secondary = "#4FC3F7", accent = "#B3E5FC",
                  background = "#CC1E3A5F", text = "#F0F8FF";
    public String backgroundImage = null;   // опционально: "molniya-visuals:textures/bg.png"
    public boolean glow = true;             // свечение рамок
    public int borderThickness = 1;

    public static int parse(String hex) {
        String h = hex.startsWith("#") ? hex.substring(1) : hex;
        long v = Long.parseLong(h, 16);
        return h.length() <= 6 ? (int) (0xFF000000L | v) : (int) v; // #AARRGGBB поддерживается
    }
    public int primary()    { return parse(primary); }
    public int secondary()  { return parse(secondary); }
    public int accent()     { return parse(accent); }
    public int background() { return parse(background); }
    public int text()       { return parse(text); }

    public static Theme of(String name, String primary, String secondary, String accent, String background, String text) {
        Theme t = new Theme();
        t.name = name; t.primary = primary; t.secondary = secondary;
        t.accent = accent; t.background = background; t.text = text;
        return t;
    }
}
