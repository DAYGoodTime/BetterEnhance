package com.day.betterexperience.common.machine.hatch;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static gregtech.common.misc.WirelessNetworkManager.addEUToGlobalEnergyMap;
import static gregtech.common.misc.WirelessNetworkManager.strongCheckOrAddUser;
import static gregtech.common.misc.WirelessNetworkManager.ticks_between_energy_addition;

import java.math.BigInteger;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.cleanroommc.modularui.factory.PosGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.utils.item.ItemStackHandler;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.day.betterexperience.BetterGTExperience;
import com.day.betterexperience.client.gui.ConfigurableWirelessEnergyHatchGui;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.Textures;
import gregtech.api.enums.VoltageIndex;
import gregtech.api.interfaces.IHideTooltipEnergyInfo;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatchEnergy;
import gregtech.api.metatileentity.implementations.MTEHatchEnergyDebug;
import gregtech.api.util.GTUtility;
import gregtech.api.util.tooltip.MarkdownTooltipLoader;
import gregtech.common.blocks.ItemMachines;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import tectech.thing.metaTileEntity.hatch.MTEHatchEnergyMulti;

@IMetaTileEntity.SkipGenerateDescription
@IMetaTileEntity.SkipGenerateName
public class ConfigurableWirelessEnergyHatch extends MTEHatchEnergy implements IHideTooltipEnergyInfo {

    public static final int DEFAULT_VOLTAGE_TIER = 1;
    public static final int DEFAULT_AMPERAGE = 1;
    public static final int MAX_VOLTAGE_TIER = 30;
    public static final long DEFAULT_BUFFER = 576L;
    private static final BigInteger LONG_MAX = BigInteger.valueOf(Long.MAX_VALUE);
    private static final String DEBUG_HATCH_CLASS = "com.science.gtnl.common.machine.hatch.DebugEnergyHatch";
    private static final String POWER_TAG = "betterexperienceConfiguredPower";
    private static final ResourceLocation TOOLTIP = new ResourceLocation(
        BetterGTExperience.MODID,
        "configurable-wireless-energy-hatch");

    // The parent has no inventory slots. Keep the upgrade inventory separate.
    private final ItemStackHandler hatchInventory = new ItemStackHandler(1) {

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            super.onContentsChanged(slot);
            recalculateSourceLimits(true);
        }
    };

    private int voltageTier = DEFAULT_VOLTAGE_TIER;
    private int amperage = DEFAULT_AMPERAGE;
    private boolean unlimited;
    private BigInteger sourceMaxPower = BigInteger.valueOf(8);
    private long sourceBuffer = DEFAULT_BUFFER;
    private long refillInterval = 1;
    private UUID ownerUuid;

    public ConfigurableWirelessEnergyHatch(int id, String name, String regionalName) {
        super(id, name, regionalName, 0);
        recalculateSourceLimits(true);
    }

    private ConfigurableWirelessEnergyHatch(String name, String[] description, ITexture[][][] textures) {
        super(name, 0, description, textures);
        recalculateSourceLimits(true);
    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new ConfigurableWirelessEnergyHatch(mName, mDescriptionArray, mTextures);
    }

    public ItemStackHandler getHatchInventory() {
        return hatchInventory;
    }

    public static boolean isValidHatchStack(ItemStack stack) {
        IMetaTileEntity source = ItemMachines.getMetaTileEntity(stack);
        return !(source instanceof ConfigurableWirelessEnergyHatch)
            && (source instanceof MTEHatchEnergy || source instanceof MTEHatchEnergyMulti);
    }

    public static long voltageFromTier(int tier) {
        return 2L << (2 * GTUtility.clamp(tier, 0, MAX_VOLTAGE_TIER));
    }

    private static boolean isDebugHatch(IMetaTileEntity source) {
        for (Class<?> type = source.getClass(); type != null; type = type.getSuperclass()) {
            if (type == MTEHatchEnergyDebug.class || DEBUG_HATCH_CLASS.equals(type.getName())) return true;
        }
        return false;
    }

    private void recalculateSourceLimits(boolean resetEmpty) {
        ItemStack stack = hatchInventory.getStackInSlot(0);
        IMetaTileEntity source = ItemMachines.getMetaTileEntity(stack);
        unlimited = source != null && isValidHatchStack(stack) && isDebugHatch(source);
        if (unlimited) {
            sourceMaxPower = LONG_MAX;
            sourceBuffer = Long.MAX_VALUE;
        } else if (isValidHatchStack(stack) && source instanceof MetaTileEntity energy) {
            long amps = energy instanceof MTEHatchEnergyMulti multi ? multi.maxWorkingAmperesIn()
                : energy.maxAmperesIn();
            sourceMaxPower = BigInteger.valueOf(Math.max(1, energy.maxEUInput()))
                .multiply(BigInteger.valueOf(Math.max(1, amps)));
            sourceBuffer = Math.max(1, energy.maxEUStore());
        } else {
            sourceMaxPower = BigInteger.valueOf(8);
            sourceBuffer = DEFAULT_BUFFER;
            if (resetEmpty) {
                voltageTier = DEFAULT_VOLTAGE_TIER;
                amperage = DEFAULT_AMPERAGE;
            }
        }
        if (!unlimited) {
            while (voltageTier > 0 && BigInteger.valueOf(maxEUInput())
                .compareTo(sourceMaxPower) > 0) {
                voltageTier--;
            }
            amperage = Math.min(amperage, getMaxAllowedAmperageForCurrentTier());
        }
        if (getBaseMetaTileEntity() != null && getBaseMetaTileEntity().getStoredEU() > maxEUStore()) {
            setEUVar(maxEUStore());
        }
        settingsChanged();
    }

    private BigInteger configuredPower() {
        return BigInteger.valueOf(maxEUInput())
            .multiply(BigInteger.valueOf(amperage));
    }

    private void settingsChanged() {
        // Leave one tick's reserve, and never refill more slowly than the inherited buffer permits.
        BigInteger bufferedTicks = BigInteger.valueOf(sourceBuffer)
            .divide(configuredPower());
        refillInterval = bufferedTicks.subtract(BigInteger.ONE)
            .max(BigInteger.ONE)
            .min(BigInteger.valueOf(ticks_between_energy_addition))
            .longValue();
        markDirty();
        notifyWatchers();
    }

    public int getVoltageTier() {
        return voltageTier;
    }

    public void setVoltageTier(int tier) {
        int next = GTUtility.clamp(tier, 0, MAX_VOLTAGE_TIER);
        if (!unlimited && BigInteger.valueOf(voltageFromTier(next))
            .compareTo(sourceMaxPower) > 0) return;
        voltageTier = next;
        amperage = Math.min(amperage, getMaxAllowedAmperageForCurrentTier());
        settingsChanged();
    }

    public int getAmperage() {
        return amperage;
    }

    public void setAmperage(int amp) {
        amperage = GTUtility.clamp(amp, 1, getMaxAllowedAmperageForCurrentTier());
        settingsChanged();
    }

    public int getMaxAllowedAmperageForCurrentTier() {
        if (unlimited) return Integer.MAX_VALUE;
        return sourceMaxPower.divide(BigInteger.valueOf(maxEUInput()))
            .min(BigInteger.valueOf(Integer.MAX_VALUE))
            .max(BigInteger.ONE)
            .intValue();
    }

    public boolean isUnlimited() {
        return unlimited;
    }

    public long getRefillInterval() {
        return unlimited ? 1 : refillInterval;
    }

    public long getSourceMaxPower() {
        return sourceMaxPower.min(LONG_MAX)
            .longValue();
    }

    public String getSourceMaxPowerText() {
        return formatNumber(sourceMaxPower);
    }

    @Override
    public String getLocalName() {
        if (!hasOwnLocalName()) return super.getLocalName();
        return StatCollector.translateToLocal("betterexperience.machine.configurable_wireless_energy_hatch.name");
    }

    @Override
    public ConnectionType getConnectionType() {
        return ConnectionType.WIRELESS;
    }

    @Override
    public boolean isEnetInput() {
        return false;
    }

    @Override
    public long maxEUInput() {
        return voltageFromTier(voltageTier);
    }

    @Override
    public long getInputTier() {
        return GTUtility.getTier(maxEUInput());
    }

    @Override
    public byte getTierForStructure() {
        return (byte) GTUtility.clamp((int) getInputTier(), 0, GTValues.V.length - 1);
    }

    @Override
    public long maxAmperesIn() {
        return amperage;
    }

    @Override
    public long maxEUStore() {
        return sourceBuffer;
    }

    @Override
    public long getMinimumStoredEU() {
        return configuredPower().min(BigInteger.valueOf(maxEUStore()))
            .longValue();
    }

    @Override
    public void onFirstTick(IGregTechTileEntity tile) {
        super.onFirstTick(tile);
        if (tile.isServerSide()) {
            ownerUuid = tile.getOwnerUuid();
            strongCheckOrAddUser(ownerUuid);
            fetchEnergy(true);
        }
    }

    @Override
    public void onPreTick(IGregTechTileEntity tile, long tick) {
        super.onPreTick(tile, tick);
        if (tile.isServerSide() && (unlimited || tick % refillInterval == 0)) {
            fetchEnergy(false);
        }
    }

    private void fetchEnergy(boolean initial) {
        if (unlimited) {
            setEUVar(maxEUStore());
            return;
        }
        if (ownerUuid == null) return;
        long current = Math.max(0, getBaseMetaTileEntity().getStoredEU());
        long remaining = maxEUStore() - current;
        if (remaining <= 0) return;
        long transfer = initial ? remaining
            : configuredPower().multiply(BigInteger.valueOf(refillInterval))
                .min(BigInteger.valueOf(remaining))
                .longValue();
        if (transfer > 0 && addEUToGlobalEnergyMap(ownerUuid, -transfer)) {
            setEUVar(current + transfer);
        }
    }

    @Override
    public void onBlockDestroyed() {
        IGregTechTileEntity tile = getBaseMetaTileEntity();
        ItemStack stack = hatchInventory.getStackInSlot(0);
        if (stack != null && tile != null && tile.isServerSide()) {
            tile.getWorld()
                .spawnEntityInWorld(
                    new EntityItem(
                        tile.getWorld(),
                        tile.getXCoord() + 0.5,
                        tile.getYCoord() + 0.5,
                        tile.getZCoord() + 0.5,
                        stack.copy()));
            hatchInventory.setStackInSlot(0, null);
        }
        super.onBlockDestroyed();
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity tile, ForgeDirection side, ForgeDirection facing, int colorIndex,
        boolean active, boolean redstone) {
        ITexture base = getCasingTexture();
        if (base == null) {
            base = Textures.BlockIcons.MACHINE_CASINGS[VoltageIndex.MAX][colorIndex + 1];
        }
        return side == facing ? getTexturesActive(base) : new ITexture[] { base };
    }

    @Override
    public ITexture[] getTexturesActive(ITexture base) {
        int tier = VoltageIndex.MAX + 1;
        ITexture overlay;
        if (amperage > 64) overlay = Textures.BlockIcons.OVERLAYS_ENERGY_ON_WIRELESS_LASER[tier];
        else if (amperage > 16) overlay = Textures.BlockIcons.OVERLAYS_ENERGY_ON_WIRELESS_64A[tier];
        else if (amperage > 4) overlay = Textures.BlockIcons.OVERLAYS_ENERGY_ON_WIRELESS_16A[tier];
        else if (amperage > 2) overlay = Textures.BlockIcons.OVERLAYS_ENERGY_ON_WIRELESS_4A[tier];
        else overlay = Textures.BlockIcons.OVERLAYS_ENERGY_ON_WIRELESS[tier];
        return new ITexture[] { base, overlay };
    }

    @Override
    public ITexture[] getTexturesInactive(ITexture base) {
        return getTexturesActive(base);
    }

    @Override
    public boolean onRightclick(IGregTechTileEntity tile, EntityPlayer player) {
        openGui(player);
        return true;
    }

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        super.saveNBTData(tag);
        writeConfiguration(tag);
        tag.setTag("hatchSlot", hatchInventory.serializeNBT());
    }

    @Override
    public void setItemNBT(NBTTagCompound tag) {
        super.setItemNBT(tag);
        // The inserted hatch drops separately; never also embed it in the machine item.
        writeConfiguration(tag);
    }

    private void writeConfiguration(NBTTagCompound tag) {
        tag.setInteger("voltageTier", voltageTier);
        tag.setInteger("configAmperage", amperage);
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        super.loadNBTData(tag);
        if (tag.hasKey("hatchSlot")) hatchInventory.deserializeNBT(tag.getCompoundTag("hatchSlot"));
        voltageTier = GTUtility.clamp(
            tag.hasKey("voltageTier") ? tag.getInteger("voltageTier") : DEFAULT_VOLTAGE_TIER,
            0,
            MAX_VOLTAGE_TIER);
        amperage = Math.max(1, tag.hasKey("configAmperage") ? tag.getInteger("configAmperage") : DEFAULT_AMPERAGE);
        recalculateSourceLimits(false);
    }

    @Override
    public String[] getDescription() {
        return MarkdownTooltipLoader.STANDARD.loadStandardPath(TOOLTIP, Collections.emptyMap())
            .toArray(new String[0]);
    }

    @Override
    public boolean isGivingInformation() {
        return true;
    }

    @Override
    public String[] getInfoData() {
        return new String[] {
            StatCollector.translateToLocalFormatted("gt.tileentity.throughput", formatNumber(configuredPower())) };
    }

    @Override
    public void getWailaNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y,
        int z) {
        super.getWailaNBTData(player, tile, tag, world, x, y, z);
        tag.setString(POWER_TAG, formatNumber(configuredPower()));
    }

    @Override
    public void getWailaBody(ItemStack stack, List<String> tooltip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        tooltip.add(
            StatCollector.translateToLocalFormatted(
                "gt.tileentity.throughput",
                accessor.getNBTData()
                    .getString(POWER_TAG)));
    }

    @Override
    protected boolean useMui2() {
        return true;
    }

    @Override
    public ModularPanel buildUI(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        return new ConfigurableWirelessEnergyHatchGui(this).build(data, syncManager, settings);
    }
}
