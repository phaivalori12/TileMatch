package tilematch.ui;

import java.awt.Color;
import java.awt.Font;

public final class Theme {
    private Theme() {}

    // ===== Latar & border =====
    public static final Color BG_CARD = new Color(252, 249, 242);
    public static final Color BG_CARD_ALPHA = new Color(252, 249, 242, 242);
    public static final Color BG_TIMER_ROW = new Color(252, 249, 242, 220);
    public static final Color BG_INPUT = new Color(253, 250, 245);
    public static final Color BG_FALLBACK = new Color(242, 245, 235);
    public static final Color BORDER_SOFT = new Color(216, 206, 190);
    public static final Color BORDER_SELECTED = new Color(217, 138, 156);

    // ===== Tombol =====
    public static final Color BTN_CREAM = new Color(245, 240, 230);
    public static final Color BTN_YELLOW = new Color(252, 240, 198);
    public static final Color BTN_PINK = new Color(246, 214, 224);
    public static final Color BTN_GREEN = new Color(214, 235, 214);
    public static final Color BTN_BLUE = new Color(212, 228, 246);
    public static final Color BTN_PURPLE = new Color(226, 214, 242);

    // ===== Teks =====
    public static final Color TEXT_DARK = new Color(68, 58, 52);
    public static final Color TEXT_MUTED = new Color(120, 110, 102);
    public static final Color TEXT_ACCENT = new Color(180, 95, 115);
    public static final Color TEXT_HIGHLIGHT = new Color(200, 110, 120);
    public static final Color TEXT_SUCCESS = new Color(105, 160, 105);
    public static final Color TEXT_ERROR = new Color(190, 95, 110);

    // ===== Tabel =====
    public static final Color TABLE_HEADER_BG = new Color(245, 238, 226);
    public static final Color TABLE_ROW_ALT = new Color(250, 246, 238);
    public static final Color TABLE_GRID = new Color(235, 228, 218);
    public static final Color TABLE_SELECTION = new Color(232, 240, 232);
    public static final Color TAB_INACTIVE = new Color(240, 234, 224);

    // ===== Kartu pilihan mode (MenuPanel) =====
    public static final Color LEVEL_BG = new Color(248, 244, 236);
    public static final Color LEVEL_BG_HOVER = new Color(252, 248, 240);
    public static final Color LEVEL_BG_SELECTED = new Color(255, 247, 238);
    public static final Color LEVEL_BORDER = new Color(226, 218, 205);

    // ===== Tile permainan =====
    public static final Color TILE_SHADOW = new Color(188, 176, 158);
    public static final Color TILE_BG = new Color(252, 249, 242);
    public static final Color TILE_BORDER = new Color(210, 200, 184);
    public static final Color TILE_HOVER_BG = new Color(255, 255, 252);
    public static final Color TILE_HOVER_BORDER = new Color(190, 178, 160);
    public static final Color TILE_SELECTED_BG = new Color(255, 236, 242);
    public static final Color TILE_HINT_BG = new Color(255, 248, 212);
    public static final Color TILE_HINT_BORDER = new Color(224, 170, 55);
    public static final Color TILE_LOCKED_BG = new Color(230, 224, 214);
    public static final Color TILE_LOCKED_BORDER = new Color(196, 188, 174);

    // ===== Timer & partikel =====
    public static final Color TIMER_TRACK = new Color(232, 225, 214);
    public static final Color TIMER_FILL = new Color(146, 196, 148);
    public static final Color[] PARTICLE_PALETTE = {
        new Color(246, 185, 205), // soft pink
        new Color(250, 224, 150), // butter yellow
        new Color(186, 220, 186), // sage green
        new Color(220, 198, 240)  // lavender
    };

    // ===== Font =====
    private static final String FAMILY = "SansSerif";

    public static Font plain(int size) {
        return new Font(FAMILY, Font.PLAIN, size);
    }

    public static Font bold(int size) {
        return new Font(FAMILY, Font.BOLD, size);
    }

    public static Font italic(int size) {
        return new Font(FAMILY, Font.ITALIC, size);
    }
}