package mix.elytraarc;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

public final class ElytraArcScreen extends Screen {
    private static final int COL_BACKDROP = 0x8F0B0F15;
    private static final int COL_CHROME = 0xDF10161E;
    private static final int COL_BORDER = 0xFF28323F;
    private static final int COL_PREVIEW_BG = 0xDD0D1622;
    private static final int COL_PREVIEW_SKY = 0x551A3046;
    private static final int COL_ROW = 0xA8161C25;
    private static final int COL_ROW_HOVER = 0xD2202936;
    private static final int COL_ROW_BORDER = 0xFF394657;
    private static final int COL_ACCENT = 0xFF3FB9A8;
    private static final int COL_ACCENT_BRIGHT = 0xFF6EF5CE;
    private static final int COL_ACCENT_FILL = 0xFF1F6E64;
    private static final int COL_ACCENT_FILL_HOVER = 0xFF27877B;
    private static final int COL_TRACK = 0xFF232B36;
    private static final int COL_TRACK_BORDER = 0xFF384351;
    private static final int COL_BTN = 0xFF1E2631;
    private static final int COL_BTN_HOVER = 0xFF2A3544;
    private static final int COL_BTN_BORDER = 0xFF3B4758;
    private static final int COL_BTN_DISABLED = 0x66192029;
    private static final int COL_TEXT = 0xFFF0F4F8;
    private static final int COL_TEXT_MUTED = 0xFF8C9AAD;
    private static final int COL_TEXT_DESC = 0xFFB0BCCB;
    private static final int COL_TEXT_DISABLED = 0xFF6A7788;
    private static final int COL_VALUE = 0xFFD9E6EA;
    private static final int COL_SCROLL_TRACK = 0x55202833;
    private static final int COL_SCROLL_THUMB = 0xFF5E7188;

    private final Screen parent;
    private final ElytraArcConfig cfg = ElytraArcConfig.INSTANCE;
    private final ElytraArcConfig previewDraft = new ElytraArcConfig();
    private final long openNanos = System.nanoTime();

    private boolean enabled;
    private ElytraArcConfig.FlightMode flightMode;
    private boolean dynamicSpeedAssist;
    private int arcRadius;
    private float lineThickness;
    private int opacity;
    private boolean airflowAnimation;
    private boolean showInThirdPerson;
    private boolean showMetrics;

    private final List<Row> rows = new ArrayList<>();
    private final List<SectionHeader> sections = new ArrayList<>();
    private final List<FooterBtn> footerButtons = new ArrayList<>();

    private int headerH;
    private int previewH;
    private int infoH;
    private int footerH;
    private int rowH;
    private int rowGap;
    private int sectionH;
    private int sectionGap;
    private int ctrlH;
    private int resetSize;
    private int listTop;
    private int listBottom;
    private int panelLeft;
    private int panelWidth;
    private int contentHeight;
    private double scrollOffset;
    private int maxScroll;
    private boolean initialized;

    public ElytraArcScreen(Screen parent) {
        super(Text.translatable("elytraarc.config.title"));
        this.parent = parent;
        loadDraft();
    }

    private void loadDraft() {
        enabled = cfg.enabled;
        flightMode = cfg.flightMode != null ? cfg.flightMode : ElytraArcConfig.DEF_FLIGHT_MODE;
        dynamicSpeedAssist = cfg.dynamicSpeedAssist;
        arcRadius = cfg.arcRadius;
        lineThickness = cfg.lineThickness;
        opacity = cfg.opacity;
        airflowAnimation = cfg.airflowAnimation;
        showInThirdPerson = cfg.showInThirdPerson;
        showMetrics = cfg.showMetrics;
    }

    private void resetDraft() {
        enabled = ElytraArcConfig.DEF_ENABLED;
        flightMode = ElytraArcConfig.DEF_FLIGHT_MODE;
        dynamicSpeedAssist = ElytraArcConfig.DEF_DYNAMIC_SPEED_ASSIST;
        arcRadius = ElytraArcConfig.DEF_ARC_RADIUS;
        lineThickness = ElytraArcConfig.DEF_LINE_THICKNESS;
        opacity = ElytraArcConfig.DEF_OPACITY;
        airflowAnimation = ElytraArcConfig.DEF_AIRFLOW_ANIMATION;
        showInThirdPerson = ElytraArcConfig.DEF_SHOW_IN_THIRD_PERSON;
        showMetrics = ElytraArcConfig.DEF_SHOW_METRICS;
        syncSliders();
    }

    private void syncPreviewDraft() {
        previewDraft.enabled = enabled;
        previewDraft.flightMode = flightMode;
        previewDraft.dynamicSpeedAssist = dynamicSpeedAssist;
        previewDraft.arcRadius = arcRadius;
        previewDraft.lineThickness = lineThickness;
        previewDraft.opacity = opacity;
        previewDraft.airflowAnimation = airflowAnimation;
        previewDraft.showInThirdPerson = showInThirdPerson;
        previewDraft.showMetrics = showMetrics;
    }

    private boolean isAnyModified() {
        for (Row row : rows) {
            if (row.isModified()) return true;
        }
        return false;
    }

    private void applyAndSave() {
        cfg.enabled = enabled;
        cfg.flightMode = flightMode;
        cfg.dynamicSpeedAssist = dynamicSpeedAssist;
        cfg.arcRadius = arcRadius;
        cfg.lineThickness = lineThickness;
        cfg.opacity = opacity;
        cfg.airflowAnimation = airflowAnimation;
        cfg.showInThirdPerson = showInThirdPerson;
        cfg.showMetrics = showMetrics;
        cfg.save();
        client.setScreen(parent);
    }

    private void syncSliders() {
        for (Row row : rows) {
            if (row.slider != null) {
                row.slider.syncFromModel();
            }
        }
    }

    @Override
    protected void init() {
        rows.clear();
        sections.clear();
        footerButtons.clear();

        boolean compact = height < 310;
        headerH = compact ? 22 : 30;
        previewH = compact ? 52 : 74;
        infoH = compact ? 20 : 26;
        footerH = compact ? 26 : 34;
        rowH = compact ? 17 : 22;
        rowGap = compact ? 1 : 2;
        sectionH = compact ? 11 : 14;
        sectionGap = compact ? 2 : 5;
        ctrlH = compact ? 13 : 16;
        resetSize = ctrlH;
        listTop = headerH + previewH + 4;
        listBottom = height - footerH - infoH;

        panelWidth = Math.min(460, Math.max(240, width - 28));
        panelLeft = (width - panelWidth) / 2;

        int sliderW = Math.min(138, Math.max(96, panelWidth / 3));
        int toggleW = 62;
        int modeW = Math.min(138, Math.max(106, panelWidth / 3));
        int y = 0;

        sections.add(new SectionHeader(Text.translatable("elytraarc.config.section.flight"), y));
        y += sectionH;

        y = addToggleRow("enabled", y, toggleW,
                () -> enabled, () -> enabled = !enabled, () -> enabled = ElytraArcConfig.DEF_ENABLED,
                () -> enabled != ElytraArcConfig.DEF_ENABLED);

        y = addCycleRow("flight_mode", y, modeW,
                () -> Text.translatable(flightMode == ElytraArcConfig.FlightMode.SWOOP
                        ? "elytraarc.mode.swoop" : "elytraarc.mode.steady"),
                () -> flightMode = flightMode == ElytraArcConfig.FlightMode.STEADY
                        ? ElytraArcConfig.FlightMode.SWOOP : ElytraArcConfig.FlightMode.STEADY,
                () -> flightMode = ElytraArcConfig.DEF_FLIGHT_MODE,
                () -> flightMode != ElytraArcConfig.DEF_FLIGHT_MODE);

        y = addToggleRow("dynamic_speed_assist", y, toggleW,
                () -> dynamicSpeedAssist, () -> dynamicSpeedAssist = !dynamicSpeedAssist,
                () -> dynamicSpeedAssist = ElytraArcConfig.DEF_DYNAMIC_SPEED_ASSIST,
                () -> dynamicSpeedAssist != ElytraArcConfig.DEF_DYNAMIC_SPEED_ASSIST);

        y = addToggleRow("show_in_third_person", y, toggleW,
                () -> showInThirdPerson, () -> showInThirdPerson = !showInThirdPerson,
                () -> showInThirdPerson = ElytraArcConfig.DEF_SHOW_IN_THIRD_PERSON,
                () -> showInThirdPerson != ElytraArcConfig.DEF_SHOW_IN_THIRD_PERSON);

        y = addToggleRow("show_metrics", y, toggleW,
                () -> showMetrics, () -> showMetrics = !showMetrics,
                () -> showMetrics = ElytraArcConfig.DEF_SHOW_METRICS,
                () -> showMetrics != ElytraArcConfig.DEF_SHOW_METRICS);

        y += sectionGap;
        sections.add(new SectionHeader(Text.translatable("elytraarc.config.section.appearance"), y));
        y += sectionH;

        y = addSliderRow("arc_radius", y, sliderW, 14, 44, 1,
                () -> arcRadius,
                v -> arcRadius = v,
                () -> ElytraArcConfig.DEF_ARC_RADIUS,
                () -> arcRadius != ElytraArcConfig.DEF_ARC_RADIUS,
                () -> arcRadius + " px");

        y = addSliderRow("line_thickness", y, sliderW, 8, 25, 1,
                () -> Math.round(lineThickness * 10.0f),
                v -> lineThickness = v / 10.0f,
                () -> Math.round(ElytraArcConfig.DEF_LINE_THICKNESS * 10.0f),
                () -> Math.abs(lineThickness - ElytraArcConfig.DEF_LINE_THICKNESS) > 0.01f,
                () -> String.format(Locale.ROOT, "%.1f px", lineThickness));

        y = addSliderRow("opacity", y, sliderW, 20, 100, 1,
                () -> opacity,
                v -> opacity = v,
                () -> ElytraArcConfig.DEF_OPACITY,
                () -> opacity != ElytraArcConfig.DEF_OPACITY,
                () -> opacity + "%");

        y = addToggleRow("airflow_animation", y, toggleW,
                () -> airflowAnimation, () -> airflowAnimation = !airflowAnimation,
                () -> airflowAnimation = ElytraArcConfig.DEF_AIRFLOW_ANIMATION,
                () -> airflowAnimation != ElytraArcConfig.DEF_AIRFLOW_ANIMATION);

        contentHeight = Math.max(0, y - rowGap);
        int viewportH = Math.max(1, listBottom - listTop - 4);
        maxScroll = Math.max(0, contentHeight - viewportH);
        scrollOffset = clamp(scrollOffset, 0, maxScroll);

        int footBtnH = compact ? 18 : 20;
        int footY = height - footerH + (footerH - footBtnH) / 2;
        int resetW = Math.min(92, Math.max(70, panelWidth / 4));
        int cancelW = Math.min(78, Math.max(60, panelWidth / 5));
        int saveW = Math.min(88, Math.max(68, panelWidth / 4));

        addFooterButton(panelLeft, footY, resetW, footBtnH,
                Text.translatable("elytraarc.config.button.reset_all"),
                FooterStyle.SECONDARY, this::resetDraft, this::isAnyModified);
        addFooterButton(panelLeft + panelWidth - cancelW - saveW - 6, footY, cancelW, footBtnH,
                Text.translatable("elytraarc.config.button.cancel"),
                FooterStyle.SECONDARY, this::close, () -> true);
        addFooterButton(panelLeft + panelWidth - saveW, footY, saveW, footBtnH,
                Text.translatable("elytraarc.config.button.save"),
                FooterStyle.PRIMARY, this::applyAndSave, () -> true);

        updateLayout();
        initialized = true;
    }

    private void addFooterButton(int x, int y, int w, int h, Text label, FooterStyle style, Runnable action, BooleanSupplier enabled) {
        ButtonWidget widget = ButtonWidget.builder(Text.empty(), b -> {
            if (enabled.getAsBoolean()) action.run();
        }).dimensions(x, y, w, h).build();
        addSelectableChild(widget);
        footerButtons.add(new FooterBtn(widget, x, y, w, h, label, style, enabled));
    }

    private int addSliderRow(String id, int baseY, int sliderW, int min, int max, int step,
                             IntSupplier getter, IntConsumer setter, IntSupplier defaultVal,
                             BooleanSupplier modified, ValueFormatter formatter) {
        Text label = Text.translatable("elytraarc.option." + id);
        Text tooltip = Text.translatable("elytraarc.option." + id + ".tooltip");
        Row row = new Row(id, label, tooltip, baseY, modified);

        int controlRight = panelLeft + panelWidth - 8;
        int resetX = controlRight - resetSize;
        int sliderX = resetX - 6 - sliderW;

        CleanSlider slider = new CleanSlider(sliderX, 0, sliderW, ctrlH, min, max, step, getter, setter);
        ButtonWidget resetBtn = ButtonWidget.builder(Text.empty(), b -> {
            setter.accept(defaultVal.getAsInt());
            slider.syncFromModel();
        }).dimensions(resetX, 0, resetSize, resetSize).build();

        addSelectableChild(slider);
        addSelectableChild(resetBtn);

        row.slider = slider;
        row.sliderValue = formatter;
        row.resetWidget = resetBtn;
        row.resetX = resetX;
        row.controlX = sliderX;
        row.controlW = sliderW;
        rows.add(row);
        return baseY + rowH + rowGap;
    }

    private int addToggleRow(String id, int baseY, int toggleW,
                             BooleanSupplier getter, Runnable toggle, Runnable reset,
                             BooleanSupplier modified) {
        Text label = Text.translatable("elytraarc.option." + id);
        Text tooltip = Text.translatable("elytraarc.option." + id + ".tooltip");
        Row row = new Row(id, label, tooltip, baseY, modified);

        int controlRight = panelLeft + panelWidth - 8;
        int resetX = controlRight - resetSize;
        int toggleX = resetX - 6 - toggleW;

        ButtonWidget toggleBtn = ButtonWidget.builder(Text.empty(), b -> toggle.run())
                .dimensions(toggleX, 0, toggleW, ctrlH).build();
        ButtonWidget resetBtn = ButtonWidget.builder(Text.empty(), b -> reset.run())
                .dimensions(resetX, 0, resetSize, resetSize).build();

        addSelectableChild(toggleBtn);
        addSelectableChild(resetBtn);

        row.toggleWidget = toggleBtn;
        row.toggleState = getter;
        row.resetWidget = resetBtn;
        row.resetX = resetX;
        row.controlX = toggleX;
        row.controlW = toggleW;
        rows.add(row);
        return baseY + rowH + rowGap;
    }

    private int addCycleRow(String id, int baseY, int btnW,
                            Supplier<Text> valueText, Runnable cycle, Runnable reset,
                            BooleanSupplier modified) {
        Text label = Text.translatable("elytraarc.option." + id);
        Text tooltip = Text.translatable("elytraarc.option." + id + ".tooltip");
        Row row = new Row(id, label, tooltip, baseY, modified);

        int controlRight = panelLeft + panelWidth - 8;
        int resetX = controlRight - resetSize;
        int btnX = resetX - 6 - btnW;

        ButtonWidget cycleBtn = ButtonWidget.builder(Text.empty(), b -> cycle.run())
                .dimensions(btnX, 0, btnW, ctrlH).build();
        ButtonWidget resetBtn = ButtonWidget.builder(Text.empty(), b -> reset.run())
                .dimensions(resetX, 0, resetSize, resetSize).build();

        addSelectableChild(cycleBtn);
        addSelectableChild(resetBtn);

        row.cycleWidget = cycleBtn;
        row.cycleLabel = valueText;
        row.resetWidget = resetBtn;
        row.resetX = resetX;
        row.controlX = btnX;
        row.controlW = btnW;
        rows.add(row);
        return baseY + rowH + rowGap;
    }

    private int contentTopY() {
        int viewportH = listBottom - listTop;
        if (maxScroll == 0) {
            return listTop + Math.max(2, (viewportH - contentHeight) / 2);
        }
        return listTop + 2 - (int) Math.round(scrollOffset);
    }

    private void updateLayout() {
        int originY = contentTopY();
        for (Row row : rows) {
            int rowY = originY + row.baseY;
            boolean vis = rowY + rowH > listTop && rowY < listBottom;
            int ctrlY = rowY + (rowH - ctrlH) / 2;
            row.screenY = rowY;
            if (row.slider != null) {
                row.slider.setX(row.controlX);
                row.slider.setY(ctrlY);
                row.slider.visible = vis;
                row.slider.active = vis;
            }
            if (row.toggleWidget != null) {
                row.toggleWidget.setX(row.controlX);
                row.toggleWidget.setY(ctrlY);
                row.toggleWidget.visible = vis;
                row.toggleWidget.active = vis;
            }
            if (row.cycleWidget != null) {
                row.cycleWidget.setX(row.controlX);
                row.cycleWidget.setY(ctrlY);
                row.cycleWidget.visible = vis;
                row.cycleWidget.active = vis;
            }
            if (row.resetWidget != null) {
                row.resetWidget.setX(row.resetX);
                row.resetWidget.setY(ctrlY);
                row.resetWidget.visible = vis;
                row.resetWidget.active = vis && row.isModified();
            }
        }
        for (FooterBtn fb : footerButtons) {
            fb.widget.active = fb.enabled.getAsBoolean();
        }
    }

    @Override
    public boolean mouseScrolled(@scrollArgs@) {
        if (maxScroll > 0 && my >= listTop && my <= listBottom) {
            scrollOffset = clamp(scrollOffset - dy * 18.0, 0, maxScroll);
            updateLayout();
            return true;
        }
        return false;
    }

    @Override
    public void render(DrawContext g, int mouseX, int mouseY, float delta) {
        if (!initialized) return;

        @backdrop@
        g.fill(0, 0, width, height, COL_BACKDROP);
        updateLayout();

        g.fill(0, 0, width, headerH, COL_CHROME);
        g.fill(0, headerH - 1, width, headerH, COL_BORDER);
        int titleW = textRenderer.getWidth(title);
        g.drawCenteredTextWithShadow(textRenderer, title, width / 2, (headerH - 9) / 2, COL_TEXT);
        g.fill(width / 2 - Math.min(48, titleW / 3), headerH - 1,
                width / 2 + Math.min(48, titleW / 3), headerH, COL_ACCENT);

        drawPreviewBanner(g);

        int originY = contentTopY();
        Row hoveredRow = null;

        g.enableScissor(panelLeft - 2, listTop, panelLeft + panelWidth + 8, listBottom);

        for (SectionHeader sec : sections) {
            int sy = originY + sec.baseY;
            if (sy + sectionH < listTop || sy > listBottom) continue;
            int labelY = sy + Math.max(0, (sectionH - 8) / 2);
            g.drawText(textRenderer, sec.title, panelLeft + 4, labelY, COL_TEXT_MUTED, false);
            int lineX = panelLeft + 10 + textRenderer.getWidth(sec.title);
            int lineEnd = panelLeft + panelWidth - 4;
            if (lineX < lineEnd) {
                g.fill(lineX, labelY + 4, lineEnd, labelY + 5, 0xFF2B3544);
            }
        }

        for (Row row : rows) {
            int ry = row.screenY;
            if (ry + rowH < listTop || ry > listBottom) continue;

            boolean hovered = mouseY >= listTop && mouseY <= listBottom
                    && inside(mouseX, mouseY, panelLeft, ry, panelWidth, rowH);
            boolean focused = (row.slider != null && row.slider.isFocused())
                    || (row.toggleWidget != null && row.toggleWidget.isFocused())
                    || (row.cycleWidget != null && row.cycleWidget.isFocused());
            boolean highlight = hovered || focused;
            if (hovered && hoveredRow == null) hoveredRow = row;
            if (focused && hoveredRow == null) hoveredRow = row;

            g.fill(panelLeft, ry, panelLeft + panelWidth, ry + rowH, highlight ? COL_ROW_HOVER : COL_ROW);
            if (highlight) {
                drawOutline(g, panelLeft, ry, panelWidth, rowH, COL_ROW_BORDER);
                g.fill(panelLeft, ry, panelLeft + 2, ry + rowH, COL_ACCENT);
            } else {
                drawOutline(g, panelLeft, ry, panelWidth, rowH, 0x44293444);
            }

            int maxLabelRight = row.controlX - 10;
            int maxLabelW = Math.max(40, maxLabelRight - (panelLeft + 10));
            String trimmed = trimLabel(row.label.getString(), maxLabelW);
            g.drawText(textRenderer, trimmed, panelLeft + 10, ry + (rowH - 8) / 2, highlight ? 0xFFFFFFFF : COL_TEXT, false);

            int ctrlY = ry + (rowH - ctrlH) / 2;
            boolean inView = mouseY >= listTop && mouseY <= listBottom;
            if (row.slider != null) {
                drawSlider(g, row.slider, mouseX, mouseY, inView, row.sliderValue.format());
            } else if (row.toggleWidget != null) {
                drawToggle(g, row.controlX, ctrlY, row.controlW, ctrlH,
                        row.toggleState.getAsBoolean(),
                        inView && inside(mouseX, mouseY, row.controlX, ctrlY, row.controlW, ctrlH),
                        row.toggleWidget.isFocused());
            } else if (row.cycleWidget != null) {
                drawCycleButton(g, row.controlX, ctrlY, row.controlW, ctrlH,
                        row.cycleLabel.get(),
                        inView && inside(mouseX, mouseY, row.controlX, ctrlY, row.controlW, ctrlH),
                        row.cycleWidget.isFocused());
            }

            drawResetIcon(g, row.resetX, ctrlY, resetSize, row.isModified(),
                    inView && inside(mouseX, mouseY, row.resetX, ctrlY, resetSize, resetSize));
        }

        g.disableScissor();

        if (maxScroll > 0) {
            int trackX = panelLeft + panelWidth + 4;
            int trackTop = listTop + 4;
            int trackH = Math.max(16, listBottom - listTop - 8);
            g.fill(trackX, trackTop, trackX + 3, trackTop + trackH, COL_SCROLL_TRACK);
            int thumbH = Math.max(18, (int) Math.round(trackH * (double) trackH / contentHeight));
            int thumbY = trackTop + (int) Math.round((trackH - thumbH) * (scrollOffset / maxScroll));
            g.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, COL_SCROLL_THUMB);
        }

        int infoTop = listBottom;
        g.fill(0, infoTop, width, infoTop + infoH, 0xCC0E131A);
        g.fill(0, infoTop, width, infoTop + 1, COL_BORDER);
        Text desc = hoveredRow != null
                ? hoveredRow.tooltip
                : Text.translatable("elytraarc.config.hint.default");
        List<OrderedText> lines = textRenderer.wrapLines(desc, panelWidth - 12);
        int maxLines = Math.min(2, lines.size());
        int lineStep = 9;
        int startTextY = infoTop + 1 + (infoH - 1 - maxLines * lineStep) / 2;
        int descColor = hoveredRow != null ? COL_TEXT_DESC : COL_TEXT_MUTED;
        for (int i = 0; i < maxLines; i++) {
            g.drawCenteredTextWithShadow(textRenderer, lines.get(i), width / 2, startTextY + i * lineStep, descColor);
        }

        int footTop = height - footerH;
        g.fill(0, footTop, width, height, COL_CHROME);
        g.fill(0, footTop, width, footTop + 1, COL_BORDER);
        for (FooterBtn fb : footerButtons) {
            boolean fbEnabled = fb.enabled.getAsBoolean();
            boolean hovered = fbEnabled && inside(mouseX, mouseY, fb.x, fb.y, fb.w, fb.h);
            int fill;
            int border;
            int textCol;
            if (!fbEnabled) {
                fill = COL_BTN_DISABLED;
                border = 0x552D3846;
                textCol = COL_TEXT_DISABLED;
            } else if (fb.style == FooterStyle.PRIMARY) {
                fill = hovered ? COL_ACCENT_FILL_HOVER : COL_ACCENT_FILL;
                border = COL_ACCENT;
                textCol = 0xFFFFFFFF;
            } else {
                fill = hovered ? COL_BTN_HOVER : COL_BTN;
                border = hovered ? 0xFF56687E : COL_BTN_BORDER;
                textCol = COL_TEXT;
            }
            g.fill(fb.x, fb.y, fb.x + fb.w, fb.y + fb.h, fill);
            drawOutline(g, fb.x, fb.y, fb.w, fb.h, border);
            if (fb.widget.isFocused() && fbEnabled) {
                drawOutline(g, fb.x - 1, fb.y - 1, fb.w + 2, fb.h + 2, COL_ACCENT);
            }
            g.drawCenteredTextWithShadow(textRenderer, fb.label, fb.x + fb.w / 2, fb.y + (fb.h - 8) / 2, textCol);
        }
    }

    private void drawPreviewBanner(DrawContext g) {
        int top = headerH + 3;
        int bottom = top + previewH - 4;
        int boxH = bottom - top;
        g.fill(panelLeft, top, panelLeft + panelWidth, bottom, COL_PREVIEW_BG);
        g.fill(panelLeft, top, panelLeft + panelWidth, top + boxH / 2, COL_PREVIEW_SKY);
        g.fill(panelLeft, top + boxH / 2, panelLeft + panelWidth, top + boxH / 2 + 1, 0x336EF5CE);
        drawOutline(g, panelLeft, top, panelWidth, boxH, COL_BORDER);

        double elapsed = (System.nanoTime() - openNanos) * 1e-9;
        float pitchErr = (float) (Math.sin(elapsed * 0.95) * 20.0);
        float flowPhase = (float) (elapsed * 6.5);

        syncPreviewDraft();
        double cx = panelLeft + panelWidth / 2.0;
        double cy = top + boxH / 2.0;

        g.enableScissor(panelLeft + 1, top + 1, panelLeft + panelWidth - 1, bottom - 1);
        AirflowArcRenderer.renderPreview(g::fill, cx, cy, previewDraft, pitchErr, flowPhase);
        g.disableScissor();

        g.drawText(textRenderer, Text.translatable("elytraarc.config.preview.label"),
                panelLeft + 8, top + 6, COL_TEXT_MUTED, false);

        String statusKey = Math.abs(pitchErr) <= 3.0f
                ? "elytraarc.config.preview.optimal"
                : pitchErr > 0.0f ? "elytraarc.config.preview.dive" : "elytraarc.config.preview.climb";
        int statusColor = Math.abs(pitchErr) <= 3.0f
                ? COL_ACCENT_BRIGHT
                : pitchErr > 0.0f ? 0xFF56CCFF : 0xFFFFC45C;
        Text status = Text.translatable(statusKey);
        g.drawText(textRenderer, status, panelLeft + panelWidth - 8 - textRenderer.getWidth(status), top + 6, statusColor, false);

        Text modeText = Text.translatable(flightMode == ElytraArcConfig.FlightMode.SWOOP
                ? "elytraarc.mode.swoop" : "elytraarc.mode.steady");
        g.drawText(textRenderer, modeText, panelLeft + 8, bottom - 13, COL_VALUE, false);
    }

    private void drawSlider(DrawContext g, CleanSlider s, int mx, int my, boolean inViewport, String valueText) {
        int x = s.getX();
        int y = s.getY();
        int w = s.getWidth();
        int h = s.getHeight();
        boolean hovered = inViewport && inside(mx, my, x, y, w, h);

        int valueW = 42;
        int trackX = x;
        int trackW = Math.max(24, w - valueW - 4);
        int trackY = y + h / 2 - 2;
        int trackH = 4;

        g.fill(trackX, trackY, trackX + trackW, trackY + trackH, COL_TRACK);
        drawOutline(g, trackX, trackY, trackW, trackH, hovered || s.isFocused() ? 0xFF4F6075 : COL_TRACK_BORDER);
        int fillW = (int) Math.round(clamp(s.fraction(), 0, 1) * trackW);
        if (fillW > 0) {
            g.fill(trackX, trackY, trackX + fillW, trackY + trackH, COL_ACCENT);
        }

        int thumbW = 6;
        int thumbH = Math.min(11, h - 1);
        int thumbX = trackX + (int) Math.round(clamp(s.fraction(), 0, 1) * (trackW - thumbW));
        int thumbY = y + (h - thumbH) / 2;
        g.fill(thumbX, thumbY, thumbX + thumbW, thumbY + thumbH, hovered || s.isFocused() ? 0xFFFFFFFF : 0xFFE3EBF2);
        drawOutline(g, thumbX, thumbY, thumbW, thumbH, hovered || s.isFocused() ? COL_ACCENT : 0xFF141B24);

        int tw = textRenderer.getWidth(valueText);
        g.drawText(textRenderer, valueText, x + w - tw, y + (h - 8) / 2, COL_VALUE, false);
    }

    private void drawToggle(DrawContext g, int x, int y, int w, int h, boolean on, boolean hovered, boolean focused) {
        int bg = on ? (hovered ? COL_ACCENT_FILL_HOVER : COL_ACCENT_FILL) : (hovered ? 0xFF283240 : COL_TRACK);
        int border = on ? COL_ACCENT : (hovered || focused ? 0xFF56687E : COL_TRACK_BORDER);
        g.fill(x, y, x + w, y + h, bg);
        drawOutline(g, x, y, w, h, border);

        int knobW = 7;
        int knobH = Math.max(7, h - 5);
        int knobY = y + (h - knobH) / 2;
        int knobX = on ? (x + w - knobW - 3) : (x + 3);
        g.fill(knobX, knobY, knobX + knobW, knobY + knobH, on ? 0xFFFFFFFF : 0xFF7D8B9D);

        Text state = Text.translatable(on ? "options.on" : "options.off");
        int textX = on ? (x + (w - knobW - 3) / 2) : (x + knobW + 3 + (w - knobW - 3) / 2);
        g.drawCenteredTextWithShadow(textRenderer, state, textX, y + (h - 8) / 2 + 1, on ? 0xFFFFFFFF : 0xFFABB7C6);
    }

    private void drawCycleButton(DrawContext g, int x, int y, int w, int h, Text value, boolean hovered, boolean focused) {
        int bg = hovered ? COL_BTN_HOVER : COL_BTN;
        int border = hovered || focused ? COL_ACCENT : COL_BTN_BORDER;
        g.fill(x, y, x + w, y + h, bg);
        drawOutline(g, x, y, w, h, border);
        String trimmed = trimLabel(value.getString(), Math.max(20, w - 10));
        g.drawCenteredTextWithShadow(textRenderer, trimmed, x + w / 2, y + (h - 8) / 2, COL_VALUE);
    }

    private void drawResetIcon(DrawContext g, int x, int y, int size, boolean active, boolean hovered) {
        int bg = active ? (hovered ? COL_BTN_HOVER : COL_BTN) : 0x00000000;
        int border = active ? (hovered ? COL_ACCENT : COL_BTN_BORDER) : 0x44323F50;
        if (active) g.fill(x, y, x + size, y + size, bg);
        drawOutline(g, x, y, size, size, border);
        int c = active ? (hovered ? 0xFFFFFFFF : 0xFFDCE5EE) : 0xFF536073;
        int cx = x + size / 2;
        int cy = y + size / 2;
        g.fill(cx - 2, cy - 3, cx + 2, cy - 2, c);
        g.fill(cx + 2, cy - 2, cx + 3, cy + 2, c);
        g.fill(cx - 2, cy + 2, cx + 2, cy + 3, c);
        g.fill(cx - 3, cy + 1, cx - 2, cy + 2, c);
        g.fill(cx - 3, cy - 2, cx - 2, cy - 1, c);
        g.fill(cx - 2, cy - 2, cx - 1, cy - 1, c);
        g.fill(cx - 3, cy - 1, cx - 1, cy, c);
    }

    private void drawOutline(DrawContext g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    private String trimLabel(String text, int maxWidth) {
        if (textRenderer.getWidth(text) <= maxWidth) return text;
        String dots = "…";
        int limit = Math.max(8, maxWidth - textRenderer.getWidth(dots));
        return textRenderer.trimToWidth(text, limit) + dots;
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @FunctionalInterface
    private interface ValueFormatter {
        String format();
    }

    private enum FooterStyle {
        PRIMARY, SECONDARY
    }

    private static final class SectionHeader {
        final Text title;
        final int baseY;

        SectionHeader(Text title, int baseY) {
            this.title = title;
            this.baseY = baseY;
        }
    }

    private static final class FooterBtn {
        final ButtonWidget widget;
        final int x, y, w, h;
        final Text label;
        final FooterStyle style;
        final BooleanSupplier enabled;

        FooterBtn(ButtonWidget widget, int x, int y, int w, int h, Text label, FooterStyle style, BooleanSupplier enabled) {
            this.widget = widget;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.label = label;
            this.style = style;
            this.enabled = enabled;
        }
    }

    private static final class Row {
        final String id;
        final Text label;
        final Text tooltip;
        final int baseY;
        final BooleanSupplier modified;

        int screenY;
        int controlX;
        int controlW;
        int resetX;

        CleanSlider slider;
        ValueFormatter sliderValue;
        ButtonWidget toggleWidget;
        BooleanSupplier toggleState;
        ButtonWidget cycleWidget;
        Supplier<Text> cycleLabel;
        ButtonWidget resetWidget;

        Row(String id, Text label, Text tooltip, int baseY, BooleanSupplier modified) {
            this.id = id;
            this.label = label;
            this.tooltip = tooltip;
            this.baseY = baseY;
            this.modified = modified;
        }

        boolean isModified() {
            return modified.getAsBoolean();
        }
    }

    private static final class CleanSlider extends SliderWidget {
        private final int min;
        private final int max;
        private final int step;
        private final IntSupplier getter;
        private final IntConsumer setter;

        CleanSlider(int x, int y, int w, int h, int min, int max, int step, IntSupplier getter, IntConsumer setter) {
            super(x, y, w, h, Text.empty(), (getter.getAsInt() - min) / (double) (max - min));
            this.min = min;
            this.max = max;
            this.step = step;
            this.getter = getter;
            this.setter = setter;
        }

        double fraction() {
            return value;
        }

        void syncFromModel() {
            value = clamp((getter.getAsInt() - min) / (double) (max - min), 0.0, 1.0);
        }

        private int snappedValue() {
            int raw = min + (int) Math.round(value * (max - min));
            int snapped = min + Math.round((raw - min) / (float) step) * step;
            return Math.max(min, Math.min(max, snapped));
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.empty());
        }

        @Override
        protected void applyValue() {
            setter.accept(snappedValue());
        }

        @Override
        public void @sliderRender@(DrawContext g, int mouseX, int mouseY, float delta) {
        }
    }
}
