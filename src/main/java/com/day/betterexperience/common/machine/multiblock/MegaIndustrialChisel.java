package com.day.betterexperience.common.machine.multiblock;

import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.Muffler;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static gregtech.api.util.GTStructureUtility.chainAllGlasses;
import static gregtech.api.util.GTStructureUtility.ofCoil;
import static gregtech.api.util.GTStructureUtility.ofFrame;

import java.util.List;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.day.betterexperience.common.machine.multiblock.base.WirelessUpgrade;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.api.casing.Casings;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.HeatingCoilLevel;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.VoltageIndex;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.misc.GTStructureChannels;
import gregtech.common.tileentities.machines.multi.MTEIndustrialChisel;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;

@IMetaTileEntity.SkipGenerateDescription
public class MegaIndustrialChisel extends MTEIndustrialChisel {

    private static final String MAIN = "main";
    private static final int WIDTH = 15;
    private static final int HEIGHT = 16;
    private static final int DEPTH = 16;
    private static final int OFFSET_X = 7;
    private static final int OFFSET_Y = 14;
    private static final int OFFSET_Z = 0;
    private static final int BASE_PARALLEL = 256;
    private static final float BASE_SPEED = 3.0F;
    private static final float EU_MODIFIER = 0.75F;
    private static final int GLASS_SPEED_STEP_PERCENT = 50;
    private static final int GLASS_UNSET = -1;

    private static final int HINT_BUS_AND_MAINTENANCE = 1;
    private static final int HINT_ENERGY = 2;
    private static final int HINT_MUFFLER = 3;

    // spotless:off
    private static final IStructureDefinition<MTEIndustrialChisel> STRUCTURE = StructureDefinition
        .<MTEIndustrialChisel>builder()
        .addShape(MAIN, new String[][] {
            { // z = 0
                "               ", "               ", "               ", "               ",
                "               ", "               ", "               ", "               ",
                "               ", "               ", "               ", "               ",
                "               ", "   F-------F   ", "   SHHH~HHHS   ", "   FF     FF   "
            },
            { // z = 1
                "               ", "               ", "               ", "               ",
                "  SFFFFFFFFFS  ", "  SSGGGGGGGSS  ", "  SGGGGGGGGGS  ", "  SGGGGGGGGGS  ",
                "  SGGGGGGGGGS  ", "  SGGGGGGGGGS  ", "  SGGGGGGGGGS  ", "  SGGGGGGGGGS  ",
                "  SSGGGGGGGSS  ", " SSSS-----SSSS ", " HHSSSSSSSSSHH ", " FFFSSSSSSSFFF "
            },
            { // z = 2
                "               ", "               ", "               ", "               ",
                " SSSFFFFFFFSSS ", " SDPPPPPPPPPDS ", " SF---------FS ", " SF---------FS ",
                " SF---------FS ", " SF---------FS ", " SF---------FS ", " SF---------FS ",
                " SS---------SS ", "SSSSSPPPPPSSSSS", "SSSSSSSSSSSSSSS", "SSSFFFFFFFFFSSS"
            },
            { // z = 3
                "               ", "               ", "               ", "               ",
                "SSFFGGGGGGGFFSS", "SFP---------PFS", "FS-----------SF", "FS-----------SF",
                "FS-----------SF", "FS-----------SF", "FS-----------SF", "FS-----------SF",
                "SS-----------SS", "SS-DDPPPPPDD-SS", "HSSSSSSSSSSSSSH", "SSSFF-----FFSSS"
            },
            { // z = 4
                "               ", "               ", "               ", "               ",
                " SFGGGGGGGGGFS ", " GP---------PG ", " G-----------G ", " G-----------G ",
                " G-----------G ", " G-----------G ", " G-----------G ", " G-----------G ",
                " G-DCCCCCCCD-G ", "SS-DFPPPPPFD-SS", "HSSSSSSSSSSSSSH", "SSSFF-----FFSSS"
            },
            { // z = 5
                "               ", "               ", "               ", "               ",
                " SFGGGGGGGGGFS ", " GP---------PG ", " G-----------G ", " G-----------G ",
                " G-----------G ", " G-----------G ", " G-----------G ", " G-----------G ",
                " G-CSSSSSSSC-G ", "SS--P-----P--SS", "HSSFFFFFFFFFSSH", " FF         FF "
            },
            { // z = 6
                "               ", "               ", "               ", "               ",
                " SFGGGGGGGGGFS ", " GP---FFF---PG ", " GD--FSSSF--DG ", " G---SSDSS---G ",
                " G----CCC----G ", " G-----------G ", " G-----------G ", " G-----------G ",
                " G-CSCCCCCSC-G ", "SS--P-----P--SS", "HSSFFFFFFFFFSSH", " FF         FF "
            },
            { // z = 7
                "               ", "               ", "    PPPDPPP    ", "       P       ",
                "SSFFGGGPGGGFFSS", "FFDDPPPDPPPDDFF", " FDFFSDDDSFFDF ", " GP--SDPDS--PG ",
                " GP---CPC---PG ", " GC----I----CG ", " GP---------PG ", " GP---------PG ",
                "FSDCSCSSSCSCDSF", "SSDPPPPDPPPPDSS", "SSSSSSSSSSSSSSS", "SSSFFFFFFFFFSSS"
            },
            { // z = 8
                "   FFF   FFF   ", "  FCCCF FCCCF  ", "  FCDCF FCDCF  ", "  FCCCF FCCCF  ",
                " SFFFFGGGFFFFS ", " GP---FFF---PG ", " GD--FSSSF--DG ", " G---SSDSS---G ",
                " G----CCC----G ", " G-----------G ", " G-----------G ", " G-----------G ",
                " G-CSCSSSCSC-G ", "SS--P-----P--SS", "SSSFFFFFFFFFSSS", " FF         FF "
            },
            { // z = 9
                "               ", "   CCC   CCC   ", "   CPC   CPC   ", "   CCC   CCC   ",
                " SFFFFGGGFFFFS ", " GP---------PG ", " G-----------G ", " G-----------G ",
                " G-----------G ", " G-----------G ", " G-----------G ", " G-----------G ",
                " G-CSCSSSCSC-G ", "SS--P-----P--SS", "SSSFFFFFFFFFSSS", " FF         FF "
            },
            { // z = 10
                "               ", "   CCC   CCC   ", "   CPC   CPC   ", "   CCC   CCC   ",
                " SFFFFGGGFFFFS ", " GP---------PG ", " G-----------G ", " G-----------G ",
                " G-----------G ", " G-----------G ", " G-----------G ", " G-----------G ",
                " G-CSCCCCCSC-G ", "SS--P-----P--SS", "HSSFFFFFFFFFSSH", " FF         FF "
            },
            { // z = 11
                "               ", "   CCC   CCC   ", "   CPC   CPC   ", "   CCC   CCC   ",
                " SFFFFGGGFFFFS ", " GP---------PG ", " G-----------G ", " G-----------G ",
                " G-----------G ", " G-----------G ", " G-----------G ", " G-----------G ",
                " G-CSSSSSSSC-G ", "SS--P-----P--SS", "HSSFFFFFFFFFSSH", " FF         FF "
            },
            { // z = 12
                "   FFF   FFF   ", "  FCCCF FCCCF  ", "  FCDCF FCDCF  ", "  FCCCF FCCCF  ",
                " SFFFFGGGFFFFS ", " GP---------PG ", " G-----------G ", " G-----------G ",
                " G-----------G ", " G-----------G ", " G-----------G ", " G-----------G ",
                " G-DCCCCCCCD-G ", "SS-DFPPPPPFD-SS", "HSSSSSSSSSSSSSH", "SSSFF-----FFSSS"
            },
            { // z = 13
                "               ", "               ", "               ", "               ",
                "SSMFGGGGGGGFSSS", "SFP---------PFS", "FS-----------SF", "FS-----------SF",
                "FS-----------SF", "FS-----------SF", "FS-----------SF", "FS-----------SF",
                "SS-FFFFFFFFF-SS", "SS-DDPPPPPDD-SS", "HSSSSSSSSSSSSSH", "SSSFF-----FFSSS"
            },
            { // z = 14
                "               ", "               ", "               ", "               ",
                " SSSFFFFFFFSSS ", " SSDPPPPPPPDSS ", " SSPGGGGGGGPSS ", " SSPGGGGGGGPSS ",
                " SSDGGGGGGGDSS ", " SSPGGGGGGGPSS ", " SSPGGGGGGGPSS ", " SSPGGGGGGGPSS ",
                " SSDSSSSSSSDSS ", "SSSSSSSSSSSSSSS", "SSSSSSSSSSSSSSS", "SSSFFFFFFFFFSSS"
            },
            { // z = 15
                "               ", "               ", "               ", "               ",
                "               ", "               ", "               ", "               ",
                "               ", "               ", "               ", "               ",
                " SSSS     SSSS ", " SEEE     EEES ", " SEEE     EEES ", " FFFF     FFFF "
            }
        })
        // spotless:on
        .addElement('S', Casings.SturdyPrinterCasing.asElement())
        .addElement('F', ofFrame(Materials.Steel))
        .addElement(
            'G',
            chainAllGlasses(
                GLASS_UNSET,
                (machine, tier) -> ((MegaIndustrialChisel) machine).glassTier = tier,
                machine -> ((MegaIndustrialChisel) machine).glassTier))
        .addElement(
            'C',
            GTStructureChannels.HEATING_COIL.use(
                ofCoil(
                    (machine, level) -> { ((MegaIndustrialChisel) machine).coilLevel = level; },
                    machine -> ((MegaIndustrialChisel) machine).coilLevel)))
        .addElement('P', Casings.SteelPipeCasing.asElement())
        .addElement('D', Casings.SteelGearBoxCasing.asElement())
        .addElement('I', Casings.IronFence.asElement())
        .addElement(
            'H',
            buildHatchAdder(MTEIndustrialChisel.class).atLeast(InputBus, OutputBus, Maintenance)
                .casingIndex(Casings.SturdyPrinterCasing.textureId)
                .hint(HINT_BUS_AND_MAINTENANCE)
                .buildAndChain(Casings.SturdyPrinterCasing.asElement()))
        .addElement(
            'E',
            buildHatchAdder(MTEIndustrialChisel.class).atLeast(Energy.or(ExoticEnergy))
                .casingIndex(Casings.SturdyPrinterCasing.textureId)
                .hint(HINT_ENERGY)
                .buildAndChain(Casings.SturdyPrinterCasing.asElement()))
        .addElement('M', Muffler.newAny(Casings.SturdyPrinterCasing.textureId, HINT_MUFFLER))
        .build();

    private final WirelessUpgrade wirelessUpgrade = new WirelessUpgrade();
    private int glassTier = GLASS_UNSET;
    private HeatingCoilLevel coilLevel = HeatingCoilLevel.None;

    public MegaIndustrialChisel(int id, String name, String regionalName) {
        super(id, name, regionalName);
    }

    private MegaIndustrialChisel(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new MegaIndustrialChisel(mName);
    }

    @Override
    public IStructureDefinition<MTEIndustrialChisel> getStructureDefinition() {
        return STRUCTURE;
    }

    @Override
    public void construct(ItemStack stack, boolean hintsOnly) {
        buildPiece(MAIN, stack, hintsOnly, OFFSET_X, OFFSET_Y, OFFSET_Z);
    }

    @Override
    public int survivalConstruct(ItemStack stack, int budget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece(MAIN, stack, OFFSET_X, OFFSET_Y, OFFSET_Z, budget, env, false, true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity tile, ItemStack stack, List<StructureError> errors) {
        glassTier = GLASS_UNSET;
        coilLevel = HeatingCoilLevel.None;
        if (!checkPiece(MAIN, OFFSET_X, OFFSET_Y, OFFSET_Z, errors)) return;
        if (!wirelessUpgrade.isInstalled()) checkHasAnyEnergy(errors);
        checkOneMaintenanceHatch(errors);
        checkHasInputBus(errors);
        checkHasOutputBus(errors);
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return super.createProcessingLogic().setEuModifier(EU_MODIFIER)
            .setSpeedBonusSupplier(this::getDurationModifier);
    }

    private double getDurationModifier() {
        int glassUpgrades = Math.max(0, glassTier - VoltageIndex.HV);
        return 1.0D / (BASE_SPEED * (1.0D + glassUpgrades * GLASS_SPEED_STEP_PERCENT / 100.0D));
    }

    @Override
    public long getMaxInputVoltage() {
        return wirelessUpgrade.isInstalled() ? WirelessUpgrade.MAX_VOLTAGE : super.getMaxInputVoltage();
    }

    @Override
    public long getAverageInputVoltage() {
        return wirelessUpgrade.isInstalled() ? WirelessUpgrade.MAX_VOLTAGE : super.getAverageInputVoltage();
    }

    @Override
    protected void setProcessingLogicPower(ProcessingLogic logic) {
        if (wirelessUpgrade.isInstalled()) {
            wirelessUpgrade.configurePower(logic, getBaseMetaTileEntity());
        } else {
            super.setProcessingLogicPower(logic);
        }
        boolean perfectOverclock = glassTier >= VoltageIndex.UEV
            && getAverageInputVoltage() >= GTValues.V[VoltageIndex.UEV];
        logic.setOverclock(perfectOverclock ? 4.0D : 2.0D, 4.0D);
    }

    @Override
    public boolean drainEnergyInput(long eu) {
        if (!wirelessUpgrade.isInstalled()) return super.drainEnergyInput(eu);
        return wirelessUpgrade.drain(getBaseMetaTileEntity(), eu);
    }

    @Override
    public boolean onRightclick(IGregTechTileEntity tile, EntityPlayer player) {
        return wirelessUpgrade.onRightclick(this, tile, player, true) || super.onRightclick(tile, player);
    }

    @Override
    public void onFirstTick(IGregTechTileEntity tile) {
        super.onFirstTick(tile);
        wirelessUpgrade.onFirstTick(tile);
    }

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        super.saveNBTData(tag);
        wirelessUpgrade.save(tag);
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        super.loadNBTData(tag);
        wirelessUpgrade.load(tag);
    }

    @Override
    public void setItemNBT(NBTTagCompound tag) {
        super.setItemNBT(tag);
        wirelessUpgrade.save(tag);
    }

    @Override
    public void addAdditionalTooltipInformation(ItemStack stack, List<String> tooltip) {
        super.addAdditionalTooltipInformation(stack, tooltip);
        WirelessUpgrade.addStatus(stack.getTagCompound(), tooltip);
    }

    @Override
    public void getWailaNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y,
        int z) {
        super.getWailaNBTData(player, tile, tag, world, x, y, z);
        wirelessUpgrade.save(tag);
    }

    @Override
    public void getWailaBody(ItemStack stack, List<String> tooltip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        super.getWailaBody(stack, tooltip, accessor, config);
        WirelessUpgrade.addStatus(accessor.getNBTData(), tooltip);
    }

    @Override
    public int getMaxParallelRecipes() {
        return BASE_PARALLEL << Math.max(0, coilLevel.getTier());
    }

    @Override
    public int getPollutionPerSecond(ItemStack stack) {
        return 500;
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        return new MultiblockTooltipBuilder()
            .addMachineType(StatCollector.translateToLocal("gt.mbtt.machine_type.chisel"))
            .addMarkdown(
                new ResourceLocation("betterexperience", "mega-industrial-chisel"),
                Map.of(
                    "baseParallel",
                    BASE_PARALLEL,
                    "baseSpeed",
                    Math.round(BASE_SPEED * 100),
                    "baseEUt",
                    Math.round(EU_MODIFIER * 100),
                    "glassSpeedStep",
                    GLASS_SPEED_STEP_PERCENT))
            .addPollutionAmount(getPollutionPerSecond(null))
            .beginStructureBlock(WIDTH, HEIGHT, DEPTH, false)
            .addController(StatCollector.translateToLocal("betterexperience.machine.mega_industrial_chisel.controller"))
            .addCasing("483–517", Casings.SturdyPrinterCasing.getLocalizedName(), false)
            .addCasing("331", OrePrefixes.frameGt.getLocalizedNameForItem(Materials.Steel), false)
            .addCasing("310", StatCollector.translateToLocal("gt.mbtt.structure.any_tiered_glass"), true)
            .addCasing("134", StatCollector.translateToLocal("GT5U.structure.heating_coil"), true)
            .addCasing("121", Casings.SteelPipeCasing.getLocalizedName(), false)
            .addCasing("52", Casings.SteelGearBoxCasing.getLocalizedName(), false)
            .addCasing("1", Casings.IronFence.getLocalizedName(), false)
            .addMiscHatch(
                "1+",
                StatCollector.translateToLocal("gt.mbtt.structure.input_or_chisel_bus"),
                Casings.SturdyPrinterCasing.getLocalizedName(),
                HINT_BUS_AND_MAINTENANCE)
            .addOutputBus("1+", Casings.SturdyPrinterCasing.getLocalizedName(), HINT_BUS_AND_MAINTENANCE)
            .addMaintenanceHatch("1", Casings.SturdyPrinterCasing.getLocalizedName(), HINT_BUS_AND_MAINTENANCE)
            .addEnergyHatch("0+", Casings.SturdyPrinterCasing.getLocalizedName(), HINT_ENERGY)
            .addMiscHatch(
                "0+",
                StatCollector.translateToLocal("GT5U.MBTT.ExoticEnergyHatch"),
                Casings.SturdyPrinterCasing.getLocalizedName(),
                HINT_ENERGY)
            .addMufflerHatch(
                "1",
                StatCollector.translateToLocal("betterexperience.machine.mega_industrial_chisel.muffler_position"),
                HINT_MUFFLER)
            .addStructureInfo(
                StatCollector.translateToLocal("betterexperience.machine.mega_industrial_chisel.hatch_requirements"))
            .addSubChannel(GTStructureChannels.BOROGLASS)
            .addSubChannel(GTStructureChannels.HEATING_COIL)
            .toolTipFinisher();
    }
}
