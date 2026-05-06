package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 对话框组件
 */
public class Dialog extends BaseComponent {

    private String title;
    private Component content;
    private List<Button> buttons = new ArrayList<>();
    private int selectedButton = 0;
    private Consumer<Integer> onButtonSelect = null;
    private String borderColor;

    public Dialog(String title, int width, int height) {
        super("Dialog", width, height);
        this.title = title;
        this.borderColor = AnsiEscapes.fg256(255, 140, 66);
    }

    public Dialog setContent(Component content) {
        this.content = content;
                markDirty();
        return this;
    }

    public Dialog addButton(String label) {
        buttons.add(new Button(label));
                markDirty();
        return this;
    }

    public Dialog addButton(String label, Consumer<Integer> action) {
        Button btn = new Button(label);
        btn.setAction(() -> action.accept(selectedButton));
        buttons.add(btn);
                markDirty();
        return this;
    }

    public Dialog setOnButtonSelect(Consumer<Integer> callback) {
        this.onButtonSelect = callback;
        return this;
    }

    public int getSelectedButton() {
        return selectedButton;
    }

    public void setSelectedButton(int index) {
        if (index >= 0 && index < buttons.size()) {
            selectedButton = index;
        }
    }

    /** 使用 ThemeColors 设置颜色 */
    public Dialog theme(ThemeColors colors) {
        if (colors != null) {
            this.borderColor = colors.borderFgAnsi();
        markDirty();

        }
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        int innerW = width - 2;

        // 顶部边框
        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(RESET);
        output.append("\n");

        // 标题行
        output.append(borderColor).append(borderChars.vertical()).append(RESET);
        int titlePad = (innerW - AnsiEscapes.stripAnsiLen(title)) / 2;
        output.append(" ".repeat(titlePad));
        output.append(AnsiEscapes.BOLD).append(title).append(RESET);
        output.append(" ".repeat(innerW - titlePad - AnsiEscapes.stripAnsiLen(title)));
        output.append(borderColor).append(borderChars.vertical()).append(RESET);
        output.append("\n");

        // 分隔线
        output.append(borderColor).append(borderChars.tRight()).append(borderChars.hLine(Math.max(0, innerW - 2))).append(borderChars.tLeft()).append(RESET);
        output.append("\n");

        // 内容区
        if (content != null) {
            output.append(content.render());
        }

        // 按钮行
        output.append(borderColor).append(borderChars.vertical()).append(RESET);
        renderButtons();
        output.append(borderColor).append(borderChars.vertical()).append(RESET);
        output.append("\n");

        // 底部边框
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(RESET);
        output.append("\n");

        return output.toString();
    }

    private void renderButtons() {
        int innerW = width - 2;
        if (buttons.isEmpty()) {
            output.append(" ".repeat(innerW));
            return;
        }

        // 计算按钮总宽度：[ label ] + 间隔
        int totalBtnWidth = 0;
        for (Button btn : buttons) {
            totalBtnWidth += btn.getLabel().length() + 4; // [ label ]
        }
        totalBtnWidth += Math.max(0, buttons.size() - 1); // 按钮间间隔

        int startX = Math.max(0, (innerW - totalBtnWidth) / 2);
        int endPad = Math.max(0, innerW - startX - totalBtnWidth);

        // 左填充
        output.append(" ".repeat(startX));

        for (int i = 0; i < buttons.size(); i++) {
            Button btn = buttons.get(i);
            boolean isSelected = (i == selectedButton);
            String label = btn.getLabel();

            if (isSelected) {
                output.append("[ ").append(AnsiEscapes.BOLD).append(label).append(RESET).append(" ]");
            } else {
                output.append("[ ").append(label).append(" ]");
            }
            if (i < buttons.size() - 1) {
                output.append(" ");
            }
        }

        // 右填充
        output.append(" ".repeat(endPad));
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT -> {
                if (selectedButton > 0) {
                    selectedButton--;
                    if (onButtonSelect != null) onButtonSelect.accept(selectedButton);
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT -> {
                if (selectedButton < buttons.size() - 1) {
                    selectedButton++;
                    if (onButtonSelect != null) onButtonSelect.accept(selectedButton);
                }
                yield true;
            }
            case '\n', '\r' -> {
                if (!buttons.isEmpty() && selectedButton >= 0 && selectedButton < buttons.size()) {
                    buttons.get(selectedButton).click();
                }
                yield true;
            }
            default -> false;
        };
    }

    /**
     * 内部按钮类
     */
    public static class Button {
        private final String label;
        private Runnable action;

        public Button(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public void setAction(Runnable action) {
            this.action = action;
        }

        public void click() {
            if (action != null) {
                action.run();
            }
        }
    }
}