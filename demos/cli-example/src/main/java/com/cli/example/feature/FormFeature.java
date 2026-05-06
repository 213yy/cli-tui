package com.cli.example.feature;

import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;
import com.cli.tui.input.KeyResolver;

/**
 * 表单功能 - 支持 R 键重置提交状态
 * 注意：不画边框，边框由 ExampleApp 统一管理
 */
public class FormFeature extends FeatureAdapter {

    public FormFeature() { super("Form", "表单组件 - 输入控件与验证"); }

    private int focus = 0;
    private String name = "John Doe";
    private String email = "john@example.com";
    private String phone = "+86 138-0000-0000";
    private int gender = 0;
    private boolean agree = true;
    private boolean notify = false;
    private boolean submitted = false;

    @Override
    public String doRender(int width, int height, ThemeColors colors) {
        StringBuilder sb = new StringBuilder();

        // 标题（居中）
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(AnsiUtils.centerText("FormComponent 表单组件演示", width));
        sb.append(AnsiEscapes.RESET).append("\n\n");

        if (submitted) {
            sb.append(colors.goodFgAnsi()).append("[OK] Form submitted successfully!").append(AnsiEscapes.RESET).append("\n\n");
            sb.append(colors.mutedFgAnsi()).append("Press R to reset").append(AnsiEscapes.RESET);
            return sb.toString();
        }

        // 输入字段
        String[] labels = {"1. Name:", "2. Email:", "3. Phone:"};
        String[] values = {name, email, phone};

        for (int i = 0; i < labels.length; i++) {
            boolean focused = (focus == i);
            if (focused) sb.append(colors.highlightBgAnsi()).append(colors.highlightFgBoldAnsi());
            sb.append(labels[i]).append(" ");
            if (focused) sb.append(colors.highlightBgAnsi()).append(colors.highlightFgBoldAnsi());
            sb.append("[").append(values[i]).append("]").append(AnsiEscapes.RESET);
            sb.append("\n");
        }

        sb.append("\n");

        // Gender 行
        boolean genderFocused = (focus == 3);
        if (genderFocused) sb.append(colors.highlightBgAnsi()).append(colors.highlightFgBoldAnsi());
        sb.append(" 4. Gender:").append(AnsiEscapes.RESET).append(" ");
        String[] genders = {"Male", "Female", "Other"};
        for (int i = 0; i < genders.length; i++) {
            if (i == gender) {
                sb.append(genderFocused ? colors.highlightBgAnsi() : colors.infoFgAnsi());
                sb.append(" * ").append(genders[i]).append(" ");
            } else {
                sb.append(colors.mutedFgAnsi()).append(" o  ").append(genders[i]).append(" ");
            }
            sb.append(AnsiEscapes.RESET);
        }
        sb.append("\n\n");

        // Checkboxes
        if (focus == 4) sb.append(colors.highlightBgAnsi()).append(colors.highlightFgBoldAnsi());
        sb.append(agree ? colors.goodFgAnsi() : colors.mutedFgAnsi());
        sb.append(agree ? "[x]" : "[ ]").append(AnsiEscapes.RESET).append(" Agree to Terms").append(AnsiEscapes.RESET);
        sb.append("\n");

        if (focus == 5) sb.append(colors.highlightBgAnsi()).append(colors.highlightFgBoldAnsi());
        sb.append(notify ? colors.goodFgAnsi() : colors.mutedFgAnsi());
        sb.append(notify ? "[x]" : "[ ]").append(AnsiEscapes.RESET).append(" Notify on updates").append(AnsiEscapes.RESET);
        sb.append("\n\n");

        sb.append(colors.mutedFgAnsi());
        sb.append("[j/k] 移动  [Space/Enter] 切换/提交  [R] 重置").append(AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (submitted) {
            if (key == 'r' || key == 'R') {
                reset();
            }
            return;
        }

        if (key == 'k' || key == KeyResolver.KEY_UP) {
            focus = (focus - 1 + 6) % 6;
        } else if (key == 'j' || key == KeyResolver.KEY_DOWN) {
            focus = (focus + 1) % 6;
        } else if (key == ' ' || key == KeyResolver.KEY_RIGHT) {
            toggleCurrent();
        } else if (key == '\n' || key == '\r') {
            if (focus == 3) gender = (gender + 1) % 3;
            else if (focus == 4 && agree) submitted = true;
        }
    }

    private void toggleCurrent() {
        switch (focus) {
            case 3 -> gender = (gender + 1) % 3;
            case 4 -> agree = !agree;
            case 5 -> notify = !notify;
        }
    }

    @Override
    public void reset() {
        focus = 0;
        name = "John Doe";
        email = "john@example.com";
        phone = "+86 138-0000-0000";
        gender = 0;
        agree = true;
        notify = false;
        submitted = false;
    }
}
