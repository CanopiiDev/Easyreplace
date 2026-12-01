package nl.fenix.uselessxray;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Zoekt in de highlight-modus de gekozen blokken rond de speler. Per tick een paar chunks (zodat het spel niet hapert);
 * is de rij leeg, dan begint hij opnieuw (dichtstbijzijnde chunks eerst), zo worden veranderingen ook meegenomen.
 * Per blok wordt alleen bewaard welke zijkanten aan iets anders grenzen: binnenin een dirt-laag wordt niets getekend.
 */
public final class HighlightScanner
{
    private static final int CHUNKS_PER_TICK = 2;

    /** Eén chunk: posities (BlockPos.asLong), zijkanten (bitmask per Direction) en kleur per blok. */
    record ChunkResult(long[] positions, byte[] faces, int[] colors)
    {
        static final ChunkResult EMPTY = new ChunkResult(new long[0], new byte[0], new int[0]);
    }

    private static final Map<Long, ChunkResult> RESULTS = new LinkedHashMap<>();
    private static final Deque<ChunkPos> QUEUE = new ArrayDeque<>();
    private static volatile List<ChunkResult> snapshot = List.of();
    private static boolean dirty;

    private HighlightScanner()
    {
    }

    /** Alles opnieuw zoeken (andere blokken, radius of modus). */
    public static void reset()
    {
        MinecraftClient.getInstance().execute(() -> {
            RESULTS.clear();
            QUEUE.clear();
            snapshot = List.of();
        });
    }

    /** Wat de renderer tekent, dichtstbijzijnde chunks eerst. */
    static List<ChunkResult> results()
    {
        return snapshot;
    }

    public static int blockCount()
    {
        int count = 0;

        for (ChunkResult result : snapshot)
        {
            count += result.positions().length;
        }

        return count;
    }

    public static void tick(MinecraftClient client)
    {
        ClientWorld world = client.world;

        if (!XrayState.isHighlight() || world == null || client.player == null)
        {
            if (!RESULTS.isEmpty())
            {
                RESULTS.clear();
                QUEUE.clear();
                snapshot = List.of();
            }

            return;
        }

        if (QUEUE.isEmpty())
        {
            refillQueue(client);
        }

        for (int i = 0; i < CHUNKS_PER_TICK && !QUEUE.isEmpty(); i++)
        {
            ChunkPos pos = QUEUE.poll();
            RESULTS.put(pos.toLong(), scanChunk(world, pos, client.player.getBlockY()));
            dirty = true;
        }

        if (dirty)
        {
            dirty = false;
            List<ChunkResult> list = new ArrayList<>();
            ChunkPos center = client.player.getChunkPos();
            RESULTS.entrySet().stream()
                    .sorted(Comparator.comparingInt(e -> distance(new ChunkPos(e.getKey()), center)))
                    .forEach(e -> list.add(e.getValue()));
            snapshot = List.copyOf(list);
        }
    }

    private static int distance(ChunkPos a, ChunkPos b)
    {
        int dx = a.x - b.x;
        int dz = a.z - b.z;
        return dx * dx + dz * dz;
    }

    private static void refillQueue(MinecraftClient client)
    {
        ChunkPos center = client.player.getChunkPos();
        int r = (XrayState.radius() + 15) >> 4;
        List<ChunkPos> chunks = new ArrayList<>();

        for (int dx = -r; dx <= r; dx++)
        {
            for (int dz = -r; dz <= r; dz++)
            {
                chunks.add(new ChunkPos(center.x + dx, center.z + dz));
            }
        }

        chunks.sort(Comparator.comparingInt(c -> distance(c, center)));
        QUEUE.addAll(chunks);

        // Chunks die nu buiten het bereik liggen vergeten
        RESULTS.keySet().removeIf(key -> {
            ChunkPos pos = new ChunkPos(key);
            return Math.abs(pos.x - center.x) > r || Math.abs(pos.z - center.z) > r;
        });
        dirty = true;
    }

    private static ChunkResult scanChunk(ClientWorld world, ChunkPos pos, int playerY)
    {
        WorldChunk chunk = world.getChunkManager().getChunk(pos.x, pos.z, ChunkStatus.FULL, false);

        if (chunk == null)
        {
            return ChunkResult.EMPTY;
        }

        Set<Block> visible = XrayState.visibleBlocks();

        if (visible.isEmpty())
        {
            return ChunkResult.EMPTY;
        }

        int radius = XrayState.radius();
        int minY = Math.max(world.getBottomY(), playerY - radius);
        int maxY = Math.min(world.getTopYInclusive(), playerY + radius);
        ChunkSection[] sections = chunk.getSectionArray();
        BlockPos.Mutable neighbor = new BlockPos.Mutable();

        List<Long> positions = new ArrayList<>();
        List<Byte> faces = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        for (int index = 0; index < sections.length; index++)
        {
            ChunkSection section = sections[index];
            int baseY = chunk.sectionIndexToCoord(index) << 4;

            if (section == null || section.isEmpty() || baseY + 15 < minY || baseY > maxY
                    || !section.getBlockStateContainer().hasAny(state -> visible.contains(state.getBlock())))
            {
                continue;
            }

            for (int y = 0; y < 16; y++)
            {
                int worldY = baseY + y;

                if (worldY < minY || worldY > maxY)
                {
                    continue;
                }

                for (int z = 0; z < 16; z++)
                {
                    for (int x = 0; x < 16; x++)
                    {
                        BlockState state = section.getBlockState(x, y, z);

                        if (!visible.contains(state.getBlock()))
                        {
                            continue;
                        }

                        int worldX = pos.getStartX() + x;
                        int worldZ = pos.getStartZ() + z;
                        byte mask = 0;

                        for (Direction direction : Direction.values())
                        {
                            int nx = x + direction.getOffsetX();
                            int ny = y + direction.getOffsetY();
                            int nz = z + direction.getOffsetZ();
                            BlockState other;

                            if (nx >= 0 && nx < 16 && ny >= 0 && ny < 16 && nz >= 0 && nz < 16)
                            {
                                other = section.getBlockState(nx, ny, nz);
                            }
                            else
                            {
                                other = world.getBlockState(neighbor.set(worldX + direction.getOffsetX(),
                                        worldY + direction.getOffsetY(), worldZ + direction.getOffsetZ()));
                            }

                            if (other.getBlock() != state.getBlock())
                            {
                                mask |= (byte) (1 << direction.ordinal());
                            }
                        }

                        if (mask != 0)
                        {
                            positions.add(BlockPos.asLong(worldX, worldY, worldZ));
                            faces.add(mask);
                            colors.add(HighlightColors.colorOf(state.getBlock()));
                        }
                    }
                }
            }
        }

        long[] posArray = new long[positions.size()];
        byte[] faceArray = new byte[faces.size()];
        int[] colorArray = new int[colors.size()];

        for (int i = 0; i < posArray.length; i++)
        {
            posArray[i] = positions.get(i);
            faceArray[i] = faces.get(i);
            colorArray[i] = colors.get(i);
        }

        return new ChunkResult(posArray, faceArray, colorArray);
    }
}
