package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 滚动字幕组件 - 横向滚动显示文本
 */
public class MarqueeComponent extends BaseComponent {

    private String text = "";
    private int scrollOffset = 0;
    private int speed = 200; // 毫秒每滚动
    private long lastScroll = 0;
    private boolean loop = true;
    private ThemeColors themeColors;

    public MarqueeComponent() {
        super("Marquee", 40, 1);
    }

    public MarqueeComponent setText(String text) {
        this.text = text != null ? text : "";
                markDirty();
        return this;
    }

    public String getText() {
        return text;
    }

    public MarqueeComponent setSpeed(int millis) {
        this.speed = millis;
                markDirty();
        return this;
    }

    public MarqueeComponent setLoop(boolean loop) {
        this.loop = loop;
                markDirty();
        return this;
    }

    public MarqueeComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    /**
     * 刷新滚动位置（需要在外部定期调用或集成到动画系统）
     */
    public void tick() {
        long now = System.currentTimeMillis();
        if (now - lastScroll >= speed) {
            scrollOffset++;
            if (scrollOffset > text.length()) {
                scrollOffset = loop ? 0 : text.length();
            }
            lastScroll = now;
        }
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        String fgColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.WHITE;
        String accentColor = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);

        int displayWidth = width - 4;
        int textLen = text.length();

        if (textLen == 0) {
            output.append(borderColor).append("«").append(" ".repeat(displayWidth)).append("»").append(AnsiEscapes.RESET);
            return output.toString();
        }

        // 生成滚动文本
        StringBuilder display = new StringBuilder();
        String paddedText = text + "   "; // 结尾留白

        for (int i = 0; i < displayWidth; i++) {
            int srcIdx = (scrollOffset + i) % paddedText.length();
            display.append(paddedText.charAt(srcIdx));
        }

        output.append(borderColor).append("«").append(AnsiEscapes.RESET).append(" ");
        output.append(accentColor).append(display).append(AnsiEscapes.RESET);
        output.append(" ").append(borderColor).append("»").append(AnsiEscapes.RESET);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case 'r' -> { scrollOffset = 0; yield true; }
            default -> false;
        };
    }
}