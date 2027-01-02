package net.trique.strangerdepths.mixin;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.trique.strangerdepths.client.shimmer.ShimmerRenderStateAccess;
import net.trique.strangerdepths.client.YasharGlow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin implements ShimmerRenderStateAccess, YasharGlow.StateAccess {

    @Unique
    private int strangerdepths$seed;
    @Unique
    private float strangerdepths$age;
    @Unique
    private boolean strangerdepths$calm;
    @Unique
    private int strangerdepths$yasharGlow;

    @Override
    public int strangerdepths$yasharGlow() {
        return this.strangerdepths$yasharGlow;
    }

    @Override
    public void strangerdepths$setYasharGlow(int color) {
        this.strangerdepths$yasharGlow = color;
    }

    @Override
    public void strangerdepths$setCalmShimmer(boolean calm, int seed, float age) {
        this.strangerdepths$calm = calm;
        this.strangerdepths$seed = seed;
        this.strangerdepths$age = age;
    }

    @Override
    public boolean strangerdepths$isCalmShimmering() {
        return this.strangerdepths$calm;
    }

    @Override
    public int strangerdepths$shimmerSeed() {
        return this.strangerdepths$seed;
    }

    @Override
    public float strangerdepths$shimmerAge() {
        return this.strangerdepths$age;
    }
}
