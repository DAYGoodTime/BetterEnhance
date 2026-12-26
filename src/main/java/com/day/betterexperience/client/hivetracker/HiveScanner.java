package com.day.betterexperience.client.hivetracker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

final class HiveScanner {

    private static final long SCAN_BUDGET_NS = 1_000_000L;
    private static final Comparator<Target> NEAREST_FIRST = Comparator.comparingDouble(target -> target.distanceSq);

    private final Map<Block, Map<Integer, HiveType>> typesByBlock = new IdentityHashMap<>();
    private final Set<ChunkCoordIntPair> pending = new LinkedHashSet<>();
    private final Map<ChunkCoordIntPair, List<Target>> found = new HashMap<>();
    final List<Target> matches = new ArrayList<>();

    HiveScanner(Map<HiveType, Block> hiveBlocks, Set<ChunkCoordIntPair> loaded, EntityPlayer player) {
        for (Map.Entry<HiveType, Block> entry : hiveBlocks.entrySet()) {
            HiveType type = entry.getKey();
            typesByBlock.computeIfAbsent(entry.getValue(), ignored -> new HashMap<>())
                .put(type.metadata, type);
        }
        List<ChunkCoordIntPair> initial = new ArrayList<>(loaded);
        initial.sort(
            Comparator.comparingDouble(
                pos -> player.getDistanceSq(pos.getCenterXPos(), player.posY, pos.getCenterZPosition())));
        pending.addAll(initial);
    }

    void queue(ChunkCoordIntPair pos) {
        pending.add(pos);
    }

    void remove(ChunkCoordIntPair pos) {
        pending.remove(pos);
        found.remove(pos);
    }

    boolean isScanning() {
        return !pending.isEmpty();
    }

    void tick(WorldClient world, EntityPlayer player, HiveSettings options) {
        matches.clear();
        if (options.selected.isEmpty()) return;

        if (isScanning()) scanPending(world);
        // Recheck only discovered positions. A harvested hive vanishes without another full chunk scan.
        for (List<Target> chunkTargets : found.values()) {
            for (Target target : chunkTargets) {
                if (!options.selected.contains(target.type)) continue;
                Map<Integer, HiveType> types = typesByBlock.get(world.getBlock(target.x, target.y, target.z));
                if (types == null || types.get(world.getBlockMetadata(target.x, target.y, target.z)) != target.type)
                    continue;
                target.distanceSq = player.getDistanceSq(target.x + 0.5, target.y + 0.5, target.z + 0.5);
                matches.add(target);
            }
        }
        matches.sort(NEAREST_FIRST);
    }

    private void scanPending(WorldClient world) {
        long start = System.nanoTime();
        Iterator<ChunkCoordIntPair> iterator = pending.iterator();
        do {
            ChunkCoordIntPair pos = iterator.next();
            iterator.remove();
            found.remove(pos);
            // Client chunkExists() always returns true on 1.7.10; the provider returns an EmptyChunk for misses.
            Chunk chunk = world.getChunkFromChunkCoords(pos.chunkXPos, pos.chunkZPos);
            if (chunk.isChunkLoaded && !chunk.isEmpty()) scanChunk(pos, chunk);
        } while (iterator.hasNext() && System.nanoTime() - start < SCAN_BUDGET_NS);
    }

    private void scanChunk(ChunkCoordIntPair pos, Chunk chunk) {
        // Client tile entities can be created lazily. Read the actual sections, preserving extended IDs in GTNH.
        for (ExtendedBlockStorage section : chunk.getBlockStorageArray()) {
            if (section == null || section.isEmpty()) continue;
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        Map<Integer, HiveType> types = typesByBlock.get(section.getBlockByExtId(x, y, z));
                        if (types == null) continue;
                        HiveType type = types.get(section.getExtBlockMetadata(x, y, z));
                        if (type == null) continue;
                        found.computeIfAbsent(pos, ignored -> new ArrayList<>())
                            .add(
                                new Target(
                                    (chunk.xPosition << 4) + x,
                                    section.getYLocation() + y,
                                    (chunk.zPosition << 4) + z,
                                    type));
                    }
                }
            }
        }
    }

    static final class Target {

        final int x;
        final int y;
        final int z;
        final HiveType type;
        double distanceSq;

        Target(int x, int y, int z, HiveType type) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.type = type;
        }
    }
}
