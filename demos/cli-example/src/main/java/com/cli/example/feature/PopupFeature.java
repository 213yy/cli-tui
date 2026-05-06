package com.cli.example.feature;

import com.cli.tui.component.PopupWindow;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.popup.PopupManager;
import com.cli.tui.theme.ThemeColors;

import java.util.Random;

/**
 * 弹出窗口功能示例
 * 展示可移动缩放的多窗口弹窗
 */
public class PopupFeature extends FeatureAdapter {

    private final PopupManager popupManager = new PopupManager();
    private final Random random = new Random();
    private ThemeColors colors;
    private int screenW;
    private int screenH;

    public PopupFeature() {
        super("PopupWindow", "弹出窗口 - 可移动缩放的多窗口弹窗");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        this.colors = colors;
        this.screenW = width;
        this.screenH = height;

        // 初始化三个示例弹窗（仅在首次渲染且弹窗栈为空时）
        if (!popupManager.isPopupOpen()) {
            initPopups();
        }

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(AnsiUtils.centerText("PopupWindow 弹出窗口组件演示", innerW));
        sb.append(AnsiEscapes.RESET).append("\n\n");

        // 背景提示
        sb.append(colors.mutedFgAnsi());
        sb.append(AnsiUtils.centerText("[背景内容 - 多窗口 overlay 覆盖层]", innerW));
        sb.append(AnsiEscapes.RESET).append("\n\n");

        // 填充剩余行，确保正常内容恰好 height 行
        String normalContent = sb.toString();
        int normalLines = normalContent.split("\n", -1).length;
        for (int i = normalLines; i < height; i++) {
            sb.append("\n");
        }

        // 弹窗层（overlay，每行以 moveTo 开头，位于 height 行之外）
        String popupRender = popupManager.render();
        if (!popupRender.isEmpty()) {
            sb.append(popupRender).append("\n");
        }

        // 操作提示（overlay，通过 moveTo 定位到底部）
        String hint = "Ctrl+方向键 移动  X/ESC 关闭顶层  N 新建窗口";
        sb.append(AnsiEscapes.moveTo(1, height - 1));
        sb.append(colors.statusBgAnsi()).append(colors.statusFgAnsi());
        sb.append(AnsiUtils.centerText(hint, innerW));
        sb.append(AnsiEscapes.RESET);

        return sb.toString();
    }

    /** 初始化三个示例弹窗 */
    private void initPopups() {
        // 窗口1：欢迎信息，位置 (10, 5)
        PopupWindow popup1 = new PopupWindow("欢迎", 24, 6);
        popup1.setPosition(10, 5);
        popup1.setCloseable(true);
        popup1.setMovable(true);
        popup1.setResizable(true);
        popup1.theme(colors);
        popupManager.showPopup(popup1);

        // 窗口2：操作说明，位置 (30, 8)
        PopupWindow popup2 = new PopupWindow("操作说明", 26, 7);
        popup2.setPosition(30, 8);
        popup2.setCloseable(true);
        popup2.setMovable(true);
        popup2.setResizable(true);
        popup2.theme(colors);
        popupManager.showPopup(popup2);

        // 窗口3：状态详情，位置 (15, 12)
        PopupWindow popup3 = new PopupWindow("状态详情", 22, 5);
        popup3.setPosition(15, 12);
        popup3.setCloseable(true);
        popup3.setMovable(true);
        popup3.setResizable(true);
        popup3.theme(colors);
        popupManager.showPopup(popup3);
    }

    /** 新建一个随机位置的弹窗 */
    private void createRandomPopup() {
        int px = random.nextInt(Math.max(1, screenW - 30)) + 2;
        int py = random.nextInt(Math.max(1, screenH - 10)) + 2;
        int pw = random.nextInt(10) + 18;
        int ph = random.nextInt(6) + 4;

        String[] titles = {"新窗口", "提示", "消息", "详情", "通知"};
        String title = titles[random.nextInt(titles.length)];

        PopupWindow popup = new PopupWindow(title, pw, ph);
        popup.setPosition(px, py);
        popup.setCloseable(true);
        popup.setMovable(true);
        popup.setResizable(true);
        popup.theme(colors);
        popupManager.showPopup(popup);
    }

    @Override
    public void handleKey(int key) {
        // N/n：新建窗口
        if (key == 'n' || key == 'N') {
            createRandomPopup();
            return;
        }

        // X/x 或 ESC：关闭顶层弹窗
        if (key == 'x' || key == 'X' || key == 27) {
            popupManager.closeTopPopup();
            return;
        }

        // Ctrl+方向键：移动顶层弹窗
        PopupWindow top = popupManager.getTopPopup();
        if (top != null && top.isMovable()) {
            int dx = 0, dy = 0;
            switch (key) {
                case KeyResolver.KEY_CTRL_UP -> dy = -1;
                case KeyResolver.KEY_CTRL_DOWN -> dy = 1;
                case KeyResolver.KEY_CTRL_LEFT -> dx = -1;
                case KeyResolver.KEY_CTRL_RIGHT -> dx = 1;
            }
            if (dx != 0 || dy != 0) {
                top.moveBy(dx, dy);
                return;
            }
        }

        // Ctrl+Shift+方向键：调整顶层弹窗大小
        if (top != null && top.isResizable()) {
            int dw = 0, dh = 0;
            switch (key) {
                case KeyResolver.KEY_CTRL_SHIFT_UP -> dh = -1;
                case KeyResolver.KEY_CTRL_SHIFT_DOWN -> dh = 1;
                case KeyResolver.KEY_CTRL_SHIFT_LEFT -> dw = -1;
                case KeyResolver.KEY_CTRL_SHIFT_RIGHT -> dw = 1;
            }
            if (dw != 0 || dh != 0) {
                top.resizeBy(dw, dh);
                return;
            }
        }

        // 其他键分发给弹窗管理器
        popupManager.handleKey(key);
    }

    @Override
    public void reset() {
        popupManager.closeAll();
    }
}
