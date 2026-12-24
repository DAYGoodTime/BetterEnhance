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

    private final HiveSettings options;
    private final Map<HiveType, GuiCheckBox> choices = new EnumMap<>(HiveType.class);
    private final Map<HiveType, ItemStack> icons = new EnumMap<>(HiveType.class);
    private final String hint;
    private GuiCheckBox nearestOnly;
    private boolean changed;

    HiveSettingsScreen(HiveSettings options, Block block, KeyBinding toggle) {
        this.options = options;
        hint = I18n.format("hivetracker.settings.hint", GameSettings.getKeyDisplayString(toggle.getKeyCode()));
        for (HiveType type : HiveType.values()) {
            icons.put(type, new ItemStack(block, 1, type.metadata));
        }
    }

    @Override
    public void initGui() {
        int cx = width / 2;
        int cy = height / 2;
        int index = 0;
        for (HiveType type : HiveType.values()) {
            int x = cx - 96 + (index % 2) * 124;
            int y = cy - 42 + (index / 2) * 24;
            GuiCheckBox box = new GuiCheckBox(type.metadata, x, y, type.displayName(), options.selected.contains(type));
            box.packedFGColour = type.color;
            box.width = 96;
            choices.put(type, box);
            buttonList.add(box);
            index++;
        }
        buttonList.add(new GuiButton(SELECT_ALL, cx + 8, cy + 26, 52, 20, I18n.format("hivetracker.settings.all")));
        buttonList.add(new GuiButton(CLEAR, cx + 64, cy + 26, 52, 20, I18n.format("hivetracker.settings.clear")));
        nearestOnly = new GuiCheckBox(
            NEAREST_ONLY,
            cx - 116,
            cy + 66,
            I18n.format("hivetracker.settings.nearest"),
            options.nearestOnly);
        buttonList.add(nearestOnly);
        buttonList.add(new GuiButton(DONE, cx + 36, cy + 62, 80, 20, I18n.format("gui.done")));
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
        int cy = height / 2;
        drawRect(cx - 132, cy - 94, cx + 132, cy + 94, 0xD0101018);
        drawCenteredString(fontRendererObj, I18n.format("hivetracker.settings.title"), cx, cy - 83, 0xFFE36F);
        drawCenteredString(fontRendererObj, hint, cx, cy - 68, 0xCCCCCC);
        drawRect(cx - 116, cy - 54, cx + 116, cy - 53, 0x55FFFFFF);
        drawRect(cx - 116, cy + 53, cx + 116, cy + 54, 0x55FFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);

        RenderHelper.enableGUIStandardItemLighting();
        try {
            for (Map.Entry<HiveType, GuiCheckBox> entry : choices.entrySet()) {
                GuiCheckBox box = entry.getValue();
                itemRender.renderItemAndEffectIntoGUI(
                    fontRendererObj,
                    mc.getTextureManager(),
                    icons.get(entry.getKey()),
                    box.xPosition - 20,
                    box.yPosition - 3);
            }
        } finally {
            RenderHelper.disableStandardItemLighting();
            GL11.glColor4f(1, 1, 1, 1);
        }
    }
}
