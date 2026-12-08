package com.day.betterexperience.client.gui;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.drawable.GuiTextures;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.LongSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.value.sync.StringSyncValue;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.slot.ItemSlot;
import com.cleanroommc.modularui.widgets.slot.ModularSlot;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;
import com.day.betterexperience.common.machine.hatch.ConfigurableWirelessEnergyHatch;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.VoltageIndex;
import gregtech.api.util.GTUtility;
import gregtech.common.gui.modularui.hatch.base.MTEHatchBaseGui;

public class ConfigurableWirelessEnergyHatchGui extends MTEHatchBaseGui<ConfigurableWirelessEnergyHatch> {

    private static final String KEY = "betterexperience.gui.configurable_wireless_energy_hatch.";

    public ConfigurableWirelessEnergyHatchGui(ConfigurableWirelessEnergyHatch machine) {
        super(machine);
    }

    @Override
    protected int getBasePanelHeight() {
        return super.getBasePanelHeight() + 64;
    }

    @Override
    protected boolean supportsBottomRowOverlap() {
        return false;
    }

    @Override
    protected ParentWidget<?> createContentSection(ModularPanel panel, PanelSyncManager syncManager) {
        IntSyncValue tier = new IntSyncValue(machine::getVoltageTier, machine::setVoltageTier).allowC2S();
        IntSyncValue amps = new IntSyncValue(machine::getAmperage, machine::setAmperage).allowC2S();
        BooleanSyncValue unlimited = new BooleanSyncValue(machine::isUnlimited);
        StringSyncValue cap = new StringSyncValue(machine::getSourceMaxPowerText);
        LongSyncValue buffer = new LongSyncValue(machine::maxEUStore);
        LongSyncValue refillInterval = new LongSyncValue(machine::getRefillInterval);
        syncManager.syncValue("tier", tier);
        syncManager.syncValue("amps", amps);
        syncManager.syncValue("unlimited", unlimited);
        syncManager.syncValue("cap", cap);
        syncManager.syncValue("buffer", buffer);
        syncManager.syncValue("refillInterval", refillInterval);

        Flow column = Flow.column()
            .fullWidth()
            .coverChildrenHeight()
            .crossAxisAlignment(Alignment.CrossAxis.START)
            .childPadding(4);
        Flow slotRow = Flow.row()
            .fullWidth()
            .height(18)
            .childPadding(4)
            .crossAxisAlignment(Alignment.CrossAxis.CENTER);
        slotRow.child(
            new ItemSlot().slot(
                new ModularSlot(machine.getHatchInventory(), 0).singletonSlotGroup()
                    .filter(ConfigurableWirelessEnergyHatch::isValidHatchStack))
                .addTooltipLine(StatCollector.translateToLocal(KEY + "slot_tip")));
        slotRow.child(
            IKey.lang(KEY + "slot")
                .asWidget());
        column.child(slotRow);
        column.child(
            IKey.dynamic(
                () -> unlimited.getBoolValue() ? StatCollector.translateToLocal(KEY + "unlimited")
                    : StatCollector.translateToLocalFormatted(KEY + "cap", cap.getStringValue()))
                .asWidget()
                .fullWidth()
                .height(20)
                .textAlign(Alignment.TopLeft));
        column.child(
            IKey.dynamic(
                () -> StatCollector.translateToLocalFormatted(KEY + "buffer", formatNumber(buffer.getLongValue())))
                .asWidget()
                .fullWidth()
                .height(12));

        column.child(
            IKey.dynamic(
                () -> unlimited.getBoolValue() ? StatCollector.translateToLocal(KEY + "refill_debug")
                    : StatCollector.translateToLocalFormatted(
                        KEY + "refill_interval",
                        formatNumber(refillInterval.getLongValue())))
                .asWidget()
                .fullWidth()
                .height(12));

        Flow voltageRow = controlRow();
        voltageRow.child(
            new TextFieldWidget().size(28, 14)
                .setMaxLength(2)
                .setFormatAsInteger(true)
                .numbersInt(0, ConfigurableWirelessEnergyHatch.MAX_VOLTAGE_TIER)
                .value(tier)
                .defaultNumber(ConfigurableWirelessEnergyHatch.DEFAULT_VOLTAGE_TIER)
                .addTooltipLine(StatCollector.translateToLocal(KEY + "tier_tip")));
        voltageRow.child(
            new ButtonWidget<>().size(18, 18)
                .overlay(GuiTextures.GRAPH)
                .onMousePressed(button -> {
                    if (button != 0 && button != 1) return false;
                    tier.setIntValue(
                        Math.max(
                            0,
                            Math.min(
                                ConfigurableWirelessEnergyHatch.MAX_VOLTAGE_TIER,
                                tier.getIntValue() + (button == 0 ? 1 : -1))),
                        true,
                        true);
                    return true;
                })
                .addTooltipLine(StatCollector.translateToLocal(KEY + "tier_button")));
        voltageRow.child(
            IKey.dynamic(
                () -> StatCollector.translateToLocal("GT5U.gui.text.voltagetier") + " ("
                    + getColoredVoltageTierName(tier.getIntValue())
                    + ")")
                .asWidget());
        column.child(voltageRow);
        column.child(
            IKey.dynamic(
                () -> formatNumber(ConfigurableWirelessEnergyHatch.voltageFromTier(tier.getIntValue())) + " EU/t")
                .asWidget()
                .fullWidth()
                .height(12));

        Flow ampRow = controlRow();
        ampRow.child(
            new TextFieldWidget().size(72, 14)
                .setMaxLength(10)
                .setFormatAsInteger(true)
                .numbersInt(1, Integer.MAX_VALUE)
                .value(amps)
                .defaultNumber(ConfigurableWirelessEnergyHatch.DEFAULT_AMPERAGE));
        ampRow.child(
            IKey.lang("GT5U.gui.text.amperage")
                .asWidget());
        ampRow.child(
            new ButtonWidget<>().size(18, 18)
                .overlay(GuiTextures.MAZE)
                .onMousePressed(button -> {
                    if (button != 0 && button != 1) return false;
                    int current = amps.getIntValue();
                    int next = button == 0 ? (int) Math.min(Integer.MAX_VALUE, (long) current * 2)
                        : Math.max(1, current / 2);
                    amps.setIntValue(next, true, true);
                    return true;
                })
                .addTooltipLine(StatCollector.translateToLocal(KEY + "amp_button")));
        column.child(ampRow);
        return super.createContentSection(panel, syncManager).child(column);
    }

    private static String getColoredVoltageTierName(int configuredLevel) {
        // Level 1 is ULV, which has index 0 in GT's tier table.
        int voltageTier = Math.max(0, configuredLevel - 1);
        if (voltageTier <= VoltageIndex.MAX) return GTUtility.getColoredTierNameFromTier((byte) voltageTier);

        int maxPlusTier = VoltageIndex.MAX + 1;
        return GTValues.TIER_COLORS[maxPlusTier] + GTValues.VN[maxPlusTier]
            + (voltageTier - VoltageIndex.MAX)
            + EnumChatFormatting.RESET;
    }

    private Flow controlRow() {
        return Flow.row()
            .fullWidth()
            .height(18)
            .childPadding(3)
            .mainAxisAlignment(Alignment.MainAxis.START)
            .crossAxisAlignment(Alignment.CrossAxis.CENTER);
    }
}
