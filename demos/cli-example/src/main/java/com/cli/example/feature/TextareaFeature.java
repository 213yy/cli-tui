package com.cli.example.feature;

import com.cli.tui.component.TextareaComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 多行文本功能 - Textarea
 */
public class TextareaFeature extends FeatureAdapter {

    private final TextareaComponent textarea;

    public TextareaFeature() {
        super("Textarea", "文本框 - 多行输入");
        this.textarea = new TextareaComponent(50, 8);
        textarea.setText("This is a multi-line text area.\nYou can type multiple lines of text.");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        textarea.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("TextareaComponent 多行文本组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 文本区域（保持合适宽度）
        textarea.resize(Math.min(50, width), textarea.getHeight());
        sb.append(textarea.render()).append("\n\n");

        // 状态信息
        String text = textarea.getText();
        sb.append(colors.accentFgAnsi()).append("  >> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("Chars: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.infoFgAnsi()).append(text.length()).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        textarea.handleKey(key);
    }

    @Override
    public void reset() {
        textarea.setText("This is a multi-line text area.\nYou can type multiple lines of text.");
    }
}
