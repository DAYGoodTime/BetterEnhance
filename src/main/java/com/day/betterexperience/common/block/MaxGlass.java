package com.day.betterexperience.common.block;

import net.minecraft.block.BlockBreakable;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public final class MaxGlass extends BlockBreakable {

    private int renderId;

    public MaxGlass() {
        super("betterexperience:max_glass", Material.glass, false);
        setBlockName("betterexperience.max_glass");
        setHardness(0.3F);
        setLightOpacity(0);
        setStepSound(soundTypeGlass);
        setCreativeTab(CreativeTabs.tabBlock);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return renderId;
    }

    @SideOnly(Side.CLIENT)
    public void setRenderId(int renderId) {
        this.renderId = renderId;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderBlockPass() {
        return 1;
    }
}
