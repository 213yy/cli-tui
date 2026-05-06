package com.cli.tui.layout;

/**
 * 统一布局管理器
 * 计算标准两栏布局参数（内容高度、左栏宽度、右栏宽度）
 * 消除各 TuiApp 子类中重复的布局计算逻辑
 */
public class LayoutManager {

    /** TitleBar(3) + Tabs(4行含换行) + 内容上下边框(2) + StatusBar(1) = 10 */
    public static final int OVERHEAD_WITH_TABS = 10;

    /** TitleBar(3) + Tabs(3行) + 内容上下边框(2) + StatusBar(1) = 9 */
    public static final int OVERHEAD_NO_TABS_EXTRA = 9;

    /** TitleBar(3) + StatusBar(1) = 4（游戏类全屏布局） */
    public static final int OVERHEAD_GAME = 4;

    private int contentH;
    private int listW;
    private int previewW;

    /**
     * 按固定宽度更新布局
     * @param w 终端宽度
     * @param h 终端高度
     * @param overhead 非内容区占用行数
     * @param listWidth 左栏固定宽度
     * @param separator 左右栏分隔符宽度（通常为 1）
     */
    public void update(int w, int h, int overhead, int listWidth, int separator) {
        this.contentH = Math.max(3, h - overhead);
        this.listW = listWidth;
        this.previewW = w - listW - separator;
    }

    /**
     * 按比例更新布局
     * @param w 终端宽度
     * @param h 终端高度
     * @param overhead 非内容区占用行数
     * @param listRatio 左栏占终端宽度的比例（0.0~1.0）
     * @param separator 左右栏分隔符宽度（通常为 1）
     */
    public void update(int w, int h, int overhead, double listRatio, int separator) {
        this.contentH = Math.max(3, h - overhead);
        this.listW = Math.max(12, (int) (w * listRatio));
        this.previewW = w - listW - separator;
    }

    /** 内容区高度 */
    public int contentH() {
        return contentH;
    }

    /** 左栏宽度 */
    public int listW() {
        return listW;
    }

    /** 右栏宽度 */
    public int previewW() {
        return previewW;
    }

    /** 左栏内容宽度（去掉左右边框） */
    public int listContentW() {
        return listW - 2;
    }

    /** ComponentList 的总高度（含上下边框） */
    public int listTotalH() {
        return contentH + 2;
    }
}
