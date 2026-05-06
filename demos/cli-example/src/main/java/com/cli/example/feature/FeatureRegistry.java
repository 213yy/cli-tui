package com.cli.example.feature;

import java.util.List;

import com.cli.tui.component.Feature;

/**
 * Feature 注册中心
 */
public class FeatureRegistry {

    private static final List<Feature> FEATURES = List.of(
        new TableFeature(),
        new FormFeature(),
        new LayoutFeature(),
        new ProgressFeature(),
        new TreeFeature(),
        new ChartFeature(),
        new DialogFeature(),
        new ListBoxFeature(),
        new BadgeFeature(),
        new SeparatorFeature(),
        new SpinnerFeature(),
        new ButtonFeature(),
        new TabsFeature(),
        new BreadcrumbFeature(),
        new StepperFeature(),
        new NotificationFeature(),
        new SliderFeature(),
        new ToggleFeature(),
        new PaginationFeature(),
        new AlertFeature(),
        new CardFeature(),
        new DropdownFeature(),
        new ChipFeature(),
        new AvatarFeature(),
        new ProgressRingFeature(),
        new StatFeature(),
        new TooltipFeature(),
        new DividerFeature(),
        new HeaderFeature(),
        new FooterFeature(),
        new SidebarFeature(),
        new ModalFeature(),
        new ExpanderFeature(),
        new InfoBarFeature(),
        new StatusIndicatorFeature(),
        new CommandBarFeature(),
        new NavigationViewFeature(),
        new ContentDialogFeature(),
        new TeachingTipFeature(),
        new FlyoutFeature(),
        new PivotFeature(),
        new AppBarFeature(),
        new AccordionFeature(),
        new CalendarFeature(),
        new ClockFeature(),
        new RatingFeature(),
        new SearchFeature(),
        new TextareaFeature(),
        new ColorPickerFeature(),
        new CounterFeature(),
        new MarqueeFeature(),
        new TimerFeature(),
        new ProgressSliderFeature(),
        new CharsetFeature(),
        new StepsFeature(),
        new ColorBlockFeature(),
        new GroupBoxFeature(),
        new ScrollBarFeature(),
        new ToastFeature(),
        new LinkLabelFeature(),
        new CheckListBoxFeature(),
        new ComboBoxFeature(),
        new PropertyGridFeature(),
        new TaskDialogFeature(),
        new MenuFeature(),
        new PopupFeature(),
        new ToolBarFeature(),
        new PluginFeature()
    );

    /** 获取所有功能 */
    public static List<Feature> all() {
        return FEATURES;
    }

    /** 获取功能名称数组 */
    public static String[] names() {
        return FEATURES.stream().map(Feature::name).toArray(String[]::new);
    }

    /** 获取功能描述数组 */
    public static String[] descriptions() {
        return FEATURES.stream().map(Feature::description).toArray(String[]::new);
    }

    /** 获取指定功能 */
    public static Feature get(int index) {
        if (index >= 0 && index < FEATURES.size()) {
            return FEATURES.get(index);
        }
        return FEATURES.get(0);
    }

    /** 功能数量 */
    public static int count() {
        return FEATURES.size();
    }
}
