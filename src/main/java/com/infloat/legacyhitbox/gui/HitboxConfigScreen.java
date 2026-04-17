package com.infloat.legacyhitbox.gui;

import com.google.common.base.Predicate;
import com.infloat.legacyhitbox.HitboxConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;

import java.util.ArrayList;
import java.util.List;

/**
 * Config screen for Legacy Hitbox.
 *
 * Solid mode layout:
 *   Title: "Hitbox Config"
 *   [Hitboxes: ON/OFF]  [Solid Color / Gradient]
 *   Red:   [___]
 *   Green: [___]
 *   Blue:  [___]
 *   Alpha: [___]
 *   [Solid color swatch]
 *   Thickness: [___]
 *   [Done]
 *
 * Gradient mode layout:
 *   Title: "Hitbox Config"
 *   [Hitboxes: ON/OFF]  [Solid Color / Gradient]
 *   --- Top Color ---   --- Bottom Color ---
 *   Red:   [___]        Red:   [___]
 *   Green: [___]        Green: [___]
 *   Blue:  [___]        Blue:  [___]
 *   Alpha: [___]
 *   [Gradient swatch preview]
 *   Thickness: [___]
 *   [Done]
 */
public class HitboxConfigScreen extends Screen {

    private final Screen parent;

    // Field indices — solid mode
    private static final int F_RED       = 0;
    private static final int F_GREEN     = 1;
    private static final int F_BLUE      = 2;
    private static final int F_ALPHA     = 3;
    private static final int F_THICKNESS = 4;

    // Field indices — gradient mode (insertion order: top/bot interleaved per channel)
    private static final int FG_TOP_RED   = 0;
    private static final int FG_BOT_RED   = 1;
    private static final int FG_TOP_GREEN = 2;
    private static final int FG_BOT_GREEN = 3;
    private static final int FG_TOP_BLUE  = 4;
    private static final int FG_BOT_BLUE  = 5;
    private static final int FG_ALPHA     = 6;
    private static final int FG_THICKNESS = 7;

    private static final int ID_TOGGLE = 0;
    private static final int ID_MODE   = 1;
    private static final int ID_DONE   = 2;

    private static final int TF_BASE_ID = 100;

    // Layout constants
    private static final int START_Y = 40;
    private static final int ROW_H   = 20;

    private final List<TextFieldWidget> fields = new ArrayList<>();

    // Y positions set during init(), used during render()
    private int swatchY;
    private int thicknessFieldY;
    private int alphaFieldY;     // gradient mode only
    private int colorHeaderY;    // gradient mode only

    public HitboxConfigScreen(Screen parent) {
        this.parent = parent;
    }

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    @Override
    public void init() {
        fields.clear();
        buttons.clear();
        HitboxConfig cfg = HitboxConfig.getInstance();

        int cx = this.width / 2;

        // Row 0: enable toggle + color mode buttons
        buttons.add(new ButtonWidget(ID_TOGGLE, cx - 105, START_Y, 95, 20, toggleLabel()));
        buttons.add(new ButtonWidget(ID_MODE,   cx + 10,  START_Y, 95, 20, modeLabel()));

        if (!cfg.gradientEnabled) {
            buildSolidLayout(cx, cfg);
        } else {
            buildGradientLayout(cx, cfg);
        }
    }

    private void buildSolidLayout(int cx, HitboxConfig cfg) {
        int fieldX = cx + 10;
        int fieldW = 60;
        int firstRowY = START_Y + ROW_H;

        fields.add(makeField(TF_BASE_ID + F_RED,       fieldX, firstRowY,           fieldW, String.valueOf(cfg.red),              intPredicate(0, 255)));
        fields.add(makeField(TF_BASE_ID + F_GREEN,     fieldX, firstRowY + ROW_H,   fieldW, String.valueOf(cfg.green),            intPredicate(0, 255)));
        fields.add(makeField(TF_BASE_ID + F_BLUE,      fieldX, firstRowY + ROW_H*2, fieldW, String.valueOf(cfg.blue),             intPredicate(0, 255)));
        fields.add(makeField(TF_BASE_ID + F_ALPHA,     fieldX, firstRowY + ROW_H*3, fieldW, String.valueOf(cfg.alpha),            intPredicate(0, 255)));

        swatchY         = firstRowY + ROW_H * 4 + 3;   // 143: swatch (14px tall) ends at 157
        thicknessFieldY = swatchY + 17;                  // 160: 14px swatch + 3px gap

        fields.add(makeField(TF_BASE_ID + F_THICKNESS, fieldX, thicknessFieldY, fieldW, String.format("%.1f", cfg.thickness), floatPredicate(0.5f, 5.0f)));
        buttons.add(new ButtonWidget(ID_DONE, cx - 100, thicknessFieldY + 24, 200, 20, "Done"));
    }

    private void buildGradientLayout(int cx, HitboxConfig cfg) {
        // Two columns: left = top color, right = bottom color
        int leftFieldX  = cx - 65;
        int rightFieldX = cx + 55;
        int fieldW      = 55;

        colorHeaderY = START_Y + ROW_H + 3;
        int firstRowY = START_Y + ROW_H * 2;

        // Channel fields, top and bottom interleaved per row
        fields.add(makeField(TF_BASE_ID + FG_TOP_RED,   leftFieldX,  firstRowY,           fieldW, String.valueOf(cfg.red),          intPredicate(0, 255)));
        fields.add(makeField(TF_BASE_ID + FG_BOT_RED,   rightFieldX, firstRowY,           fieldW, String.valueOf(cfg.bottomRed),    intPredicate(0, 255)));
        fields.add(makeField(TF_BASE_ID + FG_TOP_GREEN, leftFieldX,  firstRowY + ROW_H,   fieldW, String.valueOf(cfg.green),        intPredicate(0, 255)));
        fields.add(makeField(TF_BASE_ID + FG_BOT_GREEN, rightFieldX, firstRowY + ROW_H,   fieldW, String.valueOf(cfg.bottomGreen),  intPredicate(0, 255)));
        fields.add(makeField(TF_BASE_ID + FG_TOP_BLUE,  leftFieldX,  firstRowY + ROW_H*2, fieldW, String.valueOf(cfg.blue),         intPredicate(0, 255)));
        fields.add(makeField(TF_BASE_ID + FG_BOT_BLUE,  rightFieldX, firstRowY + ROW_H*2, fieldW, String.valueOf(cfg.bottomBlue),   intPredicate(0, 255)));

        alphaFieldY     = firstRowY + ROW_H * 3 + 2;    // 142: just below the 3 channel rows
        swatchY         = alphaFieldY + ROW_H + 2;       // 164: swatch (20px tall) ends at 184
        thicknessFieldY = swatchY + 23;                  // 187: 20px swatch + 3px gap

        fields.add(makeField(TF_BASE_ID + FG_ALPHA,     cx + 10, alphaFieldY,     60, String.valueOf(cfg.alpha),            intPredicate(0, 255)));
        fields.add(makeField(TF_BASE_ID + FG_THICKNESS, cx + 10, thicknessFieldY, 60, String.format("%.1f", cfg.thickness), floatPredicate(0.5f, 5.0f)));
        buttons.add(new ButtonWidget(ID_DONE, cx - 100, thicknessFieldY + 24, 200, 20, "Done"));
    }

    @Override
    protected void buttonClicked(ButtonWidget button) {
        HitboxConfig cfg = HitboxConfig.getInstance();
        if (button.id == ID_TOGGLE) {
            cfg.enabled = !cfg.enabled;
            button.message = toggleLabel();
        } else if (button.id == ID_MODE) {
            applyFields();                       // preserve typed values before rebuilding
            cfg.gradientEnabled = !cfg.gradientEnabled;
            init();
        } else if (button.id == ID_DONE) {
            applyFields();
            cfg.save();
            this.client.setScreen(parent);
        }
    }

    // -------------------------------------------------------------------------
    // Input delegation
    // -------------------------------------------------------------------------

    @Override
    protected void keyPressed(char typedChar, int keyCode) {
        for (TextFieldWidget field : fields) {
            field.keyPressed(typedChar, keyCode);
        }
        super.keyPressed(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        for (TextFieldWidget field : fields) {
            field.mouseClicked(mouseX, mouseY, mouseButton);
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    // -------------------------------------------------------------------------
    // Rendering
    // -------------------------------------------------------------------------

    @Override
    public void render(int mouseX, int mouseY, float tickDelta) {
        renderBackground();

        HitboxConfig cfg = HitboxConfig.getInstance();
        int cx = this.width / 2;

        drawCenteredString(this.textRenderer, "Hitbox Config", cx, 20, 0xFFFFFF);

        if (!cfg.gradientEnabled) {
            renderSolidMode(cx, cfg);
        } else {
            renderGradientMode(cx, cfg);
        }

        for (TextFieldWidget field : fields) {
            field.render();
        }

        super.render(mouseX, mouseY, tickDelta);
    }

    private void renderSolidMode(int cx, HitboxConfig cfg) {
        int labelX   = cx - 70;
        int firstRowY = START_Y + ROW_H;
        int[] labelColors = { 0xFF5555, 0x55FF55, 0x5555FF, 0xAAAAAA };
        String[] labels   = { "Red:", "Green:", "Blue:", "Alpha:" };

        for (int i = 0; i < 4; i++) {
            drawWithShadow(this.textRenderer, labels[i], labelX, firstRowY + ROW_H * i + 5, labelColors[i]);
        }
        drawWithShadow(this.textRenderer, "Thickness:", labelX, thicknessFieldY + 5, 0xFFFFFF);

        // Live solid color swatch
        int r = getFieldInt(F_RED,   cfg.red);
        int g = getFieldInt(F_GREEN, cfg.green);
        int b = getFieldInt(F_BLUE,  cfg.blue);
        int a = getFieldInt(F_ALPHA, cfg.alpha);
        int argb = (a << 24) | (r << 16) | (g << 8) | b;
        renderSwatch(cx - 10, swatchY, 20, 14, argb, argb);
    }

    private void renderGradientMode(int cx, HitboxConfig cfg) {
        // Section headers
        drawCenteredString(this.textRenderer, "Top Color",    cx - 37, colorHeaderY, 0xDDDDDD);
        drawCenteredString(this.textRenderer, "Bottom Color", cx + 82, colorHeaderY, 0xDDDDDD);

        // Channel labels — two columns
        int leftLabelX  = cx - 110;
        int rightLabelX = cx + 10;
        int firstRowY   = START_Y + ROW_H * 2;
        int[] labelColors = { 0xFF5555, 0x55FF55, 0x5555FF };
        String[] labels   = { "Red:", "Green:", "Blue:" };

        for (int i = 0; i < 3; i++) {
            int rowY = firstRowY + ROW_H * i + 5;
            drawWithShadow(this.textRenderer, labels[i], leftLabelX,  rowY, labelColors[i]);
            drawWithShadow(this.textRenderer, labels[i], rightLabelX, rowY, labelColors[i]);
        }
        drawWithShadow(this.textRenderer, "Alpha:",     cx - 70, alphaFieldY     + 5, 0xAAAAAA);
        drawWithShadow(this.textRenderer, "Thickness:", cx - 70, thicknessFieldY + 5, 0xFFFFFF);

        // Live gradient swatch preview
        int tr = getFieldInt(FG_TOP_RED,   cfg.red);
        int tg = getFieldInt(FG_TOP_GREEN, cfg.green);
        int tb = getFieldInt(FG_TOP_BLUE,  cfg.blue);
        int br = getFieldInt(FG_BOT_RED,   cfg.bottomRed);
        int bg = getFieldInt(FG_BOT_GREEN, cfg.bottomGreen);
        int bb = getFieldInt(FG_BOT_BLUE,  cfg.bottomBlue);
        int a  = getFieldInt(FG_ALPHA,     cfg.alpha);
        int topArgb = (a << 24) | (tr << 16) | (tg << 8) | tb;
        int botArgb = (a << 24) | (br << 16) | (bg << 8) | bb;
        renderSwatch(cx - 30, swatchY, 60, 20, topArgb, botArgb);
    }

    /**
     * Draws a bordered color swatch. When topArgb == botArgb a solid fill is used;
     * otherwise a vertical gradient is drawn row-by-row using fill(), which is
     * guaranteed to work in MC's GUI rendering context.
     */
    private void renderSwatch(int x, int y, int w, int h, int topArgb, int botArgb) {
        // White 1-pixel border
        fill(x - 1, y - 1, x + w + 1, y,         0xFFFFFFFF);
        fill(x - 1, y + h, x + w + 1, y + h + 1, 0xFFFFFFFF);
        fill(x - 1, y - 1, x,         y + h + 1, 0xFFFFFFFF);
        fill(x + w, y - 1, x + w + 1, y + h + 1, 0xFFFFFFFF);

        if (topArgb == botArgb) {
            fill(x, y, x + w, y + h, topArgb);
        } else {
            int ta = (topArgb >> 24) & 0xFF,  tr = (topArgb >> 16) & 0xFF,
                tg = (topArgb >>  8) & 0xFF,  tb =  topArgb        & 0xFF;
            int ba = (botArgb >> 24) & 0xFF,  br = (botArgb >> 16) & 0xFF,
                bg = (botArgb >>  8) & 0xFF,  bb =  botArgb        & 0xFF;
            for (int row = 0; row < h; row++) {
                float t = (h > 1) ? (float) row / (h - 1) : 0f;
                int a = Math.round(ta + (ba - ta) * t);
                int r = Math.round(tr + (br - tr) * t);
                int g = Math.round(tg + (bg - tg) * t);
                int b = Math.round(tb + (bb - tb) * t);
                fill(x, y + row, x + w, y + row + 1, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private TextFieldWidget makeField(int id, int x, int y, int w, String initialText,
                                      Predicate<String> predicate) {
        TextFieldWidget field = new TextFieldWidget(id, this.textRenderer, x, y, w, 18);
        field.setMaxLength(7);
        field.setTextPredicate(predicate);
        field.setText(initialText);
        return field;
    }

    private void applyFields() {
        HitboxConfig cfg = HitboxConfig.getInstance();
        if (!cfg.gradientEnabled) {
            cfg.red       = parseIntField(F_RED,       cfg.red,       0,    255);
            cfg.green     = parseIntField(F_GREEN,     cfg.green,     0,    255);
            cfg.blue      = parseIntField(F_BLUE,      cfg.blue,      0,    255);
            cfg.alpha     = parseIntField(F_ALPHA,     cfg.alpha,     0,    255);
            cfg.thickness = parseFloatField(F_THICKNESS, cfg.thickness, 0.5f, 5.0f);
        } else {
            cfg.red         = parseIntField(FG_TOP_RED,   cfg.red,         0, 255);
            cfg.bottomRed   = parseIntField(FG_BOT_RED,   cfg.bottomRed,   0, 255);
            cfg.green       = parseIntField(FG_TOP_GREEN, cfg.green,       0, 255);
            cfg.bottomGreen = parseIntField(FG_BOT_GREEN, cfg.bottomGreen, 0, 255);
            cfg.blue        = parseIntField(FG_TOP_BLUE,  cfg.blue,        0, 255);
            cfg.bottomBlue  = parseIntField(FG_BOT_BLUE,  cfg.bottomBlue,  0, 255);
            cfg.alpha       = parseIntField(FG_ALPHA,     cfg.alpha,       0, 255);
            cfg.thickness   = parseFloatField(FG_THICKNESS, cfg.thickness, 0.5f, 5.0f);
        }
    }

    /** Returns the current integer value from the given field, or fallback on parse failure. */
    private int getFieldInt(int index, int fallback) {
        try {
            return Integer.parseInt(fields.get(index).getText().trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private int parseIntField(int index, int fallback, int min, int max) {
        try {
            int v = Integer.parseInt(fields.get(index).getText().trim());
            return Math.max(min, Math.min(max, v));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private float parseFloatField(int index, float fallback, float min, float max) {
        try {
            float v = Float.parseFloat(fields.get(index).getText().trim());
            return Math.max(min, Math.min(max, v));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private String toggleLabel() {
        return HitboxConfig.getInstance().enabled ? "Hitboxes: ON" : "Hitboxes: OFF";
    }

    private String modeLabel() {
        return HitboxConfig.getInstance().gradientEnabled ? "Gradient" : "Solid Color";
    }

    // -------------------------------------------------------------------------
    // Input predicates (filter non-numeric characters while typing)
    // -------------------------------------------------------------------------

    /** Accepts strings that are empty or parse to an integer within [min, max]. */
    private static Predicate<String> intPredicate(final int min, final int max) {
        return input -> {
            if (input == null || input.isEmpty()) return true;
            try {
                int v = Integer.parseInt(input);
                return v >= min && v <= max;
            } catch (NumberFormatException e) {
                return false;
            }
        };
    }

    /** Accepts strings that are empty or parse to a float within [min, max]. */
    private static Predicate<String> floatPredicate(final float min, final float max) {
        return input -> {
            if (input == null || input.isEmpty()) return true;
            if (input.equals(".")) return true;
            try {
                float v = Float.parseFloat(input);
                return v >= min && v <= max;
            } catch (NumberFormatException e) {
                return false;
            }
        };
    }
}
