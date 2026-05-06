package com.cli.example.feature;

import com.cli.tui.component.ColorPickerComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 颜色选择器功能 - 颜色选择
 */
public class ColorPickerFeature extends FeatureAdapter {

    private final ColorPickerComponent colorPicker;

    public ColorPickerFeature() {
        super("ColorPicker", "颜色选择 - 颜色拾取");
        this.colorPicker = new ColorPickerComponent();
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        colorPicker.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("ColorPickerComponent 颜色选择组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 颜色选择器（保持合适宽度）
        colorPicker.resize(Math.min(60, width), colorPicker.getHeight());
        sb.append(colorPicker.render()).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        colorPicker.handleKey(key);
    }

    @Override
    public void reset() {
        // ColorPickerComponent 无需重置
    }
}
