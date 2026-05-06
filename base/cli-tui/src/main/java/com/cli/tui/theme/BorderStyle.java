package com.cli.tui.theme;

/**
 * 边框风格枚举 - 与 Theme 正交，可独立切换
 */
public enum BorderStyle {
    ASCII("ASCII"),
    UNICODE_SINGLE("UNI"),
    UNICODE_DOUBLE("DBL"),
    UNICODE_ROUND("RND"),
    UNICODE_HEAVY("HVY"),
    UNICODE_HEAVY_ROUND("HVR"),
    UNICODE_DASHED("DSH"),
    UNICODE_DASHED_HEAVY("DSH+"),
    DOT("DOT"),
    UNICODE_DOTTED("4DT"),
    UNICODE_DOTTED_HEAVY("4D+"),
    UNICODE_DOUBLE_DASH("2DA"),
    UNICODE_DOUBLE_DASH_HEAVY("2D+"),
    MIXED_OUTER_DOUBLE("ODB"),
    MIXED_OUTER_HEAVY("OHV"),
    MIXED_INNER_HEAVY("IHV"),
    MIXED_OUTER_DOUBLE_V("ODV"),
    MINIMAL("MIN"),
    BOLD_PLUS("B+"),
    CORNER_DOT_LINE("CDL"),
    CORNER_DOT_HEAVY("CDH"),
    CORNER_DOT_DASH("CDD"),
    CORNER_DOT_2DASH("C2D"),
    EDGE_DASH_H_DOT_V("EDH"),
    EDGE_DOT_H_DASH_V("EDV"),
    EDGE_DASH_H_DOT_V_HEAVY("EDH+"),
    EDGE_DOT_H_DASH_V_HEAVY("EDV+"),
    EDGE_2DASH_H_DOT_V("E2H"),
    EDGE_DOT_H_2DASH_V("E2V");

    private final String abbreviation;

    BorderStyle(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    public String abbreviation() {
        return abbreviation;
    }

    public BorderStyle next() {
        BorderStyle[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }

    public static BorderStyle fromLabel(String s) {
        if (s == null) return ASCII;
        String trimmed = s.trim();
        for (BorderStyle bs : values()) {
            if (bs.name().equalsIgnoreCase(trimmed) || bs.abbreviation.equalsIgnoreCase(trimmed)) {
                return bs;
            }
        }
        return ASCII;
    }
}
