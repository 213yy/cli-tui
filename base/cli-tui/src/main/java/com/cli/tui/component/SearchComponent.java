package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 搜索框组件
 */
public class SearchComponent extends BaseComponent {

    private String query = "";
    private String placeholder = "Search...";
    private ThemeColors themeColors;

    public SearchComponent(int width) {
        super("Search", width, 1);
    }

    public SearchComponent setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
                markDirty();
        return this;
    }

    public SearchComponent setQuery(String query) {
        this.query = query;
                markDirty();
        return this;
    }

    public String getQuery() {
        return query;
    }

    public SearchComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String textColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String mutedColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        output.append(borderColor).append("[").append(AnsiEscapes.RESET);
        output.append(textColor).append(query.isEmpty() ? placeholder : query).append(AnsiEscapes.RESET);
        output.append(mutedColor).append("_").append(AnsiEscapes.RESET);
        output.append(borderColor).append("]").append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (key >= 32 && key < 127) {
            query += (char) key;
            return true;
        } else if (key == 8 && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            return true;
        }
        return false;
    }
}