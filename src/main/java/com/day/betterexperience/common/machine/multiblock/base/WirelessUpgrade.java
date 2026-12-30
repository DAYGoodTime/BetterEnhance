package com.day.betterexperience.common.machine.multiblock.base;

import static gregtech.common.misc.WirelessNetworkManager.addEUToGlobalEnergyMap;
import static gregtech.common.misc.WirelessNetworkManager.getUserEU;
import static gregtech.common.misc.WirelessNetworkManager.strongCheckOrAddUser;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.day.betterexperience.common.item.WirelessUpgradeChip;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.VoltageIndex;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.metatileentity.implementations.MTEMultiBlockBase;
import gregtech.api.util.GTUtility;

public final class WirelessUpgrade {

    public static final long MAX_VOLTAGE = GTValues.V[VoltageIndex.MAX];

    private static final String NBT_KEY = "betterexperienceWirelessUpgrade";
    private static final String MESSAGE = "item.betterexperience.wireless_upgrade_chip.";
    private static final BigInteger MAX_INPUT = BigInteger.valueOf(Long.MAX_VALUE);

    private boolean installed;

    public boolean isInstalled() {
        return installed;
    }

    public void load(NBTTagCompound tag) {
        installed = tag.getBoolean(NBT_KEY);
    }

    public void save(NBTTagCompound tag) {
        if (installed) tag.setBoolean(NBT_KEY, true);
    }

    public static void addStatus(NBTTagCompound tag, List<String> tooltip) {
        if (tag != null && tag.getBoolean(NBT_KEY)) {
            tooltip.add(
                EnumChatFormatting.LIGHT_PURPLE + StatCollector.translateToLocal(MESSAGE + "enabled")
                    + EnumChatFormatting.RESET);
        }
    }

    private static UUID ownerOf(IGregTechTileEntity tile) {
        UUID owner = tile == null ? null : tile.getOwnerUuid();
        return Objects.equals(GTUtility.defaultUuid, owner) ? null : owner;
    }

    public void onFirstTick(IGregTechTileEntity tile) {
        if (tile.isServerSide() && installed) {
            UUID owner = ownerOf(tile);
            if (owner != null) strongCheckOrAddUser(owner);
        }
    }

    public long getMaxInputEu(IGregTechTileEntity tile) {
        UUID owner = ownerOf(tile);
        return owner == null ? 0
            : getUserEU(owner).min(MAX_INPUT)
                .longValueExact();
    }

    public void configurePower(ProcessingLogic logic, IGregTechTileEntity tile) {
        long input = getMaxInputEu(tile);
        long voltage = Math.max(1, Math.min(input, MAX_VOLTAGE));
        logic.setAvailableVoltage(voltage);
        logic.setAvailableAmperage(input / voltage);
        logic.setAmperageOC(false);
    }

    public boolean drain(IGregTechTileEntity tile, long eu) {
        if (eu <= 0) return true;
        UUID owner = ownerOf(tile);
        return owner != null && addEUToGlobalEnergyMap(owner, -eu);
    }

    public boolean onRightclick(MTEMultiBlockBase machine, IGregTechTileEntity tile, EntityPlayer player,
        boolean supported) {
        ItemStack held = player.getHeldItem();
        if (held == null || !(held.getItem() instanceof WirelessUpgradeChip)) return false;
        if (!tile.isServerSide()) return true;
        if (!supported) {
            player.addChatComponentMessage(new ChatComponentTranslation(MESSAGE + "unsupported"));
            return true;
        }

        UUID owner = ownerOf(tile);
        if (owner == null || !owner.equals(player.getUniqueID())) {
            player.addChatComponentMessage(new ChatComponentTranslation(MESSAGE + "owner_only"));
            return true;
        }
        if (installed) {
            player.addChatComponentMessage(new ChatComponentTranslation(MESSAGE + "already_installed"));
            return true;
        }
        if (held.stackSize <= 0) return true;

        strongCheckOrAddUser(owner);
        installed = true;
        machine.markDirty();
        machine.onMachineBlockUpdate();
        if (!player.capabilities.isCreativeMode && --held.stackSize == 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
        player.addChatComponentMessage(new ChatComponentTranslation(MESSAGE + "installed"));
        return true;
    }
}
