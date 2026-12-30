package com.day.betterexperience.common.item;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.day.betterexperience.BetterGTExperience;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class WirelessUpgradeChip extends Item {

    public static final String ID = "wireless_upgrade_chip";

    public WirelessUpgradeChip() {
        setUnlocalizedName(BetterGTExperience.MODID + "." + ID);
        setTextureName(BetterGTExperience.MODID + ":" + ID);
        setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
        tooltip.add(StatCollector.translateToLocal("item.betterexperience.wireless_upgrade_chip.tooltip"));
    }
}
