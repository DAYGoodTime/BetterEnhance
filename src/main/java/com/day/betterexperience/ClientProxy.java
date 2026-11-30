package com.day.betterexperience;

import net.minecraft.util.EnumChatFormatting;

import com.day.betterexperience.api.BGEMachineList;
import com.day.betterexperience.client.render.MaxGlassRenderer;
import com.day.betterexperience.common.block.SuperWoodGlass;
import com.gtnewhorizon.gtnhlib.util.AnimatedTooltipHandler;

import cpw.mods.fml.common.event.FMLInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        MaxGlassRenderer.register((SuperWoodGlass) BGEMachineList.SuperWoodGlass.getBlock());
        for (BGEMachineList entry : BGEMachineList.values()) {
            if (!entry.isRegistered()) continue;
            if (entry == BGEMachineList.BetterTSTNetherInterface
                || entry == BGEMachineList.BetterTSTPreciseHighEnergyPhotonicQuantumMaster) {
                AnimatedTooltipHandler.addItemTooltip(
                    entry.get(1),
                    AnimatedTooltipHandler.translatedText("betterexperience.tooltip.tst_original_author"));
            }
            AnimatedTooltipHandler.addItemTooltip(
                entry.get(1),
                AnimatedTooltipHandler.translatedText(
                    "betterexperience.tooltip.added_by",
                    EnumChatFormatting.GREEN + "BetterGTExperience" + EnumChatFormatting.GRAY));
        }
    }
}
