package com.cli.example;

import java.util.List;

/**
 * 组件分类定义
 * 将 48 个 Feature 按功能分组
 */
public enum ComponentCategory {

    BASIC("Basic", "基础组件", List.of(
        "Button", "Label", "EditBox", "CheckBox", "Toggle",
        "Badge", "Chip", "Avatar", "Divider", "Separator",
        "Header", "Footer", "ScrollBar", "LinkLabel",
        "StatusIndicator"
    )),

    NAVIGATION("Navigation", "导航组件", List.of(
        "Tabs", "Sidebar", "Breadcrumb", "Pagination",
        "Steps", "Stepper", "Tree", "ListBox",
        "Menu", "ToolBar", "CommandBar", "NavigationView",
        "Pivot", "AppBar"
    )),

    DATA("Data Display", "数据展示", List.of(
        "Table", "Chart", "Card", "Stat",
        "ColorBlock", "Clock", "Calendar"
    )),

    INPUT("Input", "输入控件", List.of(
        "Slider", "Dropdown", "Search", "ColorPicker",
        "Counter", "Rating", "Textarea", "Form",
        "CheckListBox", "ComboBox", "PropertyGrid"
    )),

    FEEDBACK("Feedback", "反馈提示", List.of(
        "Alert", "Notification", "Tooltip", "Modal",
        "Dialog", "Progress", "ProgressRing", "ProgressSlider",
        "Spinner", "Marquee", "Timer", "Toast", "TaskDialog",
        "InfoBar", "ContentDialog", "TeachingTip", "Flyout"
    )),

    LAYOUT("Layout", "布局容器", List.of(
        "Layout", "Accordion", "Expander", "Charset", "GroupBox", "PopupWindow"
    ));

    private final String name;
    private final String description;
    private final List<String> componentNames;

    ComponentCategory(String name, String description, List<String> componentNames) {
        this.name = name;
        this.description = description;
        this.componentNames = componentNames;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public List<String> getComponentNames() { return componentNames; }
    public int getCount() { return componentNames.size(); }

    /**
     * 根据 Feature name 查找所属分类
     */
    public static ComponentCategory findCategory(String featureName) {
        for (ComponentCategory cat : values()) {
            if (cat.componentNames.contains(featureName)) {
                return cat;
            }
        }
        return BASIC; // 默认归入基础
    }

    /**
     * 所有分类（按声明顺序）
     */
    public static ComponentCategory[] ordered() {
        return values();
    }
}
