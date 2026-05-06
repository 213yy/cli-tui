package com.cli.tui.input;

import com.cli.tui.component.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 焦点管理器 — 支持策略、分组、焦点样式
 */
public class FocusManager {

    /** 焦点导航策略 */
    public enum FocusPolicy {
        /** 循环导航（默认） */
        CYCLIC,
        /** 到达末尾停止 */
        STOP_AT_ENDS,
        /** 自定义（由外部控制） */
        CUSTOM
    }

    private final List<Component> focusChain = new ArrayList<>();
    private final Map<String, List<Component>> focusGroups = new ConcurrentHashMap<>();
    private int focusIndex = 0;
    private Component currentFocus = null;
    private FocusPolicy policy = FocusPolicy.CYCLIC;
    private String activeGroup = null;

    /**
     * 注册组件到焦点链
     */
    public void register(Component component) {
        if (!focusChain.contains(component)) {
            focusChain.add(component);
        }
    }

    /**
     * 注册组件到焦点分组
     */
    public void register(Component component, String group) {
        register(component);
        focusGroups.computeIfAbsent(group, k -> new ArrayList<>()).add(component);
    }

    /**
     * 从焦点链移除组件
     */
    public void unregister(Component component) {
        focusChain.remove(component);
        focusGroups.values().forEach(list -> list.remove(component));
        if (currentFocus == component) {
            currentFocus = null;
            focusIndex = Math.min(focusIndex, Math.max(0, focusChain.size() - 1));
        }
    }

    /**
     * 设置焦点到指定组件
     */
    public void setFocus(Component component) {
        List<Component> chain = getActiveChain();
        int idx = chain.indexOf(component);
        if (idx >= 0) {
            if (currentFocus != null) {
                currentFocus.setFocused(false);
            }
            focusIndex = idx;
            currentFocus = component;
            currentFocus.setFocused(true);
        }
    }

    /**
     * 获取当前焦点组件
     */
    public Component getCurrentFocus() {
        return currentFocus;
    }

    /**
     * 焦点切换到下一个组件
     */
    public void focusNext() {
        List<Component> chain = getActiveChain();
        if (chain.isEmpty()) return;
        if (currentFocus != null) {
            currentFocus.setFocused(false);
        }
        switch (policy) {
            case CYCLIC -> focusIndex = (focusIndex + 1) % chain.size();
            case STOP_AT_ENDS -> focusIndex = Math.min(focusIndex + 1, chain.size() - 1);
            case CUSTOM -> {} // 不自动切换
        }
        currentFocus = chain.get(focusIndex);
        currentFocus.setFocused(true);
    }

    /**
     * 焦点切换到上一个组件
     */
    public void focusPrevious() {
        List<Component> chain = getActiveChain();
        if (chain.isEmpty()) return;
        if (currentFocus != null) {
            currentFocus.setFocused(false);
        }
        switch (policy) {
            case CYCLIC -> focusIndex = (focusIndex - 1 + chain.size()) % chain.size();
            case STOP_AT_ENDS -> focusIndex = Math.max(focusIndex - 1, 0);
            case CUSTOM -> {} // 不自动切换
        }
        currentFocus = chain.get(focusIndex);
        currentFocus.setFocused(true);
    }

    /**
     * 处理按键事件
     * @return true 如果事件被处理
     */
    public boolean handleKey(int key) {
        if (currentFocus != null && currentFocus.handleKey(key)) {
            return true;
        }

        // Tab 切换焦点
        if (key == KeyEvent.VK_TAB) {
            focusNext();
            return true;
        }

        // Shift+Tab 反向切换
        if (key == KeyEvent.VK_TAB + 0x1000) { // 自定义 Shift+Tab 编码
            focusPrevious();
            return true;
        }

        return false;
    }

    // ========== 策略和分组 ==========

    /** 设置焦点导航策略 */
    public void setPolicy(FocusPolicy policy) {
        this.policy = policy;
    }

    /** 获取焦点导航策略 */
    public FocusPolicy getPolicy() {
        return policy;
    }

    /** 激活焦点分组（null 表示使用全局链） */
    public void setActiveGroup(String group) {
        this.activeGroup = group;
        this.focusIndex = 0;
        // 重置焦点
        if (currentFocus != null) {
            currentFocus.setFocused(false);
            currentFocus = null;
        }
    }

    /** 获取当前活跃分组 */
    public String getActiveGroup() {
        return activeGroup;
    }

    /** 获取焦点分组中的组件 */
    public List<Component> getGroupComponents(String group) {
        List<Component> list = focusGroups.get(group);
        return list != null ? List.copyOf(list) : List.of();
    }

    /** 获取当前活跃链（分组或全局） */
    private List<Component> getActiveChain() {
        if (activeGroup != null) {
            List<Component> group = focusGroups.get(activeGroup);
            return group != null ? group : List.of();
        }
        return focusChain;
    }

    /**
     * 清空焦点链
     */
    public void clear() {
        focusChain.clear();
        focusGroups.clear();
        currentFocus = null;
        focusIndex = 0;
        activeGroup = null;
    }
}
