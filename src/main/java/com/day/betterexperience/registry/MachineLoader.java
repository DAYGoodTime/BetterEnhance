package com.day.betterexperience.registry;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.day.betterexperience.api.BGEMachineList;
import com.day.betterexperience.common.block.MaxGlass;
import com.day.betterexperience.common.machine.hatch.ConfigurableWirelessEnergyHatch;
import com.day.betterexperience.common.machine.hatch.LargeSteamHatch;
import com.day.betterexperience.common.machine.hatch.MEOutputAssembly;
import com.day.betterexperience.common.machine.multiblock.BetterTSTDSPLauncher;
import com.day.betterexperience.common.machine.multiblock.BetterTSTDSPReceiver;
import com.day.betterexperience.common.machine.multiblock.BetterTSTNetherInterface;
import com.day.betterexperience.common.machine.multiblock.BetterTSTPreciseHighEnergyPhotonicQuantumMaster;
import com.day.betterexperience.common.machine.multiblock.FixedDistillationTower;
import com.day.betterexperience.common.machine.multiblock.IndustrialBreedingFarm;
import com.day.betterexperience.common.machine.multiblock.MegaIndustrialChisel;
import com.day.betterexperience.common.machine.multiblock.MegaLatex;
import com.day.betterexperience.common.machine.multiblock.SteamIndustrialElectrolyzer;
import com.day.betterexperience.common.machine.singleblock.CellDestroyerElectrolyzer;
import com.day.betterexperience.common.machine.singleblock.CellDestroyerMixer;
import com.day.betterexperience.common.machine.singleblock.ElectricLatex;
import com.day.betterexperience.common.machine.singleblock.SteamCellDestroyerMixer;
import com.day.betterexperience.common.machine.singleblock.SteamLatexBronze;
import com.day.betterexperience.common.machine.singleblock.SteamLatexSteel;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.Mods;
import gregtech.api.enums.VoltageIndex;
import gregtech.api.util.GlassTier;

public class MachineLoader {

    private static final String[] CELL_DESTROYER_ROMAN_TIERS = { "I", "II", "III", "IV" };

    public static void register() {
        if (Loader.isModLoaded("TwistSpaceTechnology")) {
            registerTSTMachines();
        }
        // SteamIndustrialElectrolyzer
        BGEMachineList.SteamIndustrialElectrolyzer.set(
            new SteamIndustrialElectrolyzer(
                BGEMachineId.STEAM_INDUSTRIAL_ELECTROLYZER.getId(),
                "betterexperience.steam_industrial_electrolyzer",
                StatCollector.translateToLocal("betterexperience.machine.steam_industrial_electrolyzer.name"))
                    .getStackForm(1));
        // Latex
        BGEMachineList.LatexBronze.set(
            new SteamLatexBronze(
                BGEMachineId.LATEX_BRONZE.getId(),
                "betterexperience.latex.bronze",
                StatCollector.translateToLocal("betterexperience.machine.latex.bronze.name")).getStackForm(1));
        BGEMachineList.LatexSteel.set(
            new SteamLatexSteel(
                BGEMachineId.LATEX_STEEL.getId(),
                "betterexperience.latex.steel",
                StatCollector.translateToLocal("betterexperience.machine.latex.steel.name")).getStackForm(1));
        registerElectricLatex(BGEMachineList.LatexLV, BGEMachineId.LATEX_LV, VoltageIndex.LV);
        registerElectricLatex(BGEMachineList.LatexMV, BGEMachineId.LATEX_MV, VoltageIndex.MV);
        registerElectricLatex(BGEMachineList.LatexHV, BGEMachineId.LATEX_HV, VoltageIndex.HV);
        registerElectricLatex(BGEMachineList.LatexEV, BGEMachineId.LATEX_EV, VoltageIndex.EV);
        registerElectricLatex(BGEMachineList.LatexIV, BGEMachineId.LATEX_IV, VoltageIndex.IV);
        registerElectricLatex(BGEMachineList.LatexLuV, BGEMachineId.LATEX_LUV, VoltageIndex.LuV);
        registerElectricLatex(BGEMachineList.LatexZPM, BGEMachineId.LATEX_ZPM, VoltageIndex.ZPM);
        registerElectricLatex(BGEMachineList.LatexUV, BGEMachineId.LATEX_UV, VoltageIndex.UV);
        registerElectricLatex(BGEMachineList.LatexUHV, BGEMachineId.LATEX_UHV, VoltageIndex.UHV);
        registerElectricLatex(BGEMachineList.LatexUEV, BGEMachineId.LATEX_UEV, VoltageIndex.UEV);
        // Electrolyzers
        registerCellDestroyerElectrolyzer(
            BGEMachineList.CellDestroyerElectrolyzerLV,
            BGEMachineId.CELL_DESTROYER_ELECTROLYZER_LV,
            VoltageIndex.LV);
        registerCellDestroyerElectrolyzer(
            BGEMachineList.CellDestroyerElectrolyzerMV,
            BGEMachineId.CELL_DESTROYER_ELECTROLYZER_MV,
            VoltageIndex.MV);
        registerCellDestroyerElectrolyzer(
            BGEMachineList.CellDestroyerElectrolyzerHV,
            BGEMachineId.CELL_DESTROYER_ELECTROLYZER_HV,
            VoltageIndex.HV);
        registerCellDestroyerElectrolyzer(
            BGEMachineList.CellDestroyerElectrolyzerEV,
            BGEMachineId.CELL_DESTROYER_ELECTROLYZER_EV,
            VoltageIndex.EV);
        // MeOutputHatch
        BGEMachineList.MEOutputAssembly.set(
            new MEOutputAssembly(
                BGEMachineId.ME_OUTPUT_ASSEMBLY.getId(),
                "betterexperience.me_output_assembly",
                StatCollector.translateToLocal("betterexperience.machine.me_output_assembly.name")).getStackForm(1));
        // Mixer
        BGEMachineList.CellDestroyerMixerBronze.set(
            new SteamCellDestroyerMixer(
                BGEMachineId.CELL_DESTROYER_MIXER_BRONZE.getId(),
                "betterexperience.cell_destroyer_mixer.bronze",
                StatCollector.translateToLocal("betterexperience.machine.cell_destroyer_mixer.bronze.name"),
                false).getStackForm(1));
        BGEMachineList.CellDestroyerMixerSteel.set(
            new SteamCellDestroyerMixer(
                BGEMachineId.CELL_DESTROYER_MIXER_STEEL.getId(),
                "betterexperience.cell_destroyer_mixer.steel",
                StatCollector.translateToLocal("betterexperience.machine.cell_destroyer_mixer.steel.name"),
                true).getStackForm(1));
        registerCellDestroyerMixer(
            BGEMachineList.CellDestroyerMixerLV,
            BGEMachineId.CELL_DESTROYER_MIXER_LV,
            VoltageIndex.LV);
        registerCellDestroyerMixer(
            BGEMachineList.CellDestroyerMixerMV,
            BGEMachineId.CELL_DESTROYER_MIXER_MV,
            VoltageIndex.MV);
        registerCellDestroyerMixer(
            BGEMachineList.CellDestroyerMixerHV,
            BGEMachineId.CELL_DESTROYER_MIXER_HV,
            VoltageIndex.HV);
        registerCellDestroyerMixer(
            BGEMachineList.CellDestroyerMixerEV,
            BGEMachineId.CELL_DESTROYER_MIXER_EV,
            VoltageIndex.EV);
        // LargeSteamHatch
        BGEMachineList.LargeSteamHatch.set(
            new LargeSteamHatch(
                BGEMachineId.LARGE_STEAM_HATCH.getId(),
                "betterexperience.large_steam_hatch",
                StatCollector.translateToLocal("betterexperience.machine.large_steam_hatch.name")).getStackForm(1));
        // FixedDistillationTower
        BGEMachineList.FixedDistillationTower.set(
            new FixedDistillationTower(
                BGEMachineId.FIXED_DISTILLATION_TOWER.getId(),
                "betterexperience.fixed_distillation_tower",
                StatCollector.translateToLocal("betterexperience.machine.fixed_distillation_tower.name"))
                    .getStackForm(1));
        // ConfigurableWirelessEnergyHatch
        BGEMachineList.ConfigurableWirelessEnergyHatch.set(
            new ConfigurableWirelessEnergyHatch(
                BGEMachineId.CONFIGURABLE_WIRELESS_ENERGY_HATCH.getId(),
                "betterexperience.configurable_wireless_energy_hatch",
                StatCollector.translateToLocal("betterexperience.machine.configurable_wireless_energy_hatch.name"))
                    .getStackForm(1));
        // MegaLatex
        BGEMachineList.MegaLatex.set(
            new MegaLatex(
                BGEMachineId.MEGA_LATEX.getId(),
                "betterexperience.mega_latex",
                StatCollector.translateToLocal("betterexperience.machine.mega_latex.name")).getStackForm(1));
        // Max Tier Glass
        MaxGlass glass = new MaxGlass();
        GameRegistry.registerBlock(glass, "max_glass");
        GlassTier.addCustomGlass(glass, 0, VoltageIndex.MAX, 3);
        BGEMachineList.MaxGlass.set(new ItemStack(glass));
        // Mega Chisel Machine
        if (Mods.Chisel.isModLoaded()) {
            BGEMachineList.MegaIndustrialChisel.set(
                new MegaIndustrialChisel(
                    BGEMachineId.MEGA_INDUSTRIAL_CHISEL.getId(),
                    "betterexperience.mega_industrial_chisel",
                    StatCollector.translateToLocal("betterexperience.machine.mega_industrial_chisel.name"))
                        .getStackForm(1));
        }
        if (Loader.isModLoaded("cropsnh")) {
            registerCropsNHMachines();
        }
    }

    private static void registerElectricLatex(BGEMachineList item, BGEMachineId machineId, int tier) {
        item.set(
            new ElectricLatex(
                machineId.getId(),
                "betterexperience.latex." + GTValues.VN[tier],
                StatCollector.translateToLocal("betterexperience.machine.latex.electric." + tier + ".name"),
                tier).getStackForm(1));
    }

    private static void registerCellDestroyerElectrolyzer(BGEMachineList item, BGEMachineId machineId, int tier) {
        item.set(
            new CellDestroyerElectrolyzer(
                machineId.getId(),
                "betterexperience.cell_destroyer_electrolyzer." + GTValues.VN[tier],
                StatCollector.translateToLocal("betterexperience.machine.cell_destroyer_electrolyzer.name") + " "
                    + CELL_DESTROYER_ROMAN_TIERS[tier - 1],
                tier).getStackForm(1));
    }

    private static void registerCellDestroyerMixer(BGEMachineList item, BGEMachineId machineId, int tier) {
        item.set(
            new CellDestroyerMixer(
                machineId.getId(),
                "betterexperience.cell_destroyer_mixer." + GTValues.VN[tier],
                StatCollector.translateToLocal("betterexperience.machine.cell_destroyer_mixer.name") + " "
                    + CELL_DESTROYER_ROMAN_TIERS[tier - 1],
                tier).getStackForm(1));
    }

    @Optional.Method(modid = "cropsnh")
    private static void registerCropsNHMachines() {
        BGEMachineList.IndustrialBreedingFarm.set(
            new IndustrialBreedingFarm(
                BGEMachineId.INDUSTRIAL_BREEDING_FARM.getId(),
                "betterexperience.industrial_breeding_farm",
                StatCollector.translateToLocal("betterexperience.machine.industrial_breeding_farm.name"))
                    .getStackForm(1));
    }

    public static void registerGlassLangKey() {
        List<String> tierLangKeys = GlassTier.getTierLangKeys();
        if (tierLangKeys.size() == VoltageIndex.MAX) {
            tierLangKeys.add("betterexperience.block.max_glass.structure");
        }
    }

    @Optional.Method(modid = "TwistSpaceTechnology")
    private static void registerTSTMachines() {
        BGEMachineList.BetterTSTNetherInterface.set(
            new BetterTSTNetherInterface(
                BGEMachineId.BETTER_TST_NETHER_INTERFACE.getId(),
                "betterexperience.nether_interface",
                StatCollector.translateToLocal("betterexperience.machine.nether_interface.name")).getStackForm(1));
        BGEMachineList.BetterTSTPreciseHighEnergyPhotonicQuantumMaster.set(
            new BetterTSTPreciseHighEnergyPhotonicQuantumMaster(
                BGEMachineId.BETTER_TST_PRECISE_HIGH_ENERGY_PHOTONIC_QUANTUM_MASTER.getId(),
                "betterexperience.photonic_quantum_master",
                StatCollector.translateToLocal("betterexperience.machine.photonic_quantum_master.name"))
                    .getStackForm(1));
        BGEMachineList.BetterTSTDSPLauncher.set(
            new BetterTSTDSPLauncher(
                BGEMachineId.BETTER_TST_DSP_LAUNCHER.getId(),
                "betterexperience.dsp_launcher",
                StatCollector.translateToLocal("betterexperience.machine.dsp_launcher.name")).getStackForm(1));
        BGEMachineList.BetterTSTDSPReceiver.set(
            new BetterTSTDSPReceiver(
                BGEMachineId.BETTER_TST_DSP_RECEIVER.getId(),
                "betterexperience.dsp_receiver",
                StatCollector.translateToLocal("betterexperience.machine.dsp_receiver.name")).getStackForm(1));
    }
}
