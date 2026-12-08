package com.day.betterexperience.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import com.day.betterexperience.common.block.MaxGlass;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class MaxGlassRenderer implements ISimpleBlockRenderingHandler {

    private final int renderId = RenderingRegistry.getNextAvailableRenderId();

    private MaxGlassRenderer() {}

    public static void register(MaxGlass glass) {
        MaxGlassRenderer renderer = new MaxGlassRenderer();
        RenderingRegistry.registerBlockHandler(renderer);
        glass.setRenderId(renderer.getRenderId());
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
        if (renderer.hasOverrideBlockTexture()) {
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
            IIcon icon = block.getIcon(normal.ordinal(), 0);
            if (!left && !right && !top && !bottom) {
                face.draw(tessellator, icon, x, y, z, 0, 0, 16, 16, 0, 0);
            } else {
                drawQuadrant(tessellator, icon, world, block, face, x, y, z, 0, 0, left, top);
                drawQuadrant(tessellator, icon, world, block, face, x, y, z, 8, 0, right, top);
                drawQuadrant(tessellator, icon, world, block, face, x, y, z, 0, 8, left, bottom);
                drawQuadrant(tessellator, icon, world, block, face, x, y, z, 8, 8, right, bottom);
            }
            rendered = true;
        }
        return rendered;
    }

    private void drawQuadrant(Tessellator tessellator, IIcon icon, IBlockAccess world, Block block, Face face, int x,
        int y, int z, int u, int v, boolean horizontal, boolean vertical) {
        boolean left = u == 0;
        boolean top = v == 0;
        // The glass texture has a one-pixel frame. Clip the edges shared with other glass blocks.
        int minU = u + (horizontal && left ? 1 : 0);
        int maxU = u + 8 - (horizontal && !left ? 1 : 0);
        int minV = v + (vertical && top ? 1 : 0);
        int maxV = v + 8 - (vertical && !top ? 1 : 0);
        face.draw(tessellator, icon, x, y, z, minU, minV, maxU, maxV, 0, 0);

        int edgeU = left ? 0 : 15;
        int edgeV = top ? 0 : 15;
        if (horizontal != vertical) {
            // Carry the exposed frame across the join between two blocks.
            face.draw(tessellator, icon, x, y, z, edgeU, edgeV, edgeU + 1, edgeV + 1, 0, 0);
        } else if (horizontal && face.neighbor(world, x, y, z, left ? -1 : 1, top ? -1 : 1) != block) {
            int cornerU = left ? 7 : 8;
            int cornerV = top ? 7 : 8;
            face.draw(
                tessellator,
                icon,
                x,
                y,
                z,
                cornerU,
                cornerV,
                cornerU + 1,
                cornerV + 1,
                15 - edgeU - cornerU,
                15 - edgeV - cornerV);
        }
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

        void draw(Tessellator tessellator, IIcon icon, int x, int y, int z, int minU, int minV, int maxU, int maxV,
            int textureOffsetU, int textureOffsetV) {
            double centerX = x + (1 + normal.offsetX) * 0.5;
            double centerY = y + (1 + normal.offsetY) * 0.5;
            double centerZ = z + (1 + normal.offsetZ) * 0.5;
            vertex(tessellator, icon, centerX, centerY, centerZ, minU, maxV, textureOffsetU, textureOffsetV);
            vertex(tessellator, icon, centerX, centerY, centerZ, maxU, maxV, textureOffsetU, textureOffsetV);
            vertex(tessellator, icon, centerX, centerY, centerZ, maxU, minV, textureOffsetU, textureOffsetV);
            vertex(tessellator, icon, centerX, centerY, centerZ, minU, minV, textureOffsetU, textureOffsetV);
        }

        private void vertex(Tessellator tessellator, IIcon icon, double x, double y, double z, int u, int v,
            int textureOffsetU, int textureOffsetV) {
            double across = u / 16.0 - 0.5;
            double downwards = v / 16.0 - 0.5;
            tessellator.addVertexWithUV(
                x + across * right.offsetX,
                y + downwards * down.offsetY,
                z + across * right.offsetZ + downwards * down.offsetZ,
                icon.getInterpolatedU(u + textureOffsetU),
                icon.getInterpolatedV(v + textureOffsetV));
        }
    }
}
