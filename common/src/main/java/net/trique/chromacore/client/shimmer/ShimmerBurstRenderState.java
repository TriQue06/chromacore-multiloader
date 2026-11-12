package net.trique.chromacore.client.shimmer;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.trique.chromacore.entity.ShimmerBurstEntity;

public class ShimmerBurstRenderState extends EntityRenderState {
    public ShimmerBurstEntity.Kind kind = ShimmerBurstEntity.Kind.ONSET;
    public float burstAge;
    public int seed;
    public float yRot;
}
