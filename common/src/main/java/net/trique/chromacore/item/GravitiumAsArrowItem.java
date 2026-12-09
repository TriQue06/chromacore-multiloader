package net.trique.chromacore.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.trique.chromacore.entity.GhostArrowEntity;
import net.trique.chromacore.registry.ModEntities;
import org.jspecify.annotations.Nullable;

public class GravitiumAsArrowItem extends ArrowItem {

    public GravitiumAsArrowItem(Properties properties) {
        super(properties);
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, @Nullable ItemStack weapon) {
        return new GhostArrowEntity(ModEntities.GHOST_ARROW.get(), shooter, level, ammo.copyWithCount(1), weapon);
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new GhostArrowEntity(ModEntities.GHOST_ARROW.get(), pos.x(), pos.y(), pos.z(), level, stack.copyWithCount(1), null);
    }
}
