package nl.fenix.uselessxray;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Tekent de gevonden zijkanten als doorzichtige gekleurde vlakken, door muren heen. */
public final class HighlightRenderer
{
    /** Maximum aantal blokken per frame (dichtstbijzijnde chunks eerst), anders wordt het te zwaar bij veel dirt. */
    public static final int MAX_BLOCKS = 20000;
    private static final int ALPHA = 0x70;
    private static final float GROW = 0.002f;

    private HighlightRenderer()
    {
    }

    public static void render(WorldRenderContext context)
    {
        if (!XrayState.isHighlight())
        {
            return;
        }

        var results = HighlightScanner.results();

        if (results.isEmpty())
        {
            return;
        }

        Vec3d cam = context.camera().getPos();
        // In 1.21.4 staat de camera-draaiing al in RenderSystem's model-view-matrix; alleen de camerapositie aftrekken
        Matrix4f matrix = new Matrix4f();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        int drawn = 0;

        outer:
        for (HighlightScanner.ChunkResult result : results)
        {
            long[] positions = result.positions();

            for (int i = 0; i < positions.length; i++)
            {
                if (drawn++ >= MAX_BLOCKS)
                {
                    break outer;
                }

                float x = (float) (BlockPos.unpackLongX(positions[i]) - cam.x);
                float y = (float) (BlockPos.unpackLongY(positions[i]) - cam.y);
                float z = (float) (BlockPos.unpackLongZ(positions[i]) - cam.z);
                int argb = (ALPHA << 24) | result.colors()[i];
                byte faces = result.faces()[i];

                for (Direction direction : Direction.values())
                {
                    if ((faces & (1 << direction.ordinal())) != 0)
                    {
                        face(buffer, matrix, x, y, z, direction, argb);
                    }
                }
            }
        }

        BuiltBuffer built = buffer.endNullable();

        if (built == null)
        {
            return;
        }

        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);

        net.minecraft.client.render.BufferRenderer.drawWithGlobalProgram(built);

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void face(BufferBuilder b, Matrix4f m, float x, float y, float z, Direction d, int c)
    {
        float x0 = x - GROW, y0 = y - GROW, z0 = z - GROW;
        float x1 = x + 1 + GROW, y1 = y + 1 + GROW, z1 = z + 1 + GROW;

        switch (d)
        {
            case DOWN -> quad(b, m, c, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
            case UP -> quad(b, m, c, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
            case NORTH -> quad(b, m, c, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
            case SOUTH -> quad(b, m, c, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
            case WEST -> quad(b, m, c, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
            case EAST -> quad(b, m, c, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
        }
    }

    private static void quad(BufferBuilder b, Matrix4f m, int c,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz)
    {
        b.vertex(m, ax, ay, az).color(c);
        b.vertex(m, bx, by, bz).color(c);
        b.vertex(m, cx, cy, cz).color(c);
        b.vertex(m, dx, dy, dz).color(c);
    }
}
