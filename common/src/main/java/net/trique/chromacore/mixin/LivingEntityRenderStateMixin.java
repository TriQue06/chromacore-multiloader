package net.trique.chromacore.mixin;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.trique.chromacore.client.shimmer.ShimmerRenderStateAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin implements ShimmerRenderStateAccess {

    @Unique
    private int chromacore$seed;
    @Unique
    private float chromacore$age;
    @Unique
    private boolean chromacore$calm;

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
