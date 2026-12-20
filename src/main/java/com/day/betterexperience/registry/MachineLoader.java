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

    public static final int STARTER_ID = 32200;

    public static void register() {
        int id = STARTER_ID;
        if (Loader.isModLoaded("TwistSpaceTechnology")) {
            registerTSTMachines(id);
        }
        id += 4;
        // SteamIndustrialElectrolyzer
        BGEMachineList.SteamIndustrialElectrolyzer.set(
            new SteamIndustrialElectrolyzer(
                id++,
                "betterexperience.steam_industrial_electrolyzer",
                StatCollector.translateToLocal("betterexperience.machine.steam_industrial_electrolyzer.name"))
                    .getStackForm(1));
        // Latex
        BGEMachineList.LatexBronze.set(
            new SteamLatexBronze(
                id++,
                "betterexperience.latex.bronze",
                StatCollector.translateToLocal("betterexperience.machine.latex.bronze.name")).getStackForm(1));
        BGEMachineList.LatexSteel.set(
            new SteamLatexSteel(
                id++,
                "betterexperience.latex.steel",
                StatCollector.translateToLocal("betterexperience.machine.latex.steel.name")).getStackForm(1));
        BGEMachineList[] electricLatex = { BGEMachineList.LatexLV, BGEMachineList.LatexMV, BGEMachineList.LatexHV,
            BGEMachineList.LatexEV, BGEMachineList.LatexIV, BGEMachineList.LatexLuV, BGEMachineList.LatexZPM,
            BGEMachineList.LatexUV, BGEMachineList.LatexUHV, BGEMachineList.LatexUEV };
        for (int tier = 1; tier <= electricLatex.length; tier++) {
            String tierName = GTValues.VN[tier];
            electricLatex[tier - 1].set(
                new ElectricLatex(
                    id++,
                    "betterexperience.latex." + tierName,
                    StatCollector.translateToLocal("betterexperience.machine.latex.electric." + tier + ".name"),
                    tier).getStackForm(1));
        }
        // Electrolyzers
        BGEMachineList[] cellDestroyerElectrolyzers = { BGEMachineList.CellDestroyerElectrolyzerLV,
            BGEMachineList.CellDestroyerElectrolyzerMV, BGEMachineList.CellDestroyerElectrolyzerHV,
            BGEMachineList.CellDestroyerElectrolyzerEV };
        String[] cellDestroyerRomanTiers = { "I", "II", "III", "IV" };
        for (int tier = 1; tier <= cellDestroyerElectrolyzers.length; tier++) {
            String tierName = GTValues.VN[tier];
            cellDestroyerElectrolyzers[tier - 1].set(
                new CellDestroyerElectrolyzer(
                    id++,
                    "betterexperience.cell_destroyer_electrolyzer." + tierName,
                    StatCollector.translateToLocal("betterexperience.machine.cell_destroyer_electrolyzer.name") + " "
                        + cellDestroyerRomanTiers[tier - 1],
                    tier).getStackForm(1));
        }
        // MeOutputHatch
        BGEMachineList.MEOutputAssembly.set(
            new MEOutputAssembly(
                id++,
                "betterexperience.me_output_assembly",
                StatCollector.translateToLocal("betterexperience.machine.me_output_assembly.name")).getStackForm(1));
        // Mixer
        BGEMachineList.CellDestroyerMixerBronze.set(
            new SteamCellDestroyerMixer(
                id++,
                "betterexperience.cell_destroyer_mixer.bronze",
                StatCollector.translateToLocal("betterexperience.machine.cell_destroyer_mixer.bronze.name"),
                false).getStackForm(1));
        BGEMachineList.CellDestroyerMixerSteel.set(
            new SteamCellDestroyerMixer(
                id++,
                "betterexperience.cell_destroyer_mixer.steel",
                StatCollector.translateToLocal("betterexperience.machine.cell_destroyer_mixer.steel.name"),
                true).getStackForm(1));
        BGEMachineList[] mixers = { BGEMachineList.CellDestroyerMixerLV, BGEMachineList.CellDestroyerMixerMV,
            BGEMachineList.CellDestroyerMixerHV, BGEMachineList.CellDestroyerMixerEV };
        for (int tier = 1; tier <= mixers.length; tier++) {
            mixers[tier - 1].set(
                new CellDestroyerMixer(
                    id++,
                    "betterexperience.cell_destroyer_mixer." + GTValues.VN[tier],
                    StatCollector.translateToLocal("betterexperience.machine.cell_destroyer_mixer.name") + " "
                        + cellDestroyerRomanTiers[tier - 1],
                    tier).getStackForm(1));
        }
        // LargeSteamHatch
        BGEMachineList.LargeSteamHatch.set(
            new LargeSteamHatch(
                id++,
                "betterexperience.large_steam_hatch",
                StatCollector.translateToLocal("betterexperience.machine.large_steam_hatch.name")).getStackForm(1));
        BGEMachineList.FixedDistillationTower.set(
            new FixedDistillationTower(
                id++,
                "betterexperience.fixed_distillation_tower",
                StatCollector.translateToLocal("betterexperience.machine.fixed_distillation_tower.name"))
                    .getStackForm(1));
        // ConfigurableWirelessEnergyHatch
        BGEMachineList.ConfigurableWirelessEnergyHatch.set(
            new ConfigurableWirelessEnergyHatch(
                id++,
                "betterexperience.configurable_wireless_energy_hatch",
                StatCollector.translateToLocal("betterexperience.machine.configurable_wireless_energy_hatch.name"))
                    .getStackForm(1));
        BGEMachineList.MegaLatex.set(
            new MegaLatex(
                id++,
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
                    id,
                    "betterexperience.mega_industrial_chisel",
                    StatCollector.translateToLocal("betterexperience.machine.mega_industrial_chisel.name"))
                        .getStackForm(1));
        }
        id++;
        if (Loader.isModLoaded("cropsnh")) {
            registerCropsNHMachines(id);
        }
    }

    @Optional.Method(modid = "cropsnh")
    private static void registerCropsNHMachines(int id) {
        BGEMachineList.IndustrialBreedingFarm.set(
            new IndustrialBreedingFarm(
                id,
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
    private static void registerTSTMachines(int id) {
        BGEMachineList.BetterTSTNetherInterface.set(
            new BetterTSTNetherInterface(
                id++,
                "betterexperience.nether_interface",
                StatCollector.translateToLocal("betterexperience.machine.nether_interface.name")).getStackForm(1));
        BGEMachineList.BetterTSTPreciseHighEnergyPhotonicQuantumMaster.set(
            new BetterTSTPreciseHighEnergyPhotonicQuantumMaster(
                id++,
                "betterexperience.photonic_quantum_master",
                StatCollector.translateToLocal("betterexperience.machine.photonic_quantum_master.name"))
                    .getStackForm(1));
        BGEMachineList.BetterTSTDSPLauncher.set(
            new BetterTSTDSPLauncher(
                id++,
                "betterexperience.dsp_launcher",
                StatCollector.translateToLocal("betterexperience.machine.dsp_launcher.name")).getStackForm(1));
        BGEMachineList.BetterTSTDSPReceiver.set(
            new BetterTSTDSPReceiver(
                id,
                "betterexperience.dsp_receiver",
                StatCollector.translateToLocal("betterexperience.machine.dsp_receiver.name")).getStackForm(1));
    }
}
