package com.day.betterexperience.client.hivetracker;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.client.config.GuiCheckBox;

final class HiveSettingsScreen extends GuiScreen {

    private static final int SELECT_ALL = 10;
    private static final int CLEAR = 11;
    private static final int NEAREST_ONLY = 12;
    private static final int DONE = 13;
    private static final int HIVE_ID_START = 100;
    private static final int PANEL_PADDING = 12;
    private static final int HEADER_HEIGHT = 37;
    private static final int ROW_HEIGHT = 17;
    private static final int FOOTER_HEIGHT = 46;
    private static final int ICON_OFFSET = 20;

    private final HiveSettings options;
    private final Map<HiveType, GuiCheckBox> choices = new EnumMap<>(HiveType.class);
    private final Map<HiveType, ItemStack> icons = new EnumMap<>(HiveType.class);
    private final String hint;
    private int left;
    private int top;
    private int right;
    private int bottom;
    private GuiCheckBox nearestOnly;
    private boolean changed;

    HiveSettingsScreen(HiveSettings options, Map<HiveType, Block> hiveBlocks, KeyBinding toggle) {
        this.options = options;
        hint = I18n.format("hivetracker.settings.hint", GameSettings.getKeyDisplayString(toggle.getKeyCode()));
        for (Map.Entry<HiveType, Block> entry : hiveBlocks.entrySet()) {
            HiveType type = entry.getKey();
            icons.put(type, new ItemStack(entry.getValue(), 1, type.metadata));
        }
    }

    @Override
    public void initGui() {
        int panelWidth = Math.min(width - 16, 340);
        int rows = (icons.size() + 1) / 2;
        int panelHeight = HEADER_HEIGHT + rows * ROW_HEIGHT + FOOTER_HEIGHT;
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        right = left + panelWidth;
        bottom = top + panelHeight;

        int columnWidth = (panelWidth - 2 * PANEL_PADDING) / 2;
        // Leave room for the icon, Forge's 13-pixel checkbox and a gap between columns.
        int labelWidth = columnWidth - ICON_OFFSET - 13 - 4;
        int index = 0;
        for (HiveType type : icons.keySet()) {
            int x = left + PANEL_PADDING + ICON_OFFSET + (index % 2) * columnWidth;
            int y = top + HEADER_HEIGHT + (index / 2) * ROW_HEIGHT + 3;
            String label = fontRendererObj.trimStringToWidth(type.displayName(), labelWidth);
            GuiCheckBox box = new GuiCheckBox(HIVE_ID_START + index, x, y, label, options.selected.contains(type));
            box.packedFGColour = type.color;
            choices.put(type, box);
            buttonList.add(box);
            index++;
        }
        int buttonsY = bottom - 25;
        int contentLeft = left + PANEL_PADDING;
        buttonList
            .add(new GuiButton(SELECT_ALL, contentLeft, buttonsY, 52, 20, I18n.format("hivetracker.settings.all")));
        buttonList
            .add(new GuiButton(CLEAR, contentLeft + 56, buttonsY, 52, 20, I18n.format("hivetracker.settings.clear")));
        nearestOnly = new GuiCheckBox(
            NEAREST_ONLY,
            contentLeft,
            bottom - 40,
            I18n.format("hivetracker.settings.nearest"),
            options.nearestOnly);
        buttonList.add(nearestOnly);
        buttonList.add(new GuiButton(DONE, right - PANEL_PADDING - 80, buttonsY, 80, 20, I18n.format("gui.done")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == DONE) {
            mc.displayGuiScreen(null);
            return;
        }
        options.selected.clear();
        for (Map.Entry<HiveType, GuiCheckBox> entry : choices.entrySet()) {
            GuiCheckBox box = entry.getValue();
            if (button.id == SELECT_ALL || button.id == CLEAR) box.setIsChecked(button.id == SELECT_ALL);
            if (box.isChecked()) options.selected.add(entry.getKey());
        }
        options.nearestOnly = nearestOnly.isChecked();
        changed = true;
    }

    @Override
    public void onGuiClosed() {
        if (changed) options.save();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int cx = width / 2;
        drawRect(left, top, right, bottom, 0xD0101018);
        drawCenteredString(fontRendererObj, I18n.format("hivetracker.settings.title"), cx, top + 8, 0xFFE36F);
        drawCenteredString(fontRendererObj, hint, cx, top + 21, 0xCCCCCC);
        int contentLeft = left + PANEL_PADDING;
        int contentRight = right - PANEL_PADDING;
        drawRect(contentLeft, top + 32, contentRight, top + 33, 0x55FFFFFF);
        drawRect(contentLeft, bottom - FOOTER_HEIGHT + 1, contentRight, bottom - FOOTER_HEIGHT + 2, 0x55FFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);

        RenderHelper.enableGUIStandardItemLighting();
        try {
            for (Map.Entry<HiveType, GuiCheckBox> entry : choices.entrySet()) {
                GuiCheckBox box = entry.getValue();
                itemRender.renderItemAndEffectIntoGUI(
                    fontRendererObj,
                    mc.getTextureManager(),
                    icons.get(entry.getKey()),
                    box.xPosition - ICON_OFFSET,
                    box.yPosition - 3);
            }
        } finally {
            RenderHelper.disableStandardItemLighting();
            GL11.glColor4f(1, 1, 1, 1);
        }
    }
}
