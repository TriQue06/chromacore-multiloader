package net.trique.chromacore.client.shimmer;

/** Extra fields mixed into LivingEntityRenderState (see LivingEntityRenderStateMixin). */
public interface ShimmerRenderStateAccess {

    void chromacore$setCalmShimmer(boolean calm, int seed, float age);

    boolean chromacore$isCalmShimmering();

    int chromacore$shimmerSeed();

    float chromacore$shimmerAge();
}
