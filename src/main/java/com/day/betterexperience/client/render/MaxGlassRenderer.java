package com.day.betterexperience.client.render;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;

import com.day.betterexperience.BetterGTExperience;
import com.day.betterexperience.common.block.SuperWoodGlass;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class MaxGlassRenderer implements ISimpleBlockRenderingHandler {

    private static final int FULL_FRAME = 0;
    private static final int NO_FRAME = 1;
    private static final int VERTICAL_FRAME = 2;
    private static final int HORIZONTAL_FRAME = 3;
    private static final int INNER_CORNER = 4;

    private final int renderId = RenderingRegistry.getNextAvailableRenderId();
    private final GlassTile[] tiles = new GlassTile[5];
    private boolean tilesReady;

    private MaxGlassRenderer() {}

    public static void register(SuperWoodGlass glass) {
        MaxGlassRenderer renderer = new MaxGlassRenderer();
        MinecraftForge.EVENT_BUS.register(renderer);
        RenderingRegistry.registerBlockHandler(renderer);
        glass.setRenderId(renderer.getRenderId());
    }

    @SubscribeEvent
    public void registerTiles(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        for (int i = 0; i < tiles.length; i++) {
            GlassTile tile = new GlassTile(i);
            event.map.setTextureEntry(tile.getIconName(), tile);
            tiles[i] = tile;
        }
    }

    @SubscribeEvent
    public void checkTiles(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() != 0) return;
        tilesReady = true;
        for (GlassTile tile : tiles) {
            tilesReady &= tile != null && event.map.getAtlasSprite(tile.getIconName()) == tile;
        }
    }

    @Override
    public void renderInventoryBlock(Block block, int meta, int modelId, RenderBlocks renderer) {
        renderer.setOverrideBlockTexture(block.getIcon(0, meta));
        try {
            renderer.renderBlockAsItem(Blocks.glass, 0, 1.0F);
        } finally {
            renderer.clearOverrideBlockTexture();
        }
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        if (renderer.hasOverrideBlockTexture() || !tilesReady) {
            return renderer.renderStandardBlock(block, x, y, z);
        }

        boolean rendered = false;
        for (Face face : Face.ALL) {
            ForgeDirection normal = face.normal;
            int nx = x + normal.offsetX;
            int ny = y + normal.offsetY;
            int nz = z + normal.offsetZ;
            if (!renderer.renderAllFaces && !block.shouldSideBeRendered(world, nx, ny, nz, normal.ordinal())) continue;

            Tessellator tessellator = Tessellator.instance;
            tessellator.setBrightness(block.getMixedBrightnessForBlock(world, nx, ny, nz));
            tessellator.setColorOpaque_F(face.shade, face.shade, face.shade);

            boolean left = face.neighbor(world, x, y, z, -1, 0) == block;
            boolean right = face.neighbor(world, x, y, z, 1, 0) == block;
            boolean top = face.neighbor(world, x, y, z, 0, -1) == block;
            boolean bottom = face.neighbor(world, x, y, z, 0, 1) == block;
            if (!left && !right && !top && !bottom) {
                face.draw(tessellator, block.getIcon(normal.ordinal(), 0), x, y, z, 0, 0, 16);
            } else {
                drawQuadrant(tessellator, world, block, face, x, y, z, 0, 0, left, top);
                drawQuadrant(tessellator, world, block, face, x, y, z, 8, 0, right, top);
                drawQuadrant(tessellator, world, block, face, x, y, z, 0, 8, left, bottom);
                drawQuadrant(tessellator, world, block, face, x, y, z, 8, 8, right, bottom);
            }
            rendered = true;
        }
        return rendered;
    }

    private void drawQuadrant(Tessellator tessellator, IBlockAccess world, Block block, Face face, int x, int y, int z,
        int u, int v, boolean horizontal, boolean vertical) {
        int tile = FULL_FRAME;
        if (horizontal && vertical) {
            int side = u == 0 ? -1 : 1;
            int row = v == 0 ? -1 : 1;
            Block diagonal = face.neighbor(world, x, y, z, side, row);
            tile = diagonal == block ? NO_FRAME : INNER_CORNER;
        } else if (horizontal) {
            tile = HORIZONTAL_FRAME;
        } else if (vertical) {
            tile = VERTICAL_FRAME;
        }
        face.draw(tessellator, tiles[tile], x, y, z, u, v, 8);
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    @Override
    public int getRenderId() {
        return renderId;
    }

    private enum Face {

        DOWN(ForgeDirection.DOWN, ForgeDirection.EAST, ForgeDirection.NORTH, 0.5F),
        UP(ForgeDirection.UP, ForgeDirection.EAST, ForgeDirection.SOUTH, 1.0F),
        NORTH(ForgeDirection.NORTH, ForgeDirection.WEST, ForgeDirection.DOWN, 0.8F),
        SOUTH(ForgeDirection.SOUTH, ForgeDirection.EAST, ForgeDirection.DOWN, 0.8F),
        WEST(ForgeDirection.WEST, ForgeDirection.SOUTH, ForgeDirection.DOWN, 0.6F),
        EAST(ForgeDirection.EAST, ForgeDirection.NORTH, ForgeDirection.DOWN, 0.6F);

        static final Face[] ALL = values();

        final ForgeDirection normal;
        final ForgeDirection right;
        final ForgeDirection down;
        final float shade;

        Face(ForgeDirection normal, ForgeDirection right, ForgeDirection down, float shade) {
            this.normal = normal;
            this.right = right;
            this.down = down;
            this.shade = shade;
        }

        Block neighbor(IBlockAccess world, int x, int y, int z, int columns, int rows) {
            return world.getBlock(
                x + columns * right.offsetX,
                y + rows * down.offsetY,
                z + columns * right.offsetZ + rows * down.offsetZ);
        }

        void draw(Tessellator tessellator, IIcon icon, int x, int y, int z, int u, int v, int size) {
            double centerX = x + (1 + normal.offsetX) * 0.5;
            double centerY = y + (1 + normal.offsetY) * 0.5;
            double centerZ = z + (1 + normal.offsetZ) * 0.5;
            vertex(tessellator, icon, centerX, centerY, centerZ, u, v + size);
            vertex(tessellator, icon, centerX, centerY, centerZ, u + size, v + size);
            vertex(tessellator, icon, centerX, centerY, centerZ, u + size, v);
            vertex(tessellator, icon, centerX, centerY, centerZ, u, v);
        }

        private void vertex(Tessellator tessellator, IIcon icon, double x, double y, double z, int u, int v) {
            double across = u / 16.0 - 0.5;
            double downwards = v / 16.0 - 0.5;
            tessellator.addVertexWithUV(
                x + across * right.offsetX,
                y + downwards * down.offsetY,
                z + across * right.offsetZ + downwards * down.offsetZ,
                icon.getInterpolatedU(u),
                icon.getInterpolatedV(v));
        }
    }

    // BartWorks stores the compact tiles outside textures/blocks, so stitch them under local aliases.
    private static final class GlassTile extends TextureAtlasSprite {

        private static final String CTM_PATH = "mcpatcher/ctm/bwtieredglass/transcendent/";

        private final ResourceLocation source;

        GlassTile(int tile) {
            super(BetterGTExperience.MODID + ":max_glass_ctm/" + tile);
            source = new ResourceLocation("bartworks", CTM_PATH + tile + ".png");
        }

        @Override
        public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
            return true;
        }

        @Override
        public boolean load(IResourceManager manager, ResourceLocation location) {
            try (InputStream stream = manager.getResource(source)
                .getInputStream()) {
                BufferedImage image = ImageIO.read(stream);
                if (image == null) throw new IOException("Unreadable PNG");
                BufferedImage[] mipmaps = new BufferedImage[1 + MathHelper.calculateLogBaseTwo(image.getWidth())];
                mipmaps[0] = image;
                loadSprite(mipmaps, null, false);
                return false;
            } catch (IOException e) {
                BetterGTExperience.LOG.warn("Could not load glass tile {}", source, e);
                return true;
            }
        }
    }
}
