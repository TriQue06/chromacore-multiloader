package net.trique.strangerdepths.client.shimmer;

/** Extra fields mixed into LivingEntityRenderState (see LivingEntityRenderStateMixin). */
public interface ShimmerRenderStateAccess {

    void strangerdepths$setCalmShimmer(boolean calm, int seed, float age);

    boolean strangerdepths$isCalmShimmering();

    int strangerdepths$shimmerSeed();

    float strangerdepths$shimmerAge();
}
