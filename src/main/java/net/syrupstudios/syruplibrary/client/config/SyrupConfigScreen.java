package net.syrupstudios.syruplibrary.client.config;

import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.syrupstudios.syruplibrary.config.ConfigSnapshot;
import net.syrupstudios.syruplibrary.config.RegisteredConfig;
import net.syrupstudios.syruplibrary.config.RestartRequirement;
import net.syrupstudios.syruplibrary.config.SyrupConfigManager;
import net.syrupstudios.syruplibrary.config.diagnostic.ConfigUpdateResult;
import net.syrupstudios.syruplibrary.config.value.ConfigValue;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/** Client-only generated editor. Draft values stay local until a successful save. */
public final class SyrupConfigScreen extends ConfigScreen {
    private static final String FAILURE_MESSAGE = "Save failed";
    private static final int FORM_WIDTH = 400;
    private static final int ROW_HEIGHT = 26;
    private static final int LIST_TOP = 58;
    private static final int FOOTER_HEIGHT = 32;
    private static final int SCROLLBAR_WIDTH = 6;

    private final RegisteredConfig config;
    private final List<ConfigValue<?>> values;
    private final Map<ConfigValue<?>, Object> drafts = new LinkedHashMap<>();
    private final Map<ConfigValue<?>, Object> original = new LinkedHashMap<>();
    private final Map<ConfigValue<?>, Integer> listIndices = new LinkedHashMap<>();
    private final List<ConfigRow> rows = new ArrayList<>();
    private double scrollAmount;
    private boolean draggingScrollbar;
    private ConfigRow activeRow;
    private boolean placingEditor;
    private int editorLeft;
    private int editorWidth;
    private String status = "Edits are not saved.";
    private String statusDetails = status;
    private String search = "";
    private EditBox searchField;
    private boolean saved;
    private boolean statusActionable;
    private boolean resetListScroll;
    private boolean searchChanged;
    private Button detailsButton;
    private Button closeButton;

    public SyrupConfigScreen(Screen parent, RegisteredConfig config) {
        super(parent, Component.literal(humanize(config.spec().id())));
        this.config = config;
        this.values = List.copyOf(config.spec().values());
        resetDrafts();
    }

    /** Creates a selector for all configs, including an empty-state screen. */
    public static Screen create(Screen parent) {
        return new SyrupConfigSelectionScreen(parent,
                SyrupConfigManager.getInstance().registeredConfigs().values(), "Syrup Library configs");
    }

    /** Creates an editor for one owned config or a selector for multiple owned configs. Returns null when the mod owns no configs. */
    public static Screen createForMod(Screen parent, String modId) {
        List<RegisteredConfig> configs = SyrupConfigManager.getInstance().registeredConfigs().values().stream()
                .filter(config -> config.spec().ownerId().equals(modId)).toList();
        if (configs.isEmpty()) return null;
        if (configs.size() == 1) return new SyrupConfigScreen(parent, configs.get(0));
        return new SyrupConfigSelectionScreen(parent, configs, modId + " configs");
    }

    /** Creates an editor for a registered ID, or returns null if it is absent. */
    public static Screen create(Screen parent, String configId) {
        return SyrupConfigManager.getInstance().find(configId)
                .map(config -> new SyrupConfigScreen(parent, config)).orElse(null);
    }

    private void resetDrafts() {
        ConfigSnapshot snapshot = config.configuredSnapshot();
        for (ConfigValue<?> value : values) {
            Object current = snapshot.get(value);
            original.put(value, ConfigEditorRegistry.draft(value, current));
            drafts.put(value, ConfigEditorRegistry.draft(value, current));
        }
    }

    @Override public int contentWidth() { return Math.min(FORM_WIDTH, width - 24); }

    @Override public <W extends AbstractWidget> W widget(W widget) {
        if (activeRow == null) return super.widget(widget);
        if (placingEditor) {
            int x = editorLeft + (widget.getX() - left()) * editorWidth / contentWidth();
            int width = widget.getWidth() * editorWidth / contentWidth();
            activeRow.add(widget, widget.getY() - 100, x, width);
        } else activeRow.add(widget, widget.getY() - activeRow.baseY, widget.getX(), widget.getWidth());
        return widget;
    }

    private int editorCoordinate(int controlX) {
        return left() + (controlX - editorLeft) * contentWidth() / editorWidth;
    }

    private int editorDimension(int controlWidth) {
        return controlWidth * contentWidth() / editorWidth;
    }

    @Override protected void init() {
        centeredLabel(title.getString(), left(), 10, contentWidth());
        searchField = new EditBox(clientFont(), left(), 28, contentWidth(), 20,
                Component.literal("Search settings"));
        searchField.setMaxLength(Integer.MAX_VALUE);
        searchField.setValue(search);
        searchField.setResponder(value -> {
            search = value;
            resetListScroll = true;
            searchChanged = true;
        });
        addRenderableWidget(searchField);
        double previousScroll = resetListScroll ? 0 : scrollAmount;
        rows.clear();
        draggingScrollbar = false;
        List<ConfigValue<?>> visibleValues = values.stream().filter(this::matchesSearch).toList();
        if (visibleValues.isEmpty()) {
            addRow(new ConfigRow(values.isEmpty() ? "This config has no settings." : "No settings match your search.", "", LIST_TOP));
        } else if (hasGeneralSection(visibleValues)) {
            addRow(new ConfigRow("General", "", LIST_TOP + 4, true));
        }
        for (ConfigValue<?> value : visibleValues) {
            ConfigRow row = new ConfigRow(humanize(value.path())
                    + (value.restartRequirement() == RestartRequirement.REQUIRED ? " (Restart)" : ""),
                    ConfigEditorRegistry.metadata(value), LIST_TOP + 4 + rows.size() * ROW_HEIGHT);
            activeRow = row;
            editorLeft = left() + contentWidth() / 2 + 8;
            editorWidth = left() + contentWidth() - editorLeft;
            placingEditor = true;
            editorTooltip(Component.literal(ConfigEditorRegistry.metadata(value)));
            try {
                ConfigEditorRegistry.create(this, value, drafts.get(value), next -> drafts.put(value, next),
                        this::changed, this::rebuildWidgets);
            } finally {
                editorTooltip(null);
                placingEditor = false;
                activeRow = null;
            }
            addRow(row);
        }
        setScroll(previousScroll);
        resetListScroll = false;

        int y = height - 28;
        int actionWidth = statusActionable ? 58 : 0;
        if (statusActionable) detailsButton = button("Details", left(), y, actionWidth,
                () -> details("Save status", statusDetails));
        int gap = statusActionable ? 4 : 0;
        int buttonWidth = (contentWidth() - actionWidth - gap - 8) / 3;
        int resetX = left() + actionWidth + gap;
        Button resetButton = button("Reset all", resetX, y, buttonWidth, this::resetToDefaults);
        resetButton.setTooltip(Tooltip.create(Component.literal(
                "Stage defaults for all settings, including those hidden by search")));
        int saveX = resetX + buttonWidth + 4;
        button("Save", saveX, y, buttonWidth, this::save);
        int closeX = saveX + buttonWidth + 4;
        closeButton = button(saved ? "Done" : "Cancel", closeX, y,
                left() + contentWidth() - closeX, this::onClose);
        if (saved) closeButton.setTooltip(Tooltip.create(Component.literal(status)));
    }

    @Override public void tick() {
        super.tick();
        if (!searchChanged) return;
        searchChanged = false;
        int cursor = searchField.getCursorPosition();
        String selectedText = searchField.getHighlighted();
        int selection = selectedText.isEmpty() ? cursor : search.lastIndexOf(selectedText, cursor);
        if (selection < 0) selection = search.indexOf(selectedText);
        int anchor = selectedText.isEmpty() ? cursor
                : cursor == selection ? selection + selectedText.length() : selection;
        rebuildWidgets();
        setFocused(searchField);
        searchField.setCursorPosition(cursor);
        searchField.setHighlightPos(anchor);
    }

    private boolean hasGeneralSection(List<ConfigValue<?>> shownValues) {
        return shownValues.stream().allMatch(value -> !value.path().contains("."));
    }

    private boolean matchesSearch(ConfigValue<?> value) {
        if (search.isBlank()) return true;
        String query = search.toLowerCase(java.util.Locale.ROOT);
        return value.path().toLowerCase(java.util.Locale.ROOT).contains(query)
                || String.join(" ", value.description()).toLowerCase(java.util.Locale.ROOT).contains(query);
    }

    private void resetToDefaults() {
        for (ConfigValue<?> value : values) drafts.put(value, ConfigEditorRegistry.draft(value, value.defaultValue()));
        changed();
        rebuildWidgets();
    }

    static String humanize(String path) {
        return java.util.Arrays.stream(path.split("\\."))
                .map(section -> java.util.Arrays.stream(section.replace('_', ' ').replace('-', ' ').split("\\s+"))
                        .filter(word -> !word.isEmpty())
                        .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1).toLowerCase())
                        .collect(Collectors.joining(" ")))
                .collect(Collectors.joining(" / "));
    }

    @SuppressWarnings("unchecked")
    void listEditor(ConfigValue<?> value) {
        List<String> list = (List<String>) drafts.get(value);
        int selected = Math.max(0, Math.min(listIndices.getOrDefault(value, 0), list.size() - 1));
        listIndices.put(value, selected);
        int fieldWidth = editorWidth / 3;
        int gap = 2;
        int buttonWidth = (editorWidth - fieldWidth - gap * 5) / 4;
        if (list.isEmpty()) {
            StringWidget empty = new StringWidget(left(), 100, editorDimension(fieldWidth), 12,
                    Component.literal("Empty"), clientFont());
            widget(empty);
        } else {
            EditBox field = new EditBox(clientFont(), left(), 100, editorDimension(fieldWidth), 20,
                    Component.literal(value.path() + " item " + (selected + 1)));
            field.setMaxLength(Integer.MAX_VALUE);
            field.setValue(list.get(selected));
            field.setResponder(text -> { list.set(selected, text); changed(); });
            widget(field);
        }
        int controlsX = editorLeft + fieldWidth + gap;
        Button previous = button("‹", editorCoordinate(controlsX), 100, editorDimension(buttonWidth),
                () -> { listIndices.put(value, selected - 1); rebuildWidgets(); });
        previous.active = selected > 0;
        previous.setTooltip(Tooltip.create(Component.literal("Previous item")));
        Button next = button("›", editorCoordinate(controlsX + buttonWidth + gap), 100, editorDimension(buttonWidth),
                () -> { listIndices.put(value, selected + 1); rebuildWidgets(); });
        next.active = selected + 1 < list.size();
        next.setTooltip(Tooltip.create(Component.literal("Next item")));
        Button add = button("+", editorCoordinate(controlsX + (buttonWidth + gap) * 2), 100, editorDimension(buttonWidth),
                () -> { list.add(""); listIndices.put(value, list.size() - 1); changed(); rebuildWidgets(); });
        add.setTooltip(Tooltip.create(Component.literal("Add item")));
        Button remove = button("−", editorCoordinate(controlsX + (buttonWidth + gap) * 3), 100, editorDimension(buttonWidth),
                () -> { list.remove(selected); listIndices.put(value, Math.max(0, selected - 1)); changed(); rebuildWidgets(); });
        remove.active = !list.isEmpty();
        remove.setTooltip(Tooltip.create(Component.literal("Remove item")));
    }

    private void changed() {
        saved = false;
        status = "Edits are not saved.";
        statusDetails = status;
        statusActionable = false;
        if (detailsButton != null) setWidgetVisible(detailsButton, false);
        if (closeButton != null) {
            closeButton.setMessage(Component.literal("Cancel"));
            closeButton.setTooltip(Tooltip.create(Component.literal("Cancel")));
        }
    }

    private void save() {
        Map<ConfigValue<?>, Object> updates = new LinkedHashMap<>();
        for (ConfigValue<?> value : values) {
            Object draft = drafts.get(value);
            if (Objects.equals(draft, original.get(value))) continue;
            try {
                updates.put(value, ConfigEditorRegistry.normalize(value, draft));
            } catch (RuntimeException exception) {
                if (!matchesSearch(value)) {
                    search = value.path();
                    resetListScroll = true;
                }
                int invalidIndex = values.stream().filter(this::matchesSearch).toList().indexOf(value)
                        + (hasGeneralSection(values.stream().filter(this::matchesSearch).toList()) ? 1 : 0);
                status = "Invalid value";
                statusDetails = value.path() + ": " + usefulMessage(exception);
                statusActionable = true;
                rebuildWidgets();
                setScroll(invalidIndex * ROW_HEIGHT);
                return;
            }
        }
        ConfigUpdateResult result = config.updateAndSaveAll(updates);
        saved = result.successful();
        if (saved) {
            statusActionable = false;
            resetDrafts();
            boolean restart = values.stream().anyMatch(value -> value.restartRequirement() == RestartRequirement.REQUIRED
                    && !Objects.equals(value.configuredValue(), value.get()));
            status = restart ? "Saved. Restart required." : "Saved.";
            statusDetails = status;
        } else {
            status = FAILURE_MESSAGE;
            statusDetails = result.issues().stream().map(issue -> issue.path() + ": " + issue.message())
                    .collect(Collectors.joining("\n"));
            statusActionable = true;
        }
        rebuildWidgets();
    }

    private static String usefulMessage(RuntimeException exception) {
        return exception.getMessage() == null || exception.getMessage().isBlank()
                ? "Enter a valid " + exception.getClass().getSimpleName() + "." : exception.getMessage();
    }

    // The settings list is a plain scroll area. Row widgets are screen children that move with the scroll
    // position, and rows outside the viewport are hidden. This avoids the vanilla list API, which changes often.

    private void addRow(ConfigRow row) {
        rows.add(row);
        for (AbstractWidget widget : row.widgets) addRenderableWidget(widget);
    }

    private int listBottom() { return height - FOOTER_HEIGHT; }

    private int maxScroll() {
        return Math.max(0, rows.size() * ROW_HEIGHT + 8 - (listBottom() - LIST_TOP));
    }

    private void setScroll(double amount) {
        scrollAmount = Math.max(0, Math.min(amount, maxScroll()));
        int bottom = listBottom();
        for (int index = 0; index < rows.size(); index++) {
            ConfigRow row = rows.get(index);
            int top = LIST_TOP + 4 + index * ROW_HEIGHT - (int) scrollAmount;
            row.position(top);
            row.setVisible(top >= LIST_TOP && top + row.extent() <= bottom);
        }
    }

    private int scrollbarX() { return left() + contentWidth() + 4; }

    private int scrollbarThumbHeight() {
        int track = listBottom() - LIST_TOP;
        int content = rows.size() * ROW_HEIGHT + 8;
        return Math.max(16, Math.min(track, track * track / Math.max(1, content)));
    }

    private int scrollbarThumbTop() {
        int travel = listBottom() - LIST_TOP - scrollbarThumbHeight();
        return LIST_TOP + (maxScroll() == 0 ? 0 : (int) (scrollAmount * travel / maxScroll()));
    }

    private boolean overList(double mouseX, double mouseY) {
        return mouseY >= LIST_TOP && mouseY < listBottom()
                && mouseX >= left() && mouseX < scrollbarX() + SCROLLBAR_WIDTH;
    }

    private boolean scrollList(double mouseX, double mouseY, double delta) {
        if (maxScroll() == 0 || !overList(mouseX, mouseY)) return false;
        setScroll(scrollAmount - delta * ROW_HEIGHT / 2.0);
        return true;
    }

    private boolean startScrollbarDrag(double mouseX, double mouseY, int button) {
        if (button != 0 || maxScroll() == 0) return false;
        int x = scrollbarX();
        if (mouseX < x || mouseX >= x + SCROLLBAR_WIDTH || mouseY < LIST_TOP || mouseY >= listBottom()) return false;
        int thumbTop = scrollbarThumbTop();
        if (mouseY < thumbTop || mouseY >= thumbTop + scrollbarThumbHeight()) dragScrollbar(mouseY);
        draggingScrollbar = true;
        return true;
    }

    private void dragScrollbar(double mouseY) {
        int thumb = scrollbarThumbHeight();
        int travel = Math.max(1, listBottom() - LIST_TOP - thumb);
        setScroll((mouseY - LIST_TOP - thumb / 2.0) * maxScroll() / travel);
    }

    //? if <1.20.2 {
    /*@Override public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return super.mouseScrolled(mouseX, mouseY, delta) || scrollList(mouseX, mouseY, delta);
    }
    *///?} else {
    @Override public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY) || scrollList(mouseX, mouseY, scrollY);
    }
    //?}

    //? if >=1.21.9 {
    /*@Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        return startScrollbarDrag(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dragX, double dragY) {
        if (!draggingScrollbar) return super.mouseDragged(event, dragX, dragY);
        dragScrollbar(event.y());
        return true;
    }

    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
        draggingScrollbar = false;
        return super.mouseReleased(event);
    }
    *///?} else {
    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return startScrollbarDrag(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!draggingScrollbar) return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        dragScrollbar(mouseY);
        return true;
    }

    @Override public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingScrollbar = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }
    //?}

    //? if >=26.4 {
    /*@Override public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        drawScrollbar(graphics);
    }
    *///?} elif >=26.1 {
    /*@Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        drawScrollbar(graphics);
    }
    *///?} else {
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        drawScrollbar(graphics);
    }
    //?}

    //? if >=26.1 {
    /*private void drawScrollbar(GuiGraphicsExtractor graphics) {
    *///?} else {
    private void drawScrollbar(GuiGraphics graphics) {
    //?}
        if (maxScroll() == 0) return;
        int x = scrollbarX();
        int top = scrollbarThumbTop();
        graphics.fill(x, LIST_TOP, x + SCROLLBAR_WIDTH, listBottom(), 0x80000000);
        graphics.fill(x, top, x + SCROLLBAR_WIDTH, top + scrollbarThumbHeight(), 0xFF808080);
        graphics.fill(x, top, x + SCROLLBAR_WIDTH - 1, top + scrollbarThumbHeight() - 1, 0xFFC0C0C0);
    }

    private static void setWidgetVisible(AbstractWidget widget, boolean visible) {
        //? if >=26.4 {
        /*widget.setVisible(visible);
        *///?} else
        widget.visible = visible;
    }

    private final class ConfigRow {
        private final List<AbstractWidget> widgets = new ArrayList<>();
        private final Map<AbstractWidget, Integer> yOffsets = new IdentityHashMap<>();
        private final int baseY;

        private ConfigRow(String label, String tooltip, int baseY) {
            this(label, tooltip, baseY, false);
        }

        private ConfigRow(String label, String tooltip, int baseY, boolean heading) {
            this.baseY = baseY;
            int labelWidth = heading ? font.width(label) : Math.max(1, contentWidth() / 2 - 12);
            int labelX = heading ? left() + (contentWidth() - labelWidth) / 2 : left() + 4;
            String shown = font.plainSubstrByWidth(label, labelWidth);
            StringWidget labelWidget = new StringWidget(labelX, baseY + 7, labelWidth, 12,
                    Component.literal(shown), font);
            labelWidget.setWidth(font.width(shown));
            if (!tooltip.isBlank()) labelWidget.setTooltip(Tooltip.create(Component.literal(tooltip)));
            add(labelWidget, 7, labelWidget.getX(), labelWidget.getWidth());
        }

        private void add(AbstractWidget widget, int yOffset, int x, int width) {
            widget.setX(x);
            widget.setY(baseY + yOffset);
            widget.setWidth(width);
            widgets.add(widget);
            yOffsets.put(widget, yOffset);
        }

        private void position(int top) {
            for (AbstractWidget widget : widgets) widget.setY(top + yOffsets.get(widget));
        }

        private void setVisible(boolean visible) {
            for (AbstractWidget widget : widgets) setWidgetVisible(widget, visible);
        }

        /** Distance from the row top to the lowest widget edge. */
        private int extent() {
            int extent = 0;
            for (AbstractWidget widget : widgets) extent = Math.max(extent, yOffsets.get(widget) + widget.getHeight());
            return extent;
        }
    }
}
