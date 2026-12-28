package net.trique.chromacore.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.trique.chromacore.client.spell.CelestineBlastRenderer;
import net.trique.chromacore.client.spell.CelestineFieldRenderer;
import net.trique.chromacore.client.spell.CelestineOrbRenderer;
import net.trique.chromacore.client.spell.CelestineShieldBurstRenderer;
import net.trique.chromacore.client.spell.CelestineSpellRenderer;
import net.trique.chromacore.client.spell.GravitiumBurstRenderer;
import net.trique.chromacore.client.spell.PhoenixAuraRenderer;
import net.trique.chromacore.client.spell.PhoenixBoltRenderer;
import net.trique.chromacore.client.spell.PhoenixOreBurstRenderer;
import net.trique.chromacore.client.spell.PhoenixRebirthRenderer;
import net.trique.chromacore.client.spell.PhoenixSpellRenderer;
import net.trique.chromacore.client.spell.YashariumSpellRenderer;
import net.trique.chromacore.registry.ModEntities;

/** Which renderer draws which entity; each loader passes in its own way to register them. */
public final class ModEntityRenderers {

    private ModEntityRenderers() {
    }

    public static void register(Registrar registrar) {
        registrar.register(ModEntities.GHOST_ARROW.get(), GhostArrowEntityRenderer::new);
        registrar.register(ModEntities.YASHAR_EYE.get(), YasharEyeRenderer::new);
        registrar.register(ModEntities.YASHAR_MESMERIZE.get(), YasharMesmerizeRenderer::new);
        registrar.register(ModEntities.CELESTINE_SPELL.get(), CelestineSpellRenderer::new);
        registrar.register(ModEntities.GRAVITIUM_BURST.get(), GravitiumBurstRenderer::new);
        registrar.register(ModEntities.CELESTINE_ORB.get(), CelestineOrbRenderer::new);
        registrar.register(ModEntities.CELESTINE_BLAST.get(), CelestineBlastRenderer::new);
        registrar.register(ModEntities.CELESTINE_SHIELD_BURST.get(), CelestineShieldBurstRenderer::new);
        registrar.register(ModEntities.CELESTINE_FIELD.get(), CelestineFieldRenderer::new);
        registrar.register(ModEntities.YASHARIUM_SPELL.get(), YashariumSpellRenderer::new);
        registrar.register(ModEntities.PHOENIX_SPELL.get(), PhoenixSpellRenderer::new);
        registrar.register(ModEntities.PHOENIX_BOLT.get(), PhoenixBoltRenderer::new);
        registrar.register(ModEntities.PHOENIX_ORE_BURST.get(), PhoenixOreBurstRenderer::new);
        registrar.register(ModEntities.PHOENIX_AURA.get(), PhoenixAuraRenderer::new);
        registrar.register(ModEntities.PHOENIX_REBIRTH.get(), PhoenixRebirthRenderer::new);
    }

    @FunctionalInterface
    public interface Registrar {

        <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> renderer);
    }
}
