package com.day.betterexperience.client.gui;

import static com.day.betterexperience.common.machine.multiblock.IndustrialBreedingFarm.CAPACITY;
import static com.day.betterexperience.common.machine.multiblock.IndustrialBreedingFarm.LANG;
import static com.day.betterexperience.common.machine.multiblock.IndustrialBreedingFarm.SEED_SLOT;
import static com.day.betterexperience.common.machine.multiblock.IndustrialBreedingFarm.SPADE_SLOT;
import static com.day.betterexperience.common.machine.multiblock.IndustrialBreedingFarm.SUBSTRATE_SLOT;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.slot.ItemSlot;
import com.cleanroommc.modularui.widgets.slot.ModularSlot;
import com.day.betterexperience.common.machine.multiblock.IndustrialBreedingFarm;
import com.gtnewhorizon.cropsnh.init.CropsNHUITextures;

import gregtech.api.modularui2.GTGuiTextures;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;

public class IndustrialBreedingFarmGui extends MTEMultiBlockBaseGui<IndustrialBreedingFarm> {

    private static final String SLOT_GROUP = "breeding_inventory";

    public IndustrialBreedingFarmGui(IndustrialBreedingFarm machine) {
        super(machine);
    }

    @Override
    protected void registerSyncValues(PanelSyncManager syncManager) {
        super.registerSyncValues(syncManager);
        syncManager.registerSlotGroup(SLOT_GROUP, 3);
    }

    @Override
    protected Flow createLeftPanelGapRow(ModularPanel parent, PanelSyncManager syncManager) {
        Flow row = super.createLeftPanelGapRow(parent, syncManager);
        if (!multiblock.doesBindPlayerInventory()) return row;
        return row
            .child(createSlot(SEED_SLOT, "seed_slot").backgroundOverlay(CropsNHUITextures.OVERLAY_SLOT_SEED_STANDARD))
            .child(
                createSlot(SUBSTRATE_SLOT, "substrate_slot")
                    .backgroundOverlay(GTGuiTextures.OVERLAY_SLOT_BLOCK_STANDARD))
            .child(createSlot(SPADE_SLOT, "spade_slot"));
    }

    private ItemSlot createSlot(int index, String label) {
        return new ItemSlot().slot(new ModularSlot(multiblock.getBreedingInventory(), index) {

            @Override
            public boolean canTakeStack(EntityPlayer player) {
                return multiblock.canEditBreedingInventory() && super.canTakeStack(player);
            }
        }.ignoreMaxStackSize(index != SPADE_SLOT)
            .slotGroup(SLOT_GROUP))
            .tooltipDynamic(tooltip -> {
                tooltip.addLine(StatCollector.translateToLocal(LANG + label));
                if (index != SPADE_SLOT) {
                    tooltip.addLine(StatCollector.translateToLocalFormatted(LANG + "capacity", CAPACITY));
                }
            });
    }
}
