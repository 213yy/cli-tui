package com.cli.tui.popup;

import com.cli.tui.component.PopupWindow;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

/**
 * 弹出窗口管理器（管理多个 PopupWindow 的 Z-order、焦点、打开/关闭栈）
 */
public class PopupManager {

    private final Deque<PopupWindow> popupStack = new ArrayDeque<>();

    /** 展示弹窗：入栈并设置 zIndex */
    public void showPopup(PopupWindow popup) {
        popupStack.push(popup);
        popup.setZIndex(popupStack.size());
        popup.setFocused(true);
        // 下层弹窗失去焦点
        Iterator<PopupWindow> it = popupStack.iterator();
        if (it.hasNext()) {
            it.next(); // 跳过栈顶（刚加入的）
        }
        while (it.hasNext()) {
            it.next().setFocused(false);
        }
    }

    /** 关闭栈顶弹窗 */
    public void closeTopPopup() {
        if (popupStack.isEmpty()) return;
        PopupWindow closed = popupStack.pop();
        closed.setFocused(false);
        // 恢复下层弹窗焦点
        if (!popupStack.isEmpty()) {
            popupStack.peek().setFocused(true);
        }
    }

    /** 关闭所有弹窗 */
    public void closeAll() {
        for (PopupWindow popup : popupStack) {
            popup.setFocused(false);
        }
        popupStack.clear();
    }

    /** 获取栈顶弹窗 */
    public PopupWindow getTopPopup() {
        return popupStack.peek();
    }

    /** 是否有弹窗打开 */
    public boolean isPopupOpen() {
        return !popupStack.isEmpty();
    }

    /** 弹窗数量 */
    public int size() {
        return popupStack.size();
    }

    /**
     * 按键先分发给栈顶弹窗；如果未消费，返回 false
     * 如果栈顶弹窗消费了关闭键（X/ESC），自动从栈中移除
     */
    public boolean handleKey(int key) {
        if (popupStack.isEmpty()) {
            return false;
        }
        PopupWindow top = popupStack.peek();
        boolean consumed = top.handleKey(key);
        if (consumed && (key == 'x' || key == 'X' || key == 27)) {
            closeTopPopup();
        }
        return consumed;
    }

    /**
     * 渲染所有弹窗（按栈顺序，从底到顶）
     * 每行输出以 ANSI moveTo 开头，TuiApp 会识别为 overlay
     */
    public String render() {
        StringBuilder sb = new StringBuilder();
        // 按栈底到栈顶顺序渲染（迭代器从栈顶到栈底，需要反转）
        Deque<PopupWindow> temp = new ArrayDeque<>();
        for (PopupWindow popup : popupStack) {
            temp.push(popup);
        }
        for (PopupWindow popup : temp) {
            sb.append(popup.render());
            sb.append('\n');
        }
        // 移除末尾多余的换行
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '\n') {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }
}
