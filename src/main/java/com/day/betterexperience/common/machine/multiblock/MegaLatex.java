package com.day.betterexperience.common.machine.multiblock;

import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlocksTiered;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.onElementPass;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static gregtech.api.util.GTStructureUtility.chainAllGlasses;
import static gregtech.api.util.GTStructureUtility.ofFrame;

import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.tuple.Pair;

import com.day.betterexperience.common.machine.multiblock.base.BGTEMultiblockBase;
import com.day.betterexperience.common.recipes.LatexRecipes;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.api.GregTechAPI;
import gregtech.api.casing.Casings;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.Textures.BlockIcons;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.ICasingTextureProvider;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.structure.error.StructureError;
import gregtech.api.structure.error.StructureErrors;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.misc.GTStructureChannels;
import gregtech.common.tileentities.machines.IDualInputInventoryWithPattern;
import tectech.thing.metaTileEntity.hatch.MTEHatchEnergyTunnel;

@IMetaTileEntity.SkipGenerateDescription
public class MegaLatex extends BGTEMultiblockBase<MegaLatex> implements ICasingTextureProvider {

    private static final String MAIN = "main";
    private static final int HORIZONTAL_OFFSET = 7;
    private static final int VERTICAL_OFFSET = 14;
    private static final int DEPTH_OFFSET = 0;
    private static final int MIN_PORT_CASINGS = 24;
    private static final int CASING_TEXTURE = Casings.ChemicallyInertMachineCasing.getTextureId();

    // Trial balance, indexed by the uniform pipe tier from tin to black plutonium.
    private static final int BASE_PARALLEL = 256;
    private static final double BASE_EUT = 0.55;
    private static final double EUT_STEP = 0.025;
    private static final double BASE_DURATION = 0.70;
    private static final double DURATION_STEP = 0.85;
    private static final int SINGULARITY_PARALLEL_MULTIPLIER = 16;

    // Horizontal layers, top to bottom. The three pipe columns are at x=3, 7 and 11.
    // spotless:off
    private static final String[][] SHAPE = {
        {
            "               ",
            "               ",
            "   CCCCCCCCC   ",
            "  CCCCCCCCCCC  ",
            " CCCCCCCCCCCCC ",
            "  CCCCCCCCCCC  ",
            "   CCCCCCCCC   ",
            "               ",
            "               "
        }, {
            "               ",
            "               ",
            "               ",
            "  FFF FFF FFF  ",
            "  FPF FPF FPF  ",
            "  FFF FFF FFF  ",
            "               ",
            "               ",
            "               "
        }, {
            "               ", "               ", "               ",
            "  GGG GGG GGG  ", "  GPG GPG GPG  ", "  GGG GGG GGG  ",
            "               ", "               ", "               "
        }, {
            "               ", "               ", "               ",
            "  GGG GGG GGG  ", "  GPG GPG GPG  ", "  GGG GGG GGG  ",
            "               ", "               ", "               "
        }, {
            "               ", "               ", "               ",
            "  GGG GGG GGG  ", "  GPG GPG GPG  ", "  GGG GGG GGG  ",
            "               ", "               ", "               "
        }, {
            "               ", "               ", "               ",
            "  GGG GGG GGG  ", "  GPG GPG GPG  ", "  GGG GGG GGG  ",
            "               ", "               ", "               "
        }, {
            "               ",
            "               ",
            "   F   F   F   ",
            "  CCCCCCCCCCC  ",
            " FCPCCCPCCCPCF ",
            "  CCCCCCCCCCC  ",
            "   F   F   F   ",
            "               ",
            "               "
        }, {
            "               ", "               ", "               ",
            "  GGG GGG GGG  ", "  GPG GPG GPG  ", "  GGG GGG GGG  ",
            "               ", "               ", "               "
        }, {
            "               ", "               ", "               ",
            "  GGG GGG GGG  ", "  GPG GPG GPG  ", "  GGG GGG GGG  ",
            "               ", "               ", "               "
        }, {
            "               ", "               ", "               ",
            "  GGG GGG GGG  ", "  GPG GPG GPG  ", "  GGG GGG GGG  ",
            "               ", "               ", "               "
        }, {
            "               ", "               ", "               ",
            "  GGG GGG GGG  ", "  GPG GPG GPG  ", "  GGG GGG GGG  ",
            "               ", "               ", "               "
        }, {
            "               ", "               ", "               ",
            "  GGG GGG GGG  ", "  GPG GPG GPG  ", "  GGG GGG GGG  ",
            "               ", "               ", "               "
        }, {
            "               ",
            "               ",
            "               ",
            "  FFF FFF FFF  ",
            "  FPF FPF FPF  ",
            "  FFF FFF FFF  ",
            "               ",
            "               ",
            "               "
        }, {
            "               ",
            " CCCCCCCCCCCCC ",
            " CCCCCCCCCCCCC ",
            " CCCCCCCCCCCCC ",
            " CCCCCCCCCCCCC ",
            " CCCCCCCCCCCCC ",
            " CCCCCCCCCCCCC ",
            " CCCCCCCCCCCCC ",
            "               "
        }, {
            "  HHHHH~HHHHH  ",
            " HHCCCCCCCCCHH ",
            "HHCCCCCCCCCCCHH",
            "HCCCCCCCCCCCCCH",
            "HCCCCCCCCCCCCCH",
            "HCCCCCCCCCCCCCH",
            "HHCCCCCCCCCCCHH",
            " HHCCCCCCCCCHH ",
            "  HHHHHHHHHHH  "
        }
    };
    // spotless:on

    private static final IStructureDefinition<MegaLatex> STRUCTURE = StructureDefinition.<MegaLatex>builder()
        .addShape(MAIN, transpose(SHAPE))
        .addElement('C', Casings.ChemicallyInertMachineCasing.asElement())
        .addElement('F', ofFrame(Materials.PolyvinylChloride))
        .addElement('G', chainAllGlasses())
        .addElement(
            'P',
            GTStructureChannels.ITEM_PIPE_CASING.use(
                ofBlocksTiered(
                    (block, meta) -> block == GregTechAPI.sBlockCasings11 && meta >= 0 && meta < 8 ? meta + 1 : null,
                    List.of(
                        Pair.of(GregTechAPI.sBlockCasings11, 0),
                        Pair.of(GregTechAPI.sBlockCasings11, 1),
                        Pair.of(GregTechAPI.sBlockCasings11, 2),
                        Pair.of(GregTechAPI.sBlockCasings11, 3),
                        Pair.of(GregTechAPI.sBlockCasings11, 4),
                        Pair.of(GregTechAPI.sBlockCasings11, 5),
                        Pair.of(GregTechAPI.sBlockCasings11, 6),
                        Pair.of(GregTechAPI.sBlockCasings11, 7)),
                    0,
                    (machine, tier) -> machine.pipeTier = tier,
                    machine -> machine.pipeTier)))
        .addElement(
            'H',
            buildHatchAdder(MegaLatex.class)
                .atLeast(InputBus, InputHatch, OutputBus, Maintenance, Energy.or(ExoticEnergy))
                .casingIndex(CASING_TEXTURE)
                .hint(1)
                .buildAndChain(
                    onElementPass(machine -> machine.portCasings++, Casings.ChemicallyInertMachineCasing.asElement())))
        .build();

    private int pipeTier;
    private int portCasings;
    private boolean singularityAtStructureCheck;

    public MegaLatex(int id, String name, String regionalName) {
        super(id, name, regionalName);
    }

    private MegaLatex(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new MegaLatex(mName);
    }

    @Override
    public IStructureDefinition<MegaLatex> getStructureDefinition() {
        return STRUCTURE;
    }

    @Override
    public void construct(ItemStack stack, boolean hintsOnly) {
        buildPiece(MAIN, stack, hintsOnly, HORIZONTAL_OFFSET, VERTICAL_OFFSET, DEPTH_OFFSET);
    }

    @Override
    public int survivalConstruct(ItemStack stack, int budget, ISurvivalBuildEnvironment environment) {
        if (mMachine) return -1;
        return survivalBuildPiece(
            MAIN,
            stack,
            HORIZONTAL_OFFSET,
            VERTICAL_OFFSET,
            DEPTH_OFFSET,
            budget,
            environment,
            false,
            true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity tile, ItemStack stack, List<StructureError> errors) {
        singularityAtStructureCheck = hasRubberSingularity();
        pipeTier = 0;
        portCasings = 0;
        clearHatches();
        if (!checkPiece(MAIN, HORIZONTAL_OFFSET, VERTICAL_OFFSET, DEPTH_OFFSET, errors)) return;
        checkCasingMin(errors, portCasings, MIN_PORT_CASINGS);
        checkOneMaintenanceHatch(errors);
        checkHasAnyEnergy(errors);
        checkHasInputBus(errors);
        checkHasInputHatch(errors);
        checkHasOutputBus(errors);
        if (!singularityAtStructureCheck && mExoticEnergyHatches.stream()
            .anyMatch(MTEHatchEnergyTunnel.class::isInstance)) {
            errors.add(StructureErrors.of("betterexperience.machine.mega_latex.laser_requires_singularity"));
        }
    }

    @Override
    public void onPostTick(IGregTechTileEntity tile, long tick) {
        if (tile.isServerSide() && getmStartUpCheck() < 0 && singularityAtStructureCheck != hasRubberSingularity()) {
            checkStructure(true, tile);
        }
        super.onPostTick(tile, tick);
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return LatexRecipes.RECIPES;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic() {

            @Override
            public boolean tryCachePossibleRecipesFromPattern(IDualInputInventoryWithPattern inventory) {
                // A shared circuit can change without changing the pattern. Run the normal recipe lookup on live
                // inputs.
                return true;
            }
        }.setMaxParallelSupplier(this::getTrueParallel)
            .setEuModifierSupplier(this::getEUtDiscount)
            .setSpeedBonusSupplier(this::getDurationModifier);
    }

    @Override
    public boolean getPerfectOC() {
        return true;
    }

    private boolean hasRubberSingularity() {
        ItemStack slot = getControllerSlot();
        if (slot == null || !Mods.UniversalSingularities.isModLoaded()) return false;
        ItemStack upgrade = GTModHandler
            .getModItem(Mods.UniversalSingularities.ID, "universal.rubber.singularity", 1L, 5);
        return upgrade != null && slot.isItemEqual(upgrade);
    }

    @Override
    public int getMaxParallelRecipes() {
        if (pipeTier == 0) return 0;
        int parallel = BASE_PARALLEL << (pipeTier - 1);
        return hasRubberSingularity() ? SINGULARITY_PARALLEL_MULTIPLIER * parallel : parallel;
    }

    @Override
    public double getEUtDiscount() {
        return BASE_EUT - EUT_STEP * Math.max(0, pipeTier - 1);
    }

    @Override
    public double getDurationModifier() {
        return BASE_DURATION * Math.pow(DURATION_STEP, Math.max(0, pipeTier - 1));
    }

    @Override
    public boolean shouldCheckMaintenance() {
        return true;
    }

    @Override
    public boolean supportsVoidProtection() {
        return true;
    }

    @Override
    public boolean supportsBatchMode() {
        return true;
    }

    @Override
    public boolean supportsInputSeparation() {
        return true;
    }

    @Override
    public ITexture getCasingTexture() {
        return BlockIcons.getCasingTextureForId(CASING_TEXTURE);
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity tile, ForgeDirection side, ForgeDirection facing, int colorIndex,
        boolean active, boolean redstone) {
        return BlockIcons.createTextureWithCasing(
            this,
            side,
            facing,
            active,
            BlockIcons.OVERLAY_FRONT_MULTI_LATEX,
            BlockIcons.OVERLAY_FRONT_MULTI_LATEX_GLOW,
            BlockIcons.OVERLAY_FRONT_MULTI_LATEX_ACTIVE,
            BlockIcons.OVERLAY_FRONT_MULTI_LATEX_ACTIVE_GLOW);
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        String hatchPosition = StatCollector.translateToLocal("betterexperience.machine.mega_latex.hatch_position");
        return new MultiblockTooltipBuilder()
            .addMachineType(StatCollector.translateToLocal("gt.mbtt.machine_type.cable_coater"))
            .addMarkdown(
                new ResourceLocation("betterexperience", "mega-latex"),
                Map.of(
                    "baseParallel",
                    BASE_PARALLEL,
                    "baseDuration",
                    Math.round(BASE_DURATION * 100),
                    "baseEUt",
                    Math.round(BASE_EUT * 100),
                    "durationStep",
                    DURATION_STEP,
                    "eutStep",
                    EUT_STEP * 100,
                    "singularityParallel",
                    SINGULARITY_PARALLEL_MULTIPLIER))
            .beginStructureBlock(15, 15, 9, false)
            .addController(StatCollector.translateToLocal("gt.mbtt.structure.front_bottom_center"))
            .addCasing("277–291", Casings.ChemicallyInertMachineCasing.getLocalizedName(), false)
            .addCasing("216", StatCollector.translateToLocal("gt.mbtt.structure.any_tiered_glass"), false)
            .addCasing("56", OrePrefixes.frameGt.getLocalizedNameForItem(Materials.PolyvinylChloride), false)
            .addCasing("36", StatCollector.translateToLocal("GT5U.MBTT.Tiers.ItemPipe"), true)
            .addEnergyHatch("1+", hatchPosition, 1)
            .addMaintenanceHatch("1", hatchPosition, 1)
            .addInputBus("1+", hatchPosition, 1)
            .addInputHatch("1+", hatchPosition, 1)
            .addOutputBus("1+", hatchPosition, 1)
            .addSubChannel(GTStructureChannels.BOROGLASS)
            .addSubChannel(GTStructureChannels.ITEM_PIPE_CASING)
            .toolTipFinisher();
    }
}
