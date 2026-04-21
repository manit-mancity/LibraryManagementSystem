package ui.fx;

/**
 * ============================================================
 *  CLASS: Styles  (UI Utility)
 * ============================================================
 *  Centralises all JavaFX inline CSS styling as constants.
 *  JavaFX uses CSS very similar to web CSS but applied via
 *  node.setStyle("...") or stylesheets.
 *
 *  Design Theme:
 *  → Deep navy sidebar (#1B2B4B)
 *  → Warm amber accent (#E8A838) — classic library/book feel
 *  → Light grey background (#F0F2F5)
 *  → Clean white cards
 * ============================================================
 */
public class Styles {

    // ── Colour Palette ────────────────────────────────────────
    public static final String NAVY        = "#1B2B4B";
    public static final String NAVY_LIGHT  = "#243552";
    public static final String AMBER       = "#E8A838";
    public static final String AMBER_DARK  = "#C8891A";
    public static final String BG          = "#F0F2F5";
    public static final String WHITE       = "#FFFFFF";
    public static final String TEXT_DARK   = "#1F2937";
    public static final String TEXT_GREY   = "#6B7280";
    public static final String SUCCESS     = "#22C55E";
    public static final String DANGER      = "#EF4444";
    public static final String DANGER_DARK = "#DC2626";
    public static final String BORDER      = "#E5E7EB";

    // ── Root / Background ─────────────────────────────────────
    public static final String ROOT_BG =
        "-fx-background-color: " + BG + ";";

    // ── Sidebar ───────────────────────────────────────────────
    public static final String SIDEBAR =
        "-fx-background-color: " + NAVY + ";" +
        "-fx-padding: 0;";

    // ── Sidebar nav button — default ──────────────────────────
    public static final String NAV_BTN =
        "-fx-background-color: transparent;" +
        "-fx-text-fill: #A0AEC0;" +
        "-fx-font-size: 14px;" +
        "-fx-font-family: 'Segoe UI', sans-serif;" +
        "-fx-alignment: CENTER_LEFT;" +
        "-fx-padding: 14 20 14 24;" +
        "-fx-cursor: hand;" +
        "-fx-border-width: 0;" +
        "-fx-pref-width: 220;";

    // ── Sidebar nav button — active/selected ─────────────────
    public static final String NAV_BTN_ACTIVE =
        "-fx-background-color: " + NAVY_LIGHT + ";" +
        "-fx-text-fill: " + AMBER + ";" +
        "-fx-font-size: 14px;" +
        "-fx-font-family: 'Segoe UI', sans-serif;" +
        "-fx-alignment: CENTER_LEFT;" +
        "-fx-padding: 14 20 14 24;" +
        "-fx-cursor: hand;" +
        "-fx-border-color: " + AMBER + ";" +
        "-fx-border-width: 0 0 0 3;" +
        "-fx-pref-width: 220;";

    // ── Primary (amber) button ────────────────────────────────
    public static final String BTN_PRIMARY =
        "-fx-background-color: " + AMBER + ";" +
        "-fx-text-fill: " + NAVY + ";" +
        "-fx-font-size: 13px;" +
        "-fx-font-weight: bold;" +
        "-fx-font-family: 'Segoe UI', sans-serif;" +
        "-fx-padding: 9 20 9 20;" +
        "-fx-background-radius: 6;" +
        "-fx-cursor: hand;";

    // ── Danger (red) button ───────────────────────────────────
    public static final String BTN_DANGER =
        "-fx-background-color: " + DANGER + ";" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 13px;" +
        "-fx-font-weight: bold;" +
        "-fx-font-family: 'Segoe UI', sans-serif;" +
        "-fx-padding: 9 20 9 20;" +
        "-fx-background-radius: 6;" +
        "-fx-cursor: hand;";

    // ── Secondary (outlined) button ───────────────────────────
    public static final String BTN_SECONDARY =
        "-fx-background-color: white;" +
        "-fx-text-fill: " + NAVY + ";" +
        "-fx-font-size: 13px;" +
        "-fx-font-family: 'Segoe UI', sans-serif;" +
        "-fx-padding: 8 20 8 20;" +
        "-fx-background-radius: 6;" +
        "-fx-border-color: " + BORDER + ";" +
        "-fx-border-radius: 6;" +
        "-fx-border-width: 1.5;" +
        "-fx-cursor: hand;";

    // ── Success (green) button ────────────────────────────────
    public static final String BTN_SUCCESS =
        "-fx-background-color: " + SUCCESS + ";" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 13px;" +
        "-fx-font-weight: bold;" +
        "-fx-font-family: 'Segoe UI', sans-serif;" +
        "-fx-padding: 9 20 9 20;" +
        "-fx-background-radius: 6;" +
        "-fx-cursor: hand;";

    // ── White card panel ──────────────────────────────────────
    public static final String CARD =
        "-fx-background-color: white;" +
        "-fx-background-radius: 10;" +
        "-fx-padding: 20;" +
        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);";

    // ── Page title ────────────────────────────────────────────
    public static final String TITLE =
        "-fx-font-size: 22px;" +
        "-fx-font-weight: bold;" +
        "-fx-font-family: 'Segoe UI', sans-serif;" +
        "-fx-text-fill: " + TEXT_DARK + ";";

    // ── Section subtitle ──────────────────────────────────────
    public static final String SUBTITLE =
        "-fx-font-size: 13px;" +
        "-fx-font-family: 'Segoe UI', sans-serif;" +
        "-fx-text-fill: " + TEXT_GREY + ";";

    // ── Form label ────────────────────────────────────────────
    public static final String LABEL =
        "-fx-font-size: 13px;" +
        "-fx-font-weight: bold;" +
        "-fx-font-family: 'Segoe UI', sans-serif;" +
        "-fx-text-fill: " + TEXT_DARK + ";";

    // ── Text field / input ────────────────────────────────────
    public static final String TEXT_FIELD =
        "-fx-font-size: 13px;" +
        "-fx-font-family: 'Segoe UI', sans-serif;" +
        "-fx-padding: 9 12 9 12;" +
        "-fx-background-radius: 6;" +
        "-fx-border-color: " + BORDER + ";" +
        "-fx-border-radius: 6;" +
        "-fx-border-width: 1.5;" +
        "-fx-background-color: white;";

    // ── Stat card (dashboard summary boxes) ───────────────────
    public static final String STAT_CARD =
        "-fx-background-color: white;" +
        "-fx-background-radius: 10;" +
        "-fx-padding: 20;" +
        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 10, 0, 0, 3);";

    // ── Status badge — available ──────────────────────────────
    public static final String BADGE_AVAILABLE =
        "-fx-background-color: #D1FAE5;" +
        "-fx-text-fill: #065F46;" +
        "-fx-font-size: 11px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 3 8 3 8;" +
        "-fx-background-radius: 12;";

    // ── Status badge — borrowed ───────────────────────────────
    public static final String BADGE_BORROWED =
        "-fx-background-color: #FEE2E2;" +
        "-fx-text-fill: #991B1B;" +
        "-fx-font-size: 11px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 3 8 3 8;" +
        "-fx-background-radius: 12;";

    // ── Top header bar ────────────────────────────────────────
    public static final String TOP_BAR =
        "-fx-background-color: white;" +
        "-fx-padding: 14 24 14 24;" +
        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 6, 0, 0, 2);";

    // ── Search box ────────────────────────────────────────────
    public static final String SEARCH_FIELD =
        "-fx-font-size: 13px;" +
        "-fx-font-family: 'Segoe UI', sans-serif;" +
        "-fx-padding: 9 12 9 36;" +
        "-fx-background-radius: 20;" +
        "-fx-border-color: " + BORDER + ";" +
        "-fx-border-radius: 20;" +
        "-fx-border-width: 1.5;" +
        "-fx-background-color: white;" +
        "-fx-pref-width: 280;";

    // ── Table header row ──────────────────────────────────────
    public static final String TABLE_STYLE =
        "-fx-font-family: 'Segoe UI', sans-serif;" +
        "-fx-font-size: 13px;";
}
