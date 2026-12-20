package com.day.betterexperience.common.machine.multiblock;

import static com.gtnewhorizon.structurelib.structure.StructureUtility.isAir;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlockAnyMeta;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofChain;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static gregtech.api.util.GTStructureUtility.ofAnyWater;
import static gregtech.api.util.GTUtility.validMTEList;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.modularui.utils.item.ItemStackHandler;
import com.day.betterexperience.client.gui.IndustrialBreedingFarmGui;
import com.day.betterexperience.common.machine.multiblock.base.BGTEMultiblockBase;
import com.gtnewhorizon.cropsnh.api.CropsNHItemList;
import com.gtnewhorizon.cropsnh.api.IGrowthRequirement;
import com.gtnewhorizon.cropsnh.api.ISeedData;
import com.gtnewhorizon.cropsnh.farming.requirements.SubSoilRequirement;
import com.gtnewhorizon.cropsnh.init.CropsNHBlocks;
import com.gtnewhorizon.cropsnh.init.CropsNHFluids;
import com.gtnewhorizon.cropsnh.utility.CropsNHUtils;
import com.gtnewhorizon.structurelib.alignment.IAlignmentLimits;
import com.gtnewhorizon.structurelib.structure.AutoPlaceEnvironment;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.IStructureElement;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;
import com.gtnewhorizon.structurelib.structure.StructureUtility;

import gregtech.api.enums.Materials;
import gregtech.api.enums.Textures.BlockIcons;
import gregtech.api.interfaces.INEIPreviewModifier;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.ICasingTextureProvider;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatchInputBus;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTStructureUtility;
import gregtech.api.util.GTStructureUtility.ProxyStructureElement;
import gregtech.api.util.GTUtility;
import gregtech.api.util.ItemEjectionHelper;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.misc.GTStructureChannels;
import gregtech.common.tileentities.machines.MTEHatchInputBusME;
import gregtech.common.tileentities.machines.RecipeCheckReason;

@IMetaTileEntity.SkipGenerateDescription
public class IndustrialBreedingFarm extends BGTEMultiblockBase<IndustrialBreedingFarm>
    implements ICasingTextureProvider, INEIPreviewModifier {

    public static final String LANG = "betterexperience.machine.industrial_breeding_farm.";
    public static final int SEED_SLOT = 0;
    public static final int SUBSTRATE_SLOT = 1;
    public static final int SPADE_SLOT = 2;
    public static final int CAPACITY = 1024;

    private static final String MAIN = "main";
    private static final String INVENTORY_TAG = "breedingInventory";
    private static final int OFFSET_X = 4;
    private static final int OFFSET_Y = 4;
    private static final int OFFSET_Z = 0;
    private static final int HATCH_HINT = 1;
    private static final int CASING_TEXTURE = GTUtility.getCasingTextureIndex(CropsNHBlocks.blockCasings1, 0);
    private static final int CYCLE_SECONDS = 5;
    private static final int POWER_PER_SEED = 8;
    private static final int WATER_PER_SEED = 1000;
    private static final int FERTILIZER_PER_SEED = 1;
    private static final int FERTILIZER_THRESHOLD = 64;
    private static final int ENRICHED_FERTILIZER_THRESHOLD = 512;
    private static final int RESISTANCE_PER_SEED = 10;
    private static final int GLASS_CHANCE_PER_TIER = 5;
    private static final int GLASS_UNSET = -1;
    private static final int MODE_INPUT = 0;
    private static final int MODE_WORK = 1;
    private static final int MODE_OUTPUT = 2;
    private static final int TRANSFER_TICKS = 5;

    // Horizontal layers from the top down, with each layer's rows ordered front to back.
    // spotless:off
    private static final String[][] SHAPE = {
        {
            " CCC CCC ", " GGG GGG ", " GGG GGG ", " CCC CCC ", " GGG GGG ", " GGG GGG ", " CCC CCC "
        },
        {
            "CGGGCGGGC", "G-L-G-L-G", "G-L-G-L-G", "C---C---C", "G-L-G-L-G", "G-L-G-L-G", "CGGGCGGGC"
        },
        {
            "CGGGCGGGC", "G---G---G", "G---G---G", "C---C---C", "G---G---G", "G---G---G", "CGGGCGGGC"
        },
        {
            "CGGGCGGGC", "G---G---G", "G---G---G", "C---C---C", "G---G---G", "G---G---G", "CGGGCGGGC"
        },
        {
            "CHHH~HHHC", "CFFFWFFFC", "HFFFWFFFH", "CFFFWFFFC", "HFFFWFFFH", "CFFFWFFFC", "CHHHCHHHC"
        }
    };
    // spotless:on

    private static final String[][] STRUCTURE_SHAPE = transpose(SHAPE);
    private static final IStructureDefinition<IndustrialBreedingFarm> STRUCTURE = StructureDefinition
        .<IndustrialBreedingFarm>builder()
        .addShape(MAIN, STRUCTURE_SHAPE)
        .addElement('C', ofBlock(CropsNHBlocks.blockCasings1, 0))
        .addElement(
            'H',
            buildHatchAdder(IndustrialBreedingFarm.class).atLeast(InputHatch, OutputBus, Energy, Maintenance, InputBus)
                .casingIndex(CASING_TEXTURE)
                .hint(HATCH_HINT)
                .buildAndChain(CropsNHBlocks.blockCasings1, 0))
        .addElement(
            'G',
            GTStructureUtility.<IndustrialBreedingFarm>chainAllGlasses(
                GLASS_UNSET,
                (farm, tier) -> farm.glassTier = tier,
                farm -> farm.glassTier))
        .addElement('L', ofBlock(Blocks.glowstone, 0))
        .addElement('F', farmland())
        .addElement('W', waterSource())
        .build();

    private int glassTier = GLASS_UNSET;
    private boolean buildingPreview;

    private final ItemStackHandler breedingInventory = new ItemStackHandler(3) {

        @Override
        public int getSlotLimit(int slot) {
            return slot == SPADE_SLOT ? 1 : CAPACITY;
        }

        @Override
        protected int getStackLimit(int slot, ItemStack stack) {
            return stack == null ? 0 : getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (stack == null || !canEditBreedingInventory()) return false;
            ItemStack existing = getStackInSlot(slot);
            // MUI can swap a slot straight onto the cursor; do not swap out an oversized stack.
            if (existing != null && existing.stackSize > existing.getMaxStackSize()
                && !GTUtility.areStacksEqual(existing, stack, false)) return false;
            return switch (slot) {
                case SEED_SLOT -> getBreedableSeed(stack) != null;
                case SUBSTRATE_SLOT -> stack.getItem() instanceof ItemBlock;
                case SPADE_SLOT -> isReinforcedSpade(stack);
                default -> false;
            };
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return canEditBreedingInventory() ? super.extractItem(slot, amount, simulate) : null;
        }

        @Override
        protected void onContentsChanged(int slot) {
            IGregTechTileEntity tile = getBaseMetaTileEntity();
            if (tile != null && tile.isServerSide()) {
                markDirty();
                scheduleRecipeCheck(RecipeCheckReason.IMMEDIATE);
            }
        }
    };

    public IndustrialBreedingFarm(int id, String name, String regional) {
        super(id, name, regional);
        machineMode = MODE_WORK;
    }

    private IndustrialBreedingFarm(String name) {
        super(name);
        machineMode = MODE_WORK;
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new IndustrialBreedingFarm(mName);
    }

    @Override
    public IStructureDefinition<IndustrialBreedingFarm> getStructureDefinition() {
        return STRUCTURE;
    }

    @Override
    protected IAlignmentLimits getInitialAlignmentLimits() {
        return (direction, rotation, flip) -> direction.offsetY == 0 && rotation.isNotRotated()
            && !flip.isVerticallyFliped();
    }

    @Override
    public void checkMachine(IGregTechTileEntity tile, ItemStack stack, List<StructureError> errors) {
        glassTier = GLASS_UNSET;
        if (!checkPiece(MAIN, OFFSET_X, OFFSET_Y, OFFSET_Z, errors)) return;
        checkHasAnyEnergy(errors);
        checkOneMaintenanceHatch(errors);
        checkHasInputHatch(errors);
        checkHasOutputBus(errors);
    }

    @Override
    protected void onStructureCheckFinished(IGregTechTileEntity tile) {
        super.onStructureCheckFinished(tile);
        if (mMachine) fillWater(tile);
    }

    @Override
    public void onPreviewConstruct(@NotNull ItemStack trigger) {
        buildingPreview = true;
    }

    @Override
    public void onPreviewStructureComplete(@NotNull ItemStack trigger) {
        buildingPreview = false;
        fillWater(getBaseMetaTileEntity());
    }

    private void fillWater(IGregTechTileEntity tile) {
        GTStructureUtility
            .fillStructureWithWater(tile, getExtendedFacing(), STRUCTURE_SHAPE, OFFSET_X, OFFSET_Y, OFFSET_Z, 'W');
    }

    @Override
    public void construct(ItemStack stack, boolean hintsOnly) {
        buildPiece(MAIN, stack, hintsOnly, OFFSET_X, OFFSET_Y, OFFSET_Z);
    }

    @Override
    public int survivalConstruct(ItemStack stack, int budget, ISurvivalBuildEnvironment env) {
        // NEI uses the survival walker in a dummy world. Count hatches as it places them.
        if (buildingPreview) return survivalBuildPiece(MAIN, stack, OFFSET_X, OFFSET_Y, OFFSET_Z, budget, env, true);
        return mMachine ? -1 : survivalBuildPiece(MAIN, stack, OFFSET_X, OFFSET_Y, OFFSET_Z, budget, env, false, true);
    }

    private static IStructureElement<IndustrialBreedingFarm> farmland() {
        return new ProxyStructureElement<>(ofBlockAnyMeta(Blocks.farmland)) {

            @Override
            public BlocksToPlace getBlocksToPlace(IndustrialBreedingFarm farm, World world, int x, int y, int z,
                ItemStack trigger, AutoPlaceEnvironment env) {
                return BlocksToPlace.create(Blocks.dirt, 0);
            }

            @Override
            public PlaceResult survivalPlaceBlock(IndustrialBreedingFarm farm, World world, int x, int y, int z,
                ItemStack trigger, AutoPlaceEnvironment env) {
                if (check(farm, world, x, y, z) || world.getBlock(x, y, z) == Blocks.dirt) {
                    return PlaceResult.SKIP;
                }
                PlaceResult result = StructureUtility
                    .survivalPlaceBlock(Blocks.dirt, 0, world, x, y, z, env.getSource(), env.getActor());
                return result == PlaceResult.REJECT ? PlaceResult.SKIP : result;
            }
        };
    }

    private static IStructureElement<IndustrialBreedingFarm> waterSource() {
        // Leave water to the controller so survival building never needs a water item.
        return new ProxyStructureElement<>(ofChain(ofAnyWater(true), isAir())) {

            @Override
            public PlaceResult survivalPlaceBlock(IndustrialBreedingFarm farm, World world, int x, int y, int z,
                ItemStack trigger, AutoPlaceEnvironment env) {
                return PlaceResult.SKIP;
            }
        };
    }

    @Override
    public ITexture getCasingTexture() {
        return BlockIcons.getCasingTextureForId(CASING_TEXTURE);
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity tile, ForgeDirection side, ForgeDirection facing, int colorIndex,
        boolean active, boolean redstoneLevel) {
        return BlockIcons.createTextureWithCasing(
            this,
            side,
            facing,
            active,
            BlockIcons.OVERLAY_FRONT_ASSEMBLY_LINE,
            BlockIcons.OVERLAY_FRONT_ASSEMBLY_LINE_GLOW,
            BlockIcons.OVERLAY_FRONT_ASSEMBLY_LINE_ACTIVE,
            BlockIcons.OVERLAY_FRONT_ASSEMBLY_LINE_ACTIVE_GLOW);
    }

    @Override
    public boolean supportsVoidProtection() {
        return true;
    }

    @Override
    public @NotNull CheckRecipeResult checkProcessing() {
        return switch (machineMode) {
            case MODE_INPUT -> loadFromInputBusses();
            case MODE_OUTPUT -> unloadToOutputBusses();
            default -> breedSeeds();
        };
    }

    private CheckRecipeResult loadFromInputBusses() {
        List<ItemStack> inputs = new ArrayList<>();
        for (MTEHatchInputBus bus : validMTEList(mInputBusses)) {
            // Stocking buses expose recipe snapshots, not inventory to move into controller slots.
            if (bus instanceof MTEHatchInputBusME) continue;
            IGregTechTileEntity tile = bus.getBaseMetaTileEntity();
            for (int slot = 0; slot < tile.getSizeInventory(); slot++) {
                if (!bus.isValidSlot(slot)) continue;
                ItemStack stack = tile.getStackInSlot(slot);
                if (stack != null && stack.stackSize > 0) inputs.add(stack);
            }
        }

        boolean changed = false;
        for (ItemStack input : inputs) {
            if (getBreedableSeed(input) != null) changed |= loadStack(SEED_SLOT, input, CAPACITY);
        }
        ItemStack seed = breedingInventory.getStackInSlot(SEED_SLOT);
        ISeedData data = getBreedableSeed(seed);
        if (data != null) {
            for (ItemStack input : inputs) {
                if (input.stackSize > 0 && input.getItem() instanceof ItemBlock && isMatchingSubstrate(data, input)) {
                    changed |= loadStack(SUBSTRATE_SLOT, input, seed.stackSize);
                }
            }
        }
        if (!changed) return CheckRecipeResultRegistry.NO_RECIPE;
        updateSlots();
        return finishTransfer();
    }

    private boolean loadStack(int slot, ItemStack input, int limit) {
        ItemStack stored = breedingInventory.getStackInSlot(slot);
        if (stored != null && !GTUtility.areStacksEqual(stored, input, false)) return false;
        int storedCount = stored == null ? 0 : stored.stackSize;
        int moved = Math.min(input.stackSize, limit - storedCount);
        if (moved <= 0) return false;
        ItemStack replacement = input.copy();
        replacement.stackSize = storedCount + moved;
        input.stackSize -= moved;
        breedingInventory.setStackInSlot(slot, replacement);
        return true;
    }

    private static boolean isMatchingSubstrate(ISeedData data, ItemStack stack) {
        boolean required = false;
        for (IGrowthRequirement requirement : data.getCrop()
            .getGrowthRequirements()) {
            if (requirement instanceof SubSoilRequirement soil) {
                if (!soil.isValidSubSoil(stack)) return false;
                required = true;
            }
        }
        return required;
    }

    private CheckRecipeResult unloadToOutputBusses() {
        ItemStack seeds = breedingInventory.getStackInSlot(SEED_SLOT);
        ItemStack substrate = breedingInventory.getStackInSlot(SUBSTRATE_SLOT);
        if (seeds == null && substrate == null) return CheckRecipeResultRegistry.NO_RECIPE;

        // Stored seeds and substrates are player inventory, so never void them.
        ItemEjectionHelper ejection = new ItemEjectionHelper(getOutputBusses(), true);
        ItemStack remainingSeeds = seeds == null ? null : seeds.copy();
        ItemStack remainingSubstrate = substrate == null ? null : substrate.copy();
        int movedSeeds = remainingSeeds == null ? 0 : ejection.ejectStack(remainingSeeds);
        int movedSubstrate = remainingSubstrate == null ? 0 : ejection.ejectStack(remainingSubstrate);
        if (movedSeeds == 0 && movedSubstrate == 0) return CheckRecipeResultRegistry.ITEM_OUTPUT_FULL;

        ejection.commit();
        if (movedSeeds > 0) {
            breedingInventory.setStackInSlot(SEED_SLOT, remainingSeeds.stackSize == 0 ? null : remainingSeeds);
        }
        if (movedSubstrate > 0) {
            breedingInventory
                .setStackInSlot(SUBSTRATE_SLOT, remainingSubstrate.stackSize == 0 ? null : remainingSubstrate);
        }
        return finishTransfer();
    }

    private CheckRecipeResult finishTransfer() {
        lEUt = 0;
        mMaxProgresstime = TRANSFER_TICKS;
        mEfficiencyIncrease = 10000;
        return CheckRecipeResultRegistry.SUCCESSFUL;
    }

    private CheckRecipeResult breedSeeds() {
        ItemStack seed = breedingInventory.getStackInSlot(SEED_SLOT);
        if (seed == null || seed.stackSize <= 0) return CheckRecipeResultRegistry.NO_RECIPE;
        ISeedData data = getBreedableSeed(seed);
        if (data == null) return SimpleCheckRecipeResult.ofFailure(LANG + "invalid_seed");
        if (!isReinforcedSpade(breedingInventory.getStackInSlot(SPADE_SLOT))) {
            return SimpleCheckRecipeResult.ofFailure(LANG + "missing_spade");
        }
        ItemStack substrate = breedingInventory.getStackInSlot(SUBSTRATE_SLOT);
        int seedCount = seed.stackSize;
        for (IGrowthRequirement requirement : data.getCrop()
            .getGrowthRequirements()) {
            if (requirement instanceof SubSoilRequirement soil
                && (substrate == null || substrate.stackSize < seedCount || !soil.isValidSubSoil(substrate))) {
                return SimpleCheckRecipeResult.ofFailure(LANG + "missing_substrate");
            }
        }
        long power = (long) POWER_PER_SEED * seedCount;
        if (getMaxInputEu() < power) return CheckRecipeResultRegistry.insufficientPower(power);

        FluidStack water = Materials.Water.getFluid((long) WATER_PER_SEED * seedCount);
        if (!depleteInput(water, true)) return SimpleCheckRecipeResult.ofFailure(LANG + "missing_water");
        FluidStack fertilizer = null;
        if (seedCount > ENRICHED_FERTILIZER_THRESHOLD) {
            fertilizer = new FluidStack(CropsNHFluids.enrichedFertilizer, FERTILIZER_PER_SEED * seedCount);
            if (!depleteInput(fertilizer, true)) {
                return SimpleCheckRecipeResult.ofFailure(LANG + "missing_enriched_fertilizer");
            }
        } else if (seedCount > FERTILIZER_THRESHOLD) {
            fertilizer = new FluidStack(CropsNHFluids.fertilizer, FERTILIZER_PER_SEED * seedCount);
            if (!depleteInput(fertilizer, true)) {
                return SimpleCheckRecipeResult.ofFailure(LANG + "missing_fertilizer");
            }
        }

        int resistance = data.getStats()
            .getResistance();
        int guaranteed = resistance / RESISTANCE_PER_SEED;
        int extraSeedChance = Math.min(
            100,
            (resistance % RESISTANCE_PER_SEED) * (100 / RESISTANCE_PER_SEED) + glassTier * GLASS_CHANCE_PER_TIER);
        ItemStack output = seed.copy();
        // Reserve space for the maximum roll, so blocked output cannot bias the yield.
        output.stackSize = seedCount * (guaranteed + (extraSeedChance > 0 ? 1 : 0));
        if (output.stackSize > 0 && !canOutputAll(new ItemStack[] { output })) {
            return CheckRecipeResultRegistry.ITEM_OUTPUT_FULL;
        }

        depleteInput(water);
        if (fertilizer != null) depleteInput(fertilizer);

        output.stackSize = seedCount * guaranteed;
        if (extraSeedChance > 0) {
            Random random = getBaseMetaTileEntity().getWorld().rand;
            for (int i = 0; i < seedCount; i++) {
                if (random.nextInt(100) < extraSeedChance) output.stackSize++;
            }
        }
        mOutputItems = output.stackSize > 0 ? new ItemStack[] { output } : null;
        lEUt = -power;
        mMaxProgresstime = CYCLE_SECONDS * 20;
        mEfficiency = 10000;
        mEfficiencyIncrease = 10000;
        return CheckRecipeResultRegistry.SUCCESSFUL;
    }

    private static ISeedData getBreedableSeed(ItemStack seed) {
        ISeedData data = CropsNHUtils.getSeedData(seed, false, true);
        return data != null && data.getCrop()
            .getCrossingThreshold() >= 0 ? data : null;
    }

    @Override
    public boolean supportsMachineModeSwitch() {
        return true;
    }

    @Override
    public int nextMachineMode() {
        return (machineMode + 1) % 3;
    }

    @Override
    public void setMachineMode(int mode) {
        super.setMachineMode(mode >= MODE_INPUT && mode <= MODE_OUTPUT ? mode : MODE_WORK);
        markDirty();
    }

    @Override
    public String getMachineModeKey() {
        return LANG + switch (machineMode) {
            case MODE_INPUT -> "mode.input";
            case MODE_OUTPUT -> "mode.output";
            default -> "mode.work";
        };
    }

    private static boolean isReinforcedSpade(ItemStack stack) {
        return stack != null && stack.getItem() == CropsNHItemList.reinforcedSpade.getItem();
    }

    public ItemStackHandler getBreedingInventory() {
        return breedingInventory;
    }

    public boolean canEditBreedingInventory() {
        return mMaxProgresstime == 0;
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        super.saveNBTData(nbt);
        nbt.setTag(INVENTORY_TAG, breedingInventory.serializeNBT());
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        if (machineMode < MODE_INPUT || machineMode > MODE_OUTPUT) machineMode = MODE_WORK;
        breedingInventory.deserializeNBT(nbt.getCompoundTag(INVENTORY_TAG));
    }

    @Override
    public void onRemoval() {
        IGregTechTileEntity tile = getBaseMetaTileEntity();
        if (tile != null && tile.isServerSide()) {
            for (int slot = 0; slot < breedingInventory.getSlots(); slot++) {
                ItemStack stored = breedingInventory.getStackInSlot(slot);
                if (stored == null) continue;
                breedingInventory.setStackInSlot(slot, null);
                while (stored.stackSize > 0) {
                    ItemStack drop = stored.splitStack(Math.min(stored.stackSize, stored.getMaxStackSize()));
                    tile.getWorld()
                        .spawnEntityInWorld(
                            new EntityItem(
                                tile.getWorld(),
                                tile.getXCoord() + 0.5,
                                tile.getYCoord() + 0.5,
                                tile.getZCoord() + 0.5,
                                drop));
                }
            }
        }
        super.onRemoval();
    }

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new IndustrialBreedingFarmGui(this).withMachineModeIcons(
            GTGuiTextures.OVERLAY_BUTTON_ALLOW_INPUT,
            GTGuiTextures.OVERLAY_BUTTON_CYCLIC,
            GTGuiTextures.OVERLAY_BUTTON_ALLOW_OUTPUT);
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        String casing = new ItemStack(CropsNHBlocks.blockCasings1, 1, 0).getDisplayName();
        return new MultiblockTooltipBuilder().addMachineType(StatCollector.translateToLocal(LANG + "type"))
            .addMarkdown(
                new ResourceLocation("betterexperience", "industrial-breeding-farm"),
                Map.of(
                    "capacity",
                    CAPACITY,
                    "seconds",
                    CYCLE_SECONDS,
                    "powerPerSeed",
                    POWER_PER_SEED,
                    "water",
                    WATER_PER_SEED,
                    "fertilizer",
                    FERTILIZER_PER_SEED,
                    "normalThreshold",
                    FERTILIZER_THRESHOLD,
                    "enrichedThreshold",
                    ENRICHED_FERTILIZER_THRESHOLD,
                    "resistance",
                    RESISTANCE_PER_SEED,
                    "glassChance",
                    GLASS_CHANCE_PER_TIER))
            .beginStructureBlock(9, 5, 7, true)
            .addController(StatCollector.translateToLocal(LANG + "controller"))
            .addCasing("56–68", casing, false)
            .addCasing("96", StatCollector.translateToLocal("gt.mbtt.structure.any_tiered_glass"), true)
            .addCasing("8", new ItemStack(Blocks.glowstone).getDisplayName(), false)
            .addCasing("30", StatCollector.translateToLocal(LANG + "farmland"), false)
            .addCasing("5", StatCollector.translateToLocal(LANG + "water_source"), false)
            .addEnergyHatch("1+", casing, HATCH_HINT)
            .addMaintenanceHatch("1", casing, HATCH_HINT)
            .addInputHatch("1+", casing, HATCH_HINT)
            .addInputBus("0+", casing, HATCH_HINT)
            .addOutputBus("1+", casing, HATCH_HINT)
            .addSubChannel(GTStructureChannels.BOROGLASS)
            .toolTipFinisher();
    }
}
