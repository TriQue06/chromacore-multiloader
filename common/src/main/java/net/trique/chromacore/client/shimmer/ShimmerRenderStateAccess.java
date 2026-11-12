package net.trique.chromacore.client.shimmer;

/** Extra fields mixed into LivingEntityRenderState (see LivingEntityRenderStateMixin). */
public interface ShimmerRenderStateAccess {

    void chromacore$setShimmer(boolean shimmering, int seed, float age);

    void chromacore$setCalmShimmer(boolean calm);

    boolean chromacore$isCalmShimmering();

    boolean chromacore$isShimmering();

    int chromacore$shimmerSeed();

    float chromacore$shimmerAge();
}
