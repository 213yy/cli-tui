package com.cli.tui.layout;

/**
 * 布局约束 — 控制组件在布局中的分配方式
 *
 * @param weight    弹性权重（0 = 固定尺寸，>0 = 按比例分配剩余空间）
 * @param alignment 对齐方式（START, CENTER, END, FILL）
 * @param minWidth  最小宽度
 * @param minHeight 最小高度
 */
public record LayoutConstraint(
    int weight,
    Alignment alignment,
    int minWidth,
    int minHeight
) {
    /** 默认约束（固定尺寸，左上对齐） */
    public static final LayoutConstraint DEFAULT = new LayoutConstraint(0, Alignment.START, 0, 0);

    /** 弹性填充（按比例分配，填满） */
    public static LayoutConstraint flex(int weight) {
        return new LayoutConstraint(weight, Alignment.FILL, 0, 0);
    }

    /** 弹性填充（按比例分配，指定对齐） */
    public static LayoutConstraint flex(int weight, Alignment alignment) {
        return new LayoutConstraint(weight, alignment, 0, 0);
    }

    /** 固定尺寸，指定对齐 */
    public static LayoutConstraint fixed(Alignment alignment) {
        return new LayoutConstraint(0, alignment, 0, 0);
    }

    public enum Alignment {
        START,   // 左/上对齐
        CENTER,  // 居中
        END,     // 右/下对齐
        FILL     // 填满可用空间
    }
}
