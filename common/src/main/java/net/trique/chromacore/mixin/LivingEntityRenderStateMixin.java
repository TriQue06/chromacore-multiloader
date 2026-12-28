package net.trique.chromacore.mixin;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.trique.chromacore.client.shimmer.ShimmerRenderStateAccess;
import net.trique.chromacore.client.YasharGlow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin implements ShimmerRenderStateAccess, YasharGlow.StateAccess {

    @Unique
    private int chromacore$seed;
    @Unique
    private float chromacore$age;
    @Unique
    private boolean chromacore$calm;
    @Unique
    private int chromacore$yasharGlow;

    @Override
    public int chromacore$yasharGlow() {
        return this.chromacore$yasharGlow;
    }

    @Override
    public void chromacore$setYasharGlow(int color) {
        this.chromacore$yasharGlow = color;
    }

    @Override
    public void chromacore$setCalmShimmer(boolean calm, int seed, float age) {
        this.chromacore$calm = calm;
        this.chromacore$seed = seed;
        this.chromacore$age = age;
    }

    @Override
    public boolean chromacore$isCalmShimmering() {
        return this.chromacore$calm;
    }

    @Override
    public int chromacore$shimmerSeed() {
        return this.chromacore$seed;
    }

    @Override
    public float chromacore$shimmerAge() {
        return this.chromacore$age;
    }
}
