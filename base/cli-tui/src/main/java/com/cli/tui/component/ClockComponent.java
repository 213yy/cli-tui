package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 时钟组件
 */
public class ClockComponent extends BaseComponent {

    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private ThemeColors themeColors;

    public ClockComponent() {
        super("Clock", 20, 1);
    }

    public ClockComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        LocalDateTime now = LocalDateTime.now();
        String timeColor = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String dateColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        output.append(timeColor).append(now.format(timeFormatter)).append(AnsiEscapes.RESET).append(" ");
        output.append(dateColor).append(now.format(dateFormatter)).append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
