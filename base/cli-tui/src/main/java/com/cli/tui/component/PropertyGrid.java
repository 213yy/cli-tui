package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 属性表格组件 - 类似 Windows 属性对话框的键值对表格
 * 左列显示属性名，右列显示属性值，支持分组、选中高亮和编辑
 */
public class PropertyGrid extends BaseComponent {

    /** 属性定义 */
    public static class Property {
        public final String name;      // 属性名
        public String value;           // 属性值
        public final boolean editable; // 是否可编辑
        public final String category;  // 可选分组名

        public Property(String name, String value, boolean editable, String category) {
            this.name = name;
            this.value = value;
            this.editable = editable;
            this.category = category;
        }
    }

    /** 渲染条目（分组行或属性行） */
    private static class RenderEntry {
        final boolean isCategory;   // true=分组行, false=属性行
        final String category;      // 分组名（仅分组行有效）
        final int propertyIndex;    // 属性索引（仅属性行有效）

        RenderEntry(boolean isCategory, String category, int propertyIndex) {
            this.isCategory = isCategory;
            this.category = category;
            this.propertyIndex = propertyIndex;
        }
    }

    private final List<Property> properties = new ArrayList<>();
    private final List<RenderEntry> renderEntries = new ArrayList<>();
    private int selectedIndex = 0;      // 当前选中的属性索引
    private int scrollOffset = 0;       // 渲染条目滚动偏移
    private boolean showHeader = false; // 是否显示表头
    private boolean editing = false;    // 是否处于编辑模式
    private String editBuffer = "";     // 编辑缓冲区
    private int editingPropertyIndex = -1; // 正在编辑的属性索引

    public PropertyGrid(int width, int height) {
        super("PropertyGrid", width, height);
    }

    /** 添加属性（不可编辑，无分组） */
    public PropertyGrid addProperty(String name, String value) {
        return addProperty(name, value, false);
    }

    /** 添加属性（指定是否可编辑，无分组） */
    public PropertyGrid addProperty(String name, String value, boolean editable) {
        properties.add(new Property(name, value, editable, null));
        rebuildRenderEntries();
                markDirty();
        return this;
    }

    /** 添加属性（完整参数） */
    public PropertyGrid addProperty(String name, String value, boolean editable, String category) {
        properties.add(new Property(name, value, editable, category));
        rebuildRenderEntries();
                markDirty();
        return this;
    }

    /** 设置指定索引属性的值 */
    public void setValue(int index, String value) {
        if (index >= 0 && index < properties.size()) {
            properties.get(index).value = value;
        }
    }

    /** 向上移动选择 */
    public void moveUp() {
        if (properties.isEmpty()) return;
        // 在渲染条目中找到当前选中属性对应的位置，然后向前找上一个属性行
        int currentRenderIdx = findRenderIndexByProperty(selectedIndex);
        for (int i = currentRenderIdx - 1; i >= 0; i--) {
            if (!renderEntries.get(i).isCategory) {
                selectedIndex = renderEntries.get(i).propertyIndex;
                adjustScroll();
                break;
            }
        }
    }

    /** 向下移动选择 */
    public void moveDown() {
        if (properties.isEmpty()) return;
        int currentRenderIdx = findRenderIndexByProperty(selectedIndex);
        for (int i = currentRenderIdx + 1; i < renderEntries.size(); i++) {
            if (!renderEntries.get(i).isCategory) {
                selectedIndex = renderEntries.get(i).propertyIndex;
                adjustScroll();
                break;
            }
        }
    }

    /** 获取当前选中的属性索引 */
    public int getSelectedIndex() {
        return selectedIndex;
    }

    /** 获取当前选中的属性 */
    public Property getSelectedProperty() {
        if (selectedIndex >= 0 && selectedIndex < properties.size()) {
            return properties.get(selectedIndex);
        }
        return null;
    }

    /** 获取指定索引的属性 */
    public Property getProperty(int index) {
        if (index >= 0 && index < properties.size()) {
            return properties.get(index);
        }
        return null;
    }

    /** 设置是否显示表头 */
    public PropertyGrid setShowHeader(boolean show) {
        this.showHeader = show;
        return this;
    }

    /** 是否正在编辑 */
    public boolean isEditing() {
        return editing;
    }

    /** 使用 ThemeColors 设置主题 */
    public PropertyGrid theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    /** 开始编辑指定属性 */
    public void startEdit(int index) {
        if (index < 0 || index >= properties.size()) return;
        Property p = properties.get(index);
        if (!p.editable) return;
        editing = true;
        editingPropertyIndex = index;
        editBuffer = p.value;
    }

    /** 确认编辑 */
    public void confirmEdit() {
        if (editing && editingPropertyIndex >= 0) {
            properties.get(editingPropertyIndex).value = editBuffer;
        }
        editing = false;
        editingPropertyIndex = -1;
        editBuffer = "";
    }

    /** 取消编辑 */
    public void cancelEdit() {
        editing = false;
        editingPropertyIndex = -1;
        editBuffer = "";
    }

    /** 获取属性数量 */
    public int getPropertyCount() {
        return properties.size();
    }

    /** 清空所有属性 */
    public void clear() {
        properties.clear();
        rebuildRenderEntries();
        selectedIndex = 0;
        scrollOffset = 0;
        editing = false;
        editingPropertyIndex = -1;
        editBuffer = "";
    }

    // ========== 内部辅助方法 ==========

    private void rebuildRenderEntries() {
        renderEntries.clear();
        String lastCategory = null;
        for (int i = 0; i < properties.size(); i++) {
            Property p = properties.get(i);
            if (p.category != null && !p.category.isEmpty() && !p.category.equals(lastCategory)) {
                renderEntries.add(new RenderEntry(true, p.category, -1));
                lastCategory = p.category;
            }
            renderEntries.add(new RenderEntry(false, null, i));
        }
    }

    private int findRenderIndexByProperty(int propIndex) {
        for (int i = 0; i < renderEntries.size(); i++) {
            RenderEntry e = renderEntries.get(i);
            if (!e.isCategory && e.propertyIndex == propIndex) {
                return i;
            }
        }
        return 0;
    }

    private int getVisibleRows() {
        int rows = height - 2; // 减去顶底边框
        if (showHeader) rows -= 1;
        return Math.max(1, rows);
    }

    private void adjustScroll() {
        int visible = getVisibleRows();
        int selRenderIdx = findRenderIndexByProperty(selectedIndex);
        if (selRenderIdx < scrollOffset) {
            scrollOffset = selRenderIdx;
        } else if (selRenderIdx >= scrollOffset + visible) {
            scrollOffset = selRenderIdx - visible + 1;
        }
        // 边界保护
        int maxOffset = Math.max(0, renderEntries.size() - visible);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxOffset));
    }

    // ========== 渲染 ==========

    @Override
    protected String doRender() {
        output.setLength(0);

        String borderC = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String highlightBg = themeColors != null ? themeColors.highlightBgAnsi() : AnsiEscapes.bg256(0, 80, 120);
        String highlightFg = themeColors != null ? themeColors.highlightFgAnsi() : "";
        String accentFg = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(0, 204, 204);
        String mutedFg = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String fg = themeColors != null ? themeColors.fgAnsi() : "";
        String reset = AnsiEscapes.RESET;

        int innerW = Math.max(4, width - 2); // 去掉左右边框后的内宽
        int contentW = Math.max(1, innerW - 2); // 左右各留1空格
        int sepWidth = 3; // " : "
        int nameWidth = Math.max(3, (contentW - sepWidth) / 2);
        int valueWidth = Math.max(3, contentW - sepWidth - nameWidth);
        int visibleRows = getVisibleRows();

        // 顶边框
        output.append(borderC).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(reset).append("\n");

        // 可选表头
        if (showHeader) {
            output.append(borderC).append(borderChars.vertical()).append(reset);
            String headerText = " Property";
            String valueText = "Value ";
            String headerLine = " " + leftAlign(headerText, nameWidth) + "   " + leftAlign(valueText, valueWidth) + " ";
            // 如果 headerLine 长度不对，用空格补齐
            int headerLineDw = AnsiUtils.displayWidth(stripAnsi(headerLine));
            if (headerLineDw < innerW) {
                headerLine += " ".repeat(innerW - headerLineDw);
            } else if (headerLineDw > innerW) {
                headerLine = AnsiUtils.truncateToWidth(headerLine, innerW);
            }
            output.append(AnsiEscapes.BOLD).append(headerLine).append(reset);
            output.append(borderC).append(borderChars.vertical()).append(reset).append("\n");
        }

        // 渲染可见区域
        int end = Math.min(scrollOffset + visibleRows, renderEntries.size());
        for (int i = scrollOffset; i < end; i++) {
            RenderEntry entry = renderEntries.get(i);
            if (entry.isCategory) {
                renderCategoryRow(entry.category, innerW, borderC, accentFg, reset);
            } else {
                Property p = properties.get(entry.propertyIndex);
                boolean isSelected = (entry.propertyIndex == selectedIndex);
                boolean isEditing = (editing && entry.propertyIndex == editingPropertyIndex);
                renderPropertyRow(p, isSelected, isEditing, innerW, nameWidth, valueWidth,
                    borderC, highlightBg, highlightFg, fg, mutedFg, reset);
            }
        }

        // 填充空白行（保持边框对齐）
        int renderedCount = end - scrollOffset;
        for (int i = renderedCount; i < visibleRows; i++) {
            output.append(borderC).append(borderChars.vertical()).append(reset);
            output.append(" ".repeat(innerW));
            output.append(borderC).append(borderChars.vertical()).append(reset).append("\n");
        }

        // 底边框
        output.append(borderC).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(reset);

        return output.toString();
    }

    private void renderCategoryRow(String category, int innerW, String borderC, String accentFg, String reset) {
        String prefix = "─ " + category + " ";
        int prefixDw = AnsiUtils.displayWidth(prefix);

        // 分组行总宽度应与普通数据行一致 = innerW（在 vertical + ... + vertical 内部）
        // tRight(1) + prefix + hLine(lineWidth) + tLeft(1) = innerW
        // lineWidth = innerW - prefixDw - 2
        int maxPrefix = Math.max(4, innerW - 4);
        if (prefixDw > maxPrefix) {
            prefix = AnsiUtils.truncateToWidth(prefix, maxPrefix);
            prefixDw = AnsiUtils.displayWidth(prefix);
        }
        int lineWidth = Math.max(0, innerW - prefixDw - 2);

        output.append(borderC).append(borderChars.tRight()).append(reset);
        output.append(accentFg).append(prefix).append(reset);
        if (lineWidth > 0) {
            output.append(borderC).append(borderChars.hLine(lineWidth)).append(reset);
        }
        output.append(borderC).append(borderChars.tLeft()).append(reset).append("\n");
    }

    private void renderPropertyRow(Property p, boolean isSelected, boolean isEditing,
                                   int innerW, int nameWidth, int valueWidth,
                                   String borderC, String highlightBg, String highlightFg,
                                   String fg, String mutedFg, String reset) {
        output.append(borderC).append(borderChars.vertical()).append(reset);

        // 编辑模式下的光标闪烁
        boolean showCursor = false;
        String displayValue = p.value;
        if (isEditing) {
            displayValue = editBuffer;
            // 每 500ms 闪烁一次
            showCursor = (System.currentTimeMillis() / 500) % 2 == 0;
        }

        // 截断属性名和值到指定宽度
        String nameStr = AnsiUtils.truncateToWidth(p.name != null ? p.name : "", nameWidth);
        String valueStr = AnsiUtils.truncateToWidth(displayValue != null ? displayValue : "", valueWidth - (showCursor ? 1 : 0));

        // 补齐空格
        int nameDw = AnsiUtils.displayWidth(nameStr);
        int valueDw = AnsiUtils.displayWidth(valueStr);
        if (nameDw < nameWidth) nameStr += " ".repeat(nameWidth - nameDw);
        if (valueDw < valueWidth - (showCursor ? 1 : 0)) valueStr += " ".repeat(valueWidth - valueDw - (showCursor ? 1 : 0));

        if (isSelected) {
            output.append(highlightBg).append(highlightFg);
        }

        // 左列（属性名右对齐更像 Windows 属性表，这里用左对齐更直观）
        // 要求说"左列右对齐或左对齐"，选用左对齐
        output.append(" ").append(nameStr).append(" : ");

        if (isEditing) {
            output.append(fg).append(valueStr);
            if (showCursor) {
                output.append(AnsiEscapes.REVERSE).append("|");
            }
        } else {
            if (p.editable) {
                output.append(fg).append(valueStr);
            } else {
                output.append(mutedFg).append(valueStr);
            }
        }

        // 补齐到 innerW 宽度（1 + nameWidth + 3 + valueWidth + 1 = contentW + 2 = innerW）
        int usedWidth = 1 + nameWidth + 3 + valueWidth + 1;
        if (usedWidth < innerW) {
            output.append(" ".repeat(innerW - usedWidth));
        }

        output.append(reset);
        output.append(borderC).append(borderChars.vertical()).append(reset).append("\n");
    }

    private String stripAnsi(String s) {
        if (s == null) return "";
        return s.replaceAll("\033\\[[0-9;]*m", "");
    }

    // ========== 键盘处理 ==========

    @Override
    public boolean handleKey(int key) {
        if (editing) {
            return handleEditKey(key);
        }

        return switch (key) {
            case 'k', 'K', com.cli.tui.input.KeyResolver.KEY_UP -> {
                moveUp();
                yield true;
            }
            case 'j', 'J', com.cli.tui.input.KeyResolver.KEY_DOWN -> {
                moveDown();
                yield true;
            }
            case '\n', '\r' -> {
                Property p = getSelectedProperty();
                if (p != null && p.editable) {
                    startEdit(selectedIndex);
                }
                yield true;
            }
            default -> false;
        };
    }

    private boolean handleEditKey(int key) {
        if (key >= 32 && key < 127) {
            editBuffer += (char) key;
            return true;
        } else if (key == 8 && !editBuffer.isEmpty()) {
            editBuffer = editBuffer.substring(0, editBuffer.length() - 1);
            return true;
        } else if (key == '\n' || key == '\r') {
            confirmEdit();
            return true;
        } else if (key == 27) {
            cancelEdit();
            return true;
        }
        return false;
    }
}
