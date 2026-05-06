package com.cli.task;

import com.cli.tui.TuiApp;
import com.cli.tui.app.CliApplication;
import com.cli.tui.component.*;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.layout.LayoutManager;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.jline.terminal.Terminal;
import org.jline.utils.NonBlockingReader;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 任务管理交互式 TUI 应用
 * 基于 TuiApp 框架
 */
public class TaskApp extends TuiApp {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String DATA_DIR = System.getProperty("user.home") + File.separator + ".cli-task";
    private static final String TASKS_FILE = DATA_DIR + File.separator + "tasks.json";
    private static final String[] FILTERS = {"All", "Today", "This Week", "Completed", "Overdue"};

    // UI 组件
    private CategoryTabs filterTabs;
    private ComponentList taskList;
    private MiniPreview detailPanel;

    // 数据
    private List<TaskItem> tasks = new ArrayList<>();
    private int selectedTask = 0;
    private final ObjectMapper objectMapper;

    public TaskApp(Terminal terminal, NonBlockingReader reader) {
        this.terminal = terminal;
        this.reader = reader;
        this.colors = currentTheme.colors();
        this.objectMapper = createObjectMapper();
        initTasks();
    }

    @Override
    protected void initLayout(int w, int h) {
        layout.update(w, h, LayoutManager.OVERHEAD_WITH_TABS, 42, 1);

        filterTabs = new CategoryTabs(w);
        for (String f : FILTERS) filterTabs.addTab(f, 0);
        filterTabs.theme(colors);

        taskList = new ComponentList(layout.listW(), layout.listTotalH());
        taskList.theme(colors);
        refreshTaskList();

        detailPanel = new MiniPreview(Math.max(20, layout.previewW()), layout.contentH());
        detailPanel.theme(colors);
    }

    @Override
    protected String render(int w, int h) {
        StringBuilder sb = new StringBuilder();
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;

        // TitleBar
        int completed = (int) tasks.stream().filter(t -> t.completed).count();
        int overdue = (int) tasks.stream().filter(t -> !t.completed && t.dueDate.isBefore(LocalDate.now())).count();
        String titleContent = new TitleBar(" Task Manager ", w - 2)
            .setLeftInfo(tasks.size() + " tasks")
            .setRightInfo(completed + " done | " + overdue + " overdue | B=Border")
            .render();
        int titleDw = AnsiUtils.displayWidth(titleContent);
        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(w - 2)).append(borderChars.topRight()).append(reset).append("\n");
        sb.append(border).append(borderChars.vertical()).append(reset).append(titleContent);
        if (titleDw < w - 2) sb.append(" ".repeat(w - 2 - titleDw));
        sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(w - 2)).append(borderChars.bottomRight()).append(reset).append("\n");

        // Filter Tabs
        sb.append(filterTabs.render()).append("\n");

        // 内容区
        refreshTaskList();
        updateDetailPanel(layout.previewW(), layout.contentH());

        taskList.resize(layout.listW(), layout.listTotalH());
        String[] leftLines = taskList.renderContentLines(layout.listContentW());
        String[] rightLines = detailPanel.render().split("\n", -1);

        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(layout.listContentW())).append(borderChars.tDown())
          .append(borderChars.hLine(layout.previewW())).append(borderChars.topRight()).append(reset).append("\n");
        for (int i = 0; i < layout.contentH(); i++) {
            sb.append(border).append(borderChars.vertical()).append(reset);
            if (i < leftLines.length) {
                sb.append(leftLines[i]);
            } else {
                sb.append(" ".repeat(layout.listContentW()));
            }
            sb.append(border).append(borderChars.vertical()).append(reset);
            if (i < rightLines.length) {
                String line = rightLines[i];
                int lineW = AnsiUtils.displayWidth(line);
                if (lineW > layout.previewW()) {
                    sb.append(AnsiUtils.truncateToWidth(line, layout.previewW()));
                } else {
                    sb.append(line);
                    sb.append(" ".repeat(Math.max(0, layout.previewW() - lineW)));
                }
            } else {
                sb.append(" ".repeat(layout.previewW()));
            }
            sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        }

        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(layout.listContentW())).append(borderChars.tUp())
          .append(borderChars.hLine(layout.previewW())).append(borderChars.bottomRight()).append(reset).append("\n");

        // StatusBar
        sb.append(colors.statusBgAnsi()).append(colors.statusFgAnsi());
        String left = switch (filterTabs.getSelectedIndex()) {
            case 0 -> "Space:Toggle | Enter:Detail | F:Filter"; // All
            case 1 -> "Space:Toggle | Enter:Detail | F:Filter"; // Today
            case 2 -> "Space:Toggle | Enter:Detail | F:Filter"; // This Week
            case 3 -> "Space:Toggle | Enter:Detail | F:Filter"; // Completed
            case 4 -> "Space:Toggle | Enter:Detail | F:Filter"; // Overdue
            default -> "Space:Toggle | Enter:Detail | F:Filter";
        };
        String right = "[" + currentBorderStyle.abbreviation() + "] T:Theme | q:Quit";
        int pad = Math.max(1, w - left.length() - right.length() - 3);
        sb.append(" ").append(left).append(" ".repeat(pad)).append(right)
          .append(" ".repeat(Math.max(0, w - left.length() - pad - right.length() - 3))).append(reset);

        return sb.toString();
    }

    @Override
    protected boolean handleGlobalKey(int key) {
        if (key == 'q') { running = false; return true; }
        if (key == 'T' || key == 't') { nextTheme(); return true; }
        if (key == 'F' || key == 'f') {
            int idx = filterTabs.getSelectedIndex();
            filterTabs.setSelectedIndex((idx + 1) % FILTERS.length);
            selectedTask = 0;
            refreshTaskList();
            return true;
        }
        return super.handleGlobalKey(key);
    }

    @Override
    protected void dispatchKey(int key) {
        List<TaskItem> filtered = getFilteredTasks();

        switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT, 'h' -> {
                filterTabs.handleKey(key);
                selectedTask = 0;
                refreshTaskList();
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT, 'l' -> {
                filterTabs.handleKey(key);
                selectedTask = 0;
                refreshTaskList();
            }
            case com.cli.tui.input.KeyResolver.KEY_UP, 'k' -> {
                if (selectedTask > 0) {
                    selectedTask--;
                    taskList.setSelectedIndex(selectedTask);
                }
            }
            case com.cli.tui.input.KeyResolver.KEY_DOWN, 'j' -> {
                if (selectedTask < filtered.size() - 1) {
                    selectedTask++;
                    taskList.setSelectedIndex(selectedTask);
                }
            }
            case ' ' -> {
                if (selectedTask >= 0 && selectedTask < filtered.size()) {
                    filtered.get(selectedTask).completed = !filtered.get(selectedTask).completed;
                    saveTasks();
                }
            }
            case '\n', '\r' -> showTaskDetail();
            case '1' -> { filterTabs.setSelectedIndex(0); selectedTask = 0; refreshTaskList(); }
            case '2' -> { filterTabs.setSelectedIndex(1); selectedTask = 0; refreshTaskList(); }
            case '3' -> { filterTabs.setSelectedIndex(2); selectedTask = 0; refreshTaskList(); }
            case '4' -> { filterTabs.setSelectedIndex(3); selectedTask = 0; refreshTaskList(); }
            case '5' -> { filterTabs.setSelectedIndex(4); selectedTask = 0; refreshTaskList(); }
        }
    }

    @Override
    protected void onThemeChanged(ThemeColors newColors) {
        this.colors = newColors;
        if (filterTabs != null) filterTabs.theme(newColors);
        if (taskList != null) taskList.theme(newColors);
        if (detailPanel != null) detailPanel.theme(newColors);
    }

    // ===== 业务方法 =====

    private void refreshTaskList() {
        List<TaskItem> filtered = getFilteredTasks();
        List<String> items = new ArrayList<>();
        for (int i = 0; i < filtered.size(); i++) {
            TaskItem t = filtered.get(i);
            String checkbox = t.completed ? "[x]" : "[ ]";
            String title = t.title;
            items.add(checkbox + " " + title);
        }
        taskList.setItems(items);
        if (selectedTask >= items.size()) selectedTask = Math.max(0, items.size() - 1);
        taskList.setSelectedIndex(selectedTask);
    }

    private void updateDetailPanel(int w, int h) {
        List<TaskItem> filtered = getFilteredTasks();
        if (selectedTask >= 0 && selectedTask < filtered.size()) {
            TaskItem t = filtered.get(selectedTask);
            StringBuilder sb = new StringBuilder();
            sb.append(AnsiEscapes.BOLD).append(t.title).append(AnsiEscapes.RESET).append("\n\n");
            sb.append("Priority: ").append(t.priority).append("\n");
            sb.append("Due: ").append(t.dueDate.format(DATE_FORMAT)).append("\n");
            sb.append("Status: ").append(t.completed ? "Completed" : "Pending").append("\n");
            detailPanel.setContent(t.title, "Task Detail", sb.toString());
        } else {
            detailPanel.setContent("No Task", "", "Select a task to view details");
        }
    }

    private List<TaskItem> getFilteredTasks() {
        List<TaskItem> filtered = new ArrayList<>();
        String currentFilter = FILTERS[filterTabs.getSelectedIndex()];
        LocalDate today = LocalDate.now();
        for (TaskItem task : tasks) {
            boolean match = switch (currentFilter) {
                case "Today" -> task.dueDate.equals(today);
                case "This Week" -> !task.dueDate.isBefore(today) && !task.dueDate.isAfter(today.plusDays(7));
                case "Completed" -> task.completed;
                case "Overdue" -> !task.completed && task.dueDate.isBefore(today);
                default -> true;
            };
            if (match) filtered.add(task);
        }
        return filtered;
    }

    private void showTaskDetail() {
        List<TaskItem> filtered = getFilteredTasks();
        if (selectedTask < 0 || selectedTask >= filtered.size()) return;

        TaskItem t = filtered.get(selectedTask);
        int dialogW = 55;

        StringBuilder dialog = new StringBuilder();
        dialog.append(AnsiEscapes.CLEAR_SCREEN);
        dialog.append(AnsiEscapes.moveTo(1, 1));

        String topBorder = borderChars.topLeft() + borderChars.hLine(dialogW) + borderChars.topRight();
        String sepBorder = borderChars.tRight() + borderChars.hLine(dialogW) + borderChars.tLeft();
        String bottomBorder = borderChars.bottomLeft() + borderChars.hLine(dialogW) + borderChars.bottomRight();
        char vert = borderChars.vertical();

        dialog.append(topBorder).append("\n");
        dialog.append(vert).append(AnsiUtils.centerText("Task Details", dialogW)).append(vert).append("\n");
        dialog.append(sepBorder).append("\n");

        String statusColor = t.completed ? AnsiEscapes.GREEN : AnsiEscapes.YELLOW;
        String statusText = t.completed ? "Completed" : "Pending";
        String priorityColor = switch (t.priority) {
            case "HIGH" -> AnsiEscapes.RED;
            case "MEDIUM" -> AnsiEscapes.YELLOW;
            default -> AnsiEscapes.fg256(128, 128, 128);
        };
        boolean overdue = !t.completed && t.dueDate.isBefore(LocalDate.now());
        String dueColor = overdue ? AnsiEscapes.RED : AnsiEscapes.fg256(128, 128, 128);

        String[] fields = {
            "  Title:     " + t.title,
            "  Priority:  " + priorityColor + t.priority + AnsiEscapes.RESET,
            "  Due Date:  " + dueColor + t.dueDate.format(DATE_FORMAT) + AnsiEscapes.RESET + (overdue ? " (OVERDUE)" : ""),
            "  Status:    " + statusColor + statusText + AnsiEscapes.RESET,
            "  Created:   " + "Auto-generated"
        };

        for (String field : fields) {
            int fw = AnsiUtils.displayWidth(field);
            int pad = Math.max(0, dialogW - fw);
            dialog.append(vert).append(field).append(" ".repeat(pad)).append(vert).append("\n");
        }

        dialog.append(sepBorder).append("\n");
        dialog.append(vert).append(AnsiUtils.centerText("Space:Toggle | ESC:Close", dialogW)).append(vert).append("\n");
        dialog.append(bottomBorder).append("\n");

        terminal.writer().print(dialog.toString());
        terminal.writer().flush();

        try {
            while (running) {
                if (reader.available() > 0) {
                    int k = reader.read();
                    if (k == 27 || k == '\n' || k == '\r') break;
                    if (k == ' ') {
                        t.completed = !t.completed;
                        saveTasks();
                        break;
                    }
                }
                Thread.sleep(50);
            }
        } catch (InterruptedException | IOException e) {
            // ignore
        }
    }

    private void initTasks() {
        Path dataDir = Paths.get(DATA_DIR);
        if (!Files.exists(dataDir)) {
            try { Files.createDirectories(dataDir); } catch (IOException e) {}
        }
        File f = new File(TASKS_FILE);
        if (f.exists()) {
            try {
                TaskData data = objectMapper.readValue(f, TaskData.class);
                tasks = data.tasks;
                if (tasks.isEmpty()) addDefaultTasks();
            } catch (IOException e) { addDefaultTasks(); }
        } else {
            addDefaultTasks();
            saveTasks();
        }
    }

    private void addDefaultTasks() {
        LocalDate today = LocalDate.now();
        tasks.add(new TaskItem("Implement cli-db database client", "HIGH", today.plusDays(2), false));
        tasks.add(new TaskItem("Fix TableComponent scroll bug", "HIGH", today.minusDays(1), true));
        tasks.add(new TaskItem("Add ProgressBar animation", "MEDIUM", today.plusDays(5), false));
        tasks.add(new TaskItem("Review PR #42", "MEDIUM", today, false));
        tasks.add(new TaskItem("Update documentation", "LOW", today.plusDays(7), false));
    }

    public void saveTasks() {
        try { objectMapper.writeValue(new File(TASKS_FILE), new TaskData(tasks)); }
        catch (IOException e) {}
    }

    private ObjectMapper createObjectMapper() {
        ObjectMapper m = new ObjectMapper();
        m.registerModule(new JavaTimeModule());
        m.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return m;
    }

    private String stripBorder(String line, int maxWidth) {
        if (line == null) return "";
        char vert = borderChars.vertical();
        int start = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == vert) { start = i + 1; break; }
        }
        int end = line.length();
        for (int i = line.length() - 1; i >= start; i--) {
            if (line.charAt(i) == vert) { end = i; break; }
        }
        String content = start < end ? line.substring(start, end) : "";
        int cw = AnsiUtils.displayWidth(content);
        return cw > maxWidth ? AnsiUtils.truncateToWidth(content, maxWidth) : content;
    }

    private static class TaskItem {
        String title, priority;
        LocalDate dueDate;
        boolean completed;
        TaskItem(String title, String priority, LocalDate dueDate, boolean completed) {
            this.title = title; this.priority = priority; this.dueDate = dueDate; this.completed = completed;
        }
    }

    private static class TaskData {
        public List<TaskItem> tasks;
        public TaskData() {}
        public TaskData(List<TaskItem> tasks) { this.tasks = tasks; }
    }

    public static void main(String[] args) {
        new CliApplication() {
            protected String getAppName() { return "CLI Task"; }
            protected TuiApp createTuiApp(Terminal terminal, NonBlockingReader reader) {
                return new TaskApp(terminal, reader);
            }
        }.run(args);
    }
}
