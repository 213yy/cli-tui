package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 旋转动画组件
 */
public class SpinnerComponent extends BaseComponent {

    private int frame = 0;
    private String[] frames = {"|", "/", "-", "\\"};
    private ThemeColors themeColors;

    public SpinnerComponent() {
        super("Spinner", 3, 1);
    }

    public SpinnerComponent setFrames(String[] frames) {
        this.frames = frames;
        return this;
    }

    public SpinnerComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    public void tick() {
        frame = (frame + 1) % frames.length;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String color = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        output.append(color).append(frames[frame]).append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
