package net.trique.strangerdepths.item;

import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Celestine Spike item. Used on the top or bottom of a block it places the classic vertical spike (stalagmite /
 * stalactite); used on a block's side it places a {@link net.trique.strangerdepths.block.WallCelestineSpikeBlock}
 * pointing away from that side.
 */
public class CelestineSpikeItem extends BlockItem {

    private final Block wallBlock;

    public CelestineSpikeItem(Block block, Block wallBlock, Item.Properties properties) {
        super(block, properties);
        this.wallBlock = wallBlock;
    }

    @Override
    protected @Nullable BlockState getPlacementState(BlockPlaceContext context) {
        Block block = context.getClickedFace().getAxis().isHorizontal() ? this.wallBlock : this.getBlock();
        BlockState state = block.getStateForPlacement(context);
        return state != null && this.canPlace(context, state) ? state : null;
    }

    @Override
    public void registerBlocks(Map<Block, Item> map, Item item) {
        super.registerBlocks(map, item);
        map.put(this.wallBlock, item);
    }
}
