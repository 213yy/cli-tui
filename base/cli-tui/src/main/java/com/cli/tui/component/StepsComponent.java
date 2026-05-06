package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 步骤指示器组件 - 显示进度步骤
 */
public class StepsComponent extends BaseComponent {

    private String[] steps = {};
    private int currentStep = 0;
    private ThemeColors themeColors;

    public StepsComponent() {
        super("Steps", 50, 4);
    }

    public StepsComponent setSteps(String[] steps) {
        this.steps = steps != null ? steps : new String[0];
        this.currentStep = Math.min(currentStep, this.steps.length - 1);
        return this;
    }

    public StepsComponent setCurrentStep(int step) {
        if (step >= 0 && step < steps.length) {
            this.currentStep = step; markDirty();}
        return this;
    }

    public int getCurrentStep() {
        return currentStep;
    }

    public StepsComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        if (steps.length == 0) {
            renderEmptyState();
            return output.toString();
        }

        String borderC = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String doneC = themeColors != null ? themeColors.goodFgAnsi() : AnsiEscapes.fg256(0, 200, 100);
        String activeC = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String pendingC = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        int totalInner = width - 2;
        int stepWidth = totalInner / steps.length;
        if (stepWidth < 4) stepWidth = 4;
        int remainder = totalInner - stepWidth * steps.length;

        // 顶部边框
        output.append(borderC).append(borderChars.topLeft());
        output.append(borderChars.hLine(totalInner));
        output.append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        // 步骤编号行
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        for (int i = 0; i < steps.length; i++) {
            String display;
            if (i < currentStep) {
                display = "✓ ";  // 已完成
            } else if (i == currentStep) {
                display = ">" + (i + 1);  // 当前
            } else {
                display = " " + (i + 1);  // 待处理
            }
            int cellW = stepWidth + (i < remainder ? 1 : 0);
            output.append(centerText(display, cellW));
        }
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 步骤名称行
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        for (int i = 0; i < steps.length; i++) {
            String name = steps[i];
            int cellW = stepWidth + (i < remainder ? 1 : 0);
            if (name.length() > cellW - 1) {
                name = name.substring(0, Math.max(1, cellW - 3)) + "..";
            }
            String color = i < currentStep ? doneC : (i == currentStep ? activeC : pendingC);
            output.append(color).append(centerText(name, cellW)).append(AnsiEscapes.RESET);
        }
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 连接线行（如果有多步）
        if (steps.length > 1) {
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            for (int i = 0; i < steps.length; i++) {
                int cellW = stepWidth + (i < remainder ? 1 : 0);
                String connector = i < currentStep ? borderChars.hLine(Math.max(0, cellW)) :
                                 (i == currentStep ? borderChars.hLine(cellW / 2) + "→" + borderChars.hLine(Math.max(0, cellW - cellW / 2 - 1)) :
                                  borderChars.hLine(Math.max(0, cellW)));
                output.append(connector);
            }
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        }

        // 底部边框
        output.append(borderC).append(borderChars.bottomLeft());
        output.append(borderChars.hLine(width - 2));
        output.append(borderChars.bottomRight()).append(AnsiEscapes.RESET);

        return output.toString();
    }

    private void renderEmptyState() {
        String borderC = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String mutedC = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        output.append(borderC).append(borderChars.topLeft());
        output.append(borderChars.hLine(width - 2));
        output.append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        output.append(mutedC).append(centerText("No steps defined", width - 2)).append(AnsiEscapes.RESET);
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        output.append(borderC).append(borderChars.bottomLeft());
        output.append(borderChars.hLine(width - 2));
        output.append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
    }

    private String centerText(String text, int width) {
        if (text == null) text = "";
        int len = AnsiUtils.visibleLength(text);
        if (len >= width) {
            return text.substring(0, Math.max(0, width - 1)) + " ";
        }
        int pad = width - len;
        return " ".repeat(pad / 2) + text + " ".repeat(pad - pad / 2);
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT, 'h' -> {
                if (currentStep > 0) currentStep--;
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT, 'l' -> {
                if (currentStep < steps.length - 1) currentStep++;
                yield true;
            }
            default -> false;
        };
    }
}