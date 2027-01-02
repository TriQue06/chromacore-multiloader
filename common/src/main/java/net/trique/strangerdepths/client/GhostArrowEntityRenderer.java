package net.trique.strangerdepths.client;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.entity.GhostArrowEntity;

public class GhostArrowEntityRenderer extends ArrowRenderer<GhostArrowEntity, ArrowRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/projectiles/ghost_arrow.png");

    public GhostArrowEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    protected Identifier getTextureLocation(ArrowRenderState state) {
        return TEXTURE;
    }

    @Override
    public ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }
}
