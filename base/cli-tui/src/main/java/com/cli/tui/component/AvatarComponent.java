package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 头像组件
 */
public class AvatarComponent extends BaseComponent {

    private String initials = "";
    private ThemeColors themeColors;

    public AvatarComponent(String initials) {
        super("Avatar", 6, 3);
        this.initials = initials.length() > 2 ? initials.substring(0, 2) : initials;
    }

    public AvatarComponent setInitials(String initials) {
        this.initials = initials.length() > 2 ? initials.substring(0, 2) : initials;
        return this;
    }

    public AvatarComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String textColor = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        int innerW = width - 2;

        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        output.append(textColor).append(AnsiUtils.centerText(initials.toUpperCase(), innerW)).append(AnsiEscapes.RESET);
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
