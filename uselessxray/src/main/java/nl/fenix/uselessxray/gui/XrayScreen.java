package nl.fenix.uselessxray.gui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import nl.fenix.uselessxray.OreFilter;
import nl.fenix.uselessxray.UselessXray;
import nl.fenix.uselessxray.XrayConfig;
import nl.fenix.uselessxray.XrayState;

/** Menu (standaard H): zoeken en per blok aan/uit zetten. Ores staan er niet in. */
public class XrayScreen extends Screen
{
    @Nullable
    private final Screen parent;
    private TextFieldWidget search;
    private BlockList list;
    private ButtonWidget xrayButton;
    private ButtonWidget filterButton;
    private boolean onlySelected;
    private List<Block> allBlocks;

    public XrayScreen(@Nullable Screen parent)
    {
        super(Text.translatable("uselessxray.gui.title"));
        this.parent = parent;
    }

    @Override
    protected void init()
    {
        if (this.allBlocks == null)
        {
            this.allBlocks = collectBlocks();
        }

        String previous = this.search != null ? this.search.getText() : "";
        this.search = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 22, 200, 20, Text.translatable("uselessxray.gui.search"));
        this.search.setPlaceholder(Text.translatable("uselessxray.gui.search").formatted(Formatting.DARK_GRAY));
        this.search.setText(previous);
        this.search.setChangedListener(text -> this.refill());
        this.addDrawableChild(this.search);

        this.list = new BlockList(this.client, this.width, this.height - 106, 48, 22);
        this.addDrawableChild(this.list);

        int x = this.width / 2 - 154;
        int row1 = this.height - 52;
        int row2 = this.height - 28;
        this.addDrawableChild(ButtonWidget.builder(modeText(), b -> {
            XrayState.setMode(XrayState.mode().next());
            XrayConfig.save();
            b.setMessage(modeText());
        }).dimensions(x, row1, 100, 20).build());
        this.addDrawableChild(ButtonWidget.builder(radiusText(), b -> {
            XrayState.setRadius(nextRadius(XrayState.radius()));
            XrayConfig.save();
            b.setMessage(radiusText());
        }).dimensions(x + 104, row1, 100, 20).build());
        this.filterButton = this.addDrawableChild(ButtonWidget.builder(filterText(), b -> {
            this.onlySelected = !this.onlySelected;
            b.setMessage(filterText());
            this.refill();
        }).dimensions(x + 208, row1, 100, 20).build());

        this.xrayButton = this.addDrawableChild(ButtonWidget.builder(xrayText(), b -> {
            UselessXray.toggle(this.client);
            b.setMessage(xrayText());
        }).dimensions(x, row2, 100, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.translatable("uselessxray.gui.clear"), b -> {
            XrayState.setBlocks(List.of());
            XrayConfig.save();
            this.refill();
        }).dimensions(x + 104, row2, 100, 20).build());
        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, b -> this.close())
                .dimensions(x + 208, row2, 100, 20).build());

        this.refill();
        this.setInitialFocus(this.search);
    }

    private Text xrayText()
    {
        return Text.translatable("uselessxray.gui.xray", XrayState.isActive() ? ScreenTexts.ON : ScreenTexts.OFF);
    }

    private static Text modeText()
    {
        return Text.translatable("uselessxray.gui.mode", Text.translatable(UselessXray.modeKey(XrayState.mode())));
    }

    private static Text radiusText()
    {
        return Text.translatable("uselessxray.gui.radius", XrayState.radius());
    }

    private static int nextRadius(int current)
    {
        for (int radius : XrayState.RADII)
        {
            if (radius > current)
            {
                return radius;
            }
        }

        return XrayState.RADII[0];
    }

    private Text filterText()
    {
        return Text.translatable(this.onlySelected ? "uselessxray.gui.filter.selected" : "uselessxray.gui.filter.all");
    }

    private static List<Block> collectBlocks()
    {
        List<Block> blocks = new ArrayList<>();

        for (Block block : Registries.BLOCK)
        {
            if (block.getDefaultState().isAir() || OreFilter.isOre(block))
            {
                continue;
            }

            // Eén regel per item: wandvarianten (wall torch, wall sign, ...) gaan mee met het gewone blok
            if ((block.asItem() instanceof BlockItem item && item.getBlock() == block) || block == Blocks.WATER || block == Blocks.LAVA)
            {
                blocks.add(block);
            }
        }

        blocks.sort(Comparator.comparing(block -> block.getName().getString().toLowerCase(Locale.ROOT)));
        return blocks;
    }

    private void refill()
    {
        String query = this.search.getText().trim().toLowerCase(Locale.ROOT);
        List<BlockList.Row> rows = new ArrayList<>();

        for (Block block : this.allBlocks)
        {
            if (this.onlySelected && !XrayState.isSelected(block))
            {
                continue;
            }

            if (!query.isEmpty()
                    && !block.getName().getString().toLowerCase(Locale.ROOT).contains(query)
                    && !Registries.BLOCK.getId(block).toString().contains(query))
            {
                continue;
            }

            rows.add(this.list.new Row(block));
        }

        this.list.setRows(rows);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta)
    {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 8, 0xFFFFFF);
        Text count = Text.translatable("uselessxray.gui.count", XrayState.selected().size()).formatted(Formatting.GRAY);
        context.drawTextWithShadow(this.textRenderer, count, this.width / 2 + 106, 28, 0xFFFFFF);
    }

    @Override
    public void close()
    {
        this.client.setScreen(this.parent);
    }

    class BlockList extends ElementListWidget<BlockList.Row>
    {
        BlockList(MinecraftClient client, int width, int height, int y, int itemHeight)
        {
            super(client, width, height, y, itemHeight);
        }

        void setRows(List<Row> rows)
        {
            this.replaceEntries(rows);
            this.setScrollY(0);
        }

        @Override
        public int getRowWidth()
        {
            return 300;
        }

        class Row extends ElementListWidget.Entry<Row>
        {
            private final Block block;
            private final ItemStack icon;
            private final ButtonWidget button;

            Row(Block block)
            {
                this.block = block;
                this.icon = block == Blocks.WATER ? new ItemStack(Items.WATER_BUCKET)
                        : block == Blocks.LAVA ? new ItemStack(Items.LAVA_BUCKET)
                        : new ItemStack(block.asItem());
                this.button = ButtonWidget.builder(this.label(), b -> {
                    XrayState.setSelected(this.block, !XrayState.isSelected(this.block));
                    b.setMessage(this.label());
                }).dimensions(0, 0, 50, 20).build();
            }

            private Text label()
            {
                return XrayState.isSelected(this.block)
                        ? ScreenTexts.ON.copy().formatted(Formatting.GREEN)
                        : ScreenTexts.OFF.copy().formatted(Formatting.GRAY);
            }

            @Override
            public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
                               int mouseX, int mouseY, boolean hovered, float tickDelta)
            {
                if (!this.icon.isEmpty())
                {
                    context.drawItem(this.icon, x + 2, y + 2);
                }

                context.drawTextWithShadow(XrayScreen.this.textRenderer, this.block.getName(), x + 24, y + 6, 0xFFFFFF);
                this.button.setPosition(x + entryWidth - 54, y);
                this.button.render(context, mouseX, mouseY, tickDelta);
            }

            @Override
            public List<? extends Element> children()
            {
                return List.of(this.button);
            }

            @Override
            public List<? extends Selectable> selectableChildren()
            {
                return List.of(this.button);
            }
        }
    }
}
