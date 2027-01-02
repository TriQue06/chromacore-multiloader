package net.trique.strangerdepths.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.trique.strangerdepths.entity.YasharMesmerizeEntity;

/**
 * Yashar Mesmerize: the bearer is looked at like a Yashar Eye. Mobs that see them freeze and stare, and other players
 * can hardly turn their view away. The bearer glows like one too. {@link YasharMesmerizeEntity}, which follows them, does the work.
 */
public class YasharMesmerizeMobEffect extends MobEffect {

    public YasharMesmerizeMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x37BF79);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        // for whoever got the effect some other way, changed dimension or logged back in
        YasharMesmerizeEntity.attach(level, entity);
        return true;
    }
}
