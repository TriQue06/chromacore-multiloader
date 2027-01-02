package net.trique.strangerdepths.registry;

import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.platform.Services;

public class ModSounds {

    public static final Supplier<SoundEvent> CELESTINE_WAND_CHANNEL = register("item.celestine_wand.channel");
    public static final Supplier<SoundEvent> CELESTINE_SPELL_AWAKEN = register("spell.celestine.awaken");
    public static final Supplier<SoundEvent> CELESTINE_SPELL_SURGE = register("spell.celestine.surge");
    public static final Supplier<SoundEvent> CELESTINE_SPELL_RELEASE = register("spell.celestine.release");
    public static final Supplier<SoundEvent> CELESTINE_SPELL_SERENITY = register("spell.celestine.serenity");
    public static final Supplier<SoundEvent> CELESTINE_SPELL_MUSIC = register("spell.celestine.music");
    public static final Supplier<SoundEvent> CELESTINE_HAMMER_CHARGE = register("item.celestine_hammer.charge");
    public static final Supplier<SoundEvent> CELESTINE_HAMMER_FIRE = register("item.celestine_hammer.fire");
    public static final Supplier<SoundEvent> CELESTINE_ORB_FLY = register("entity.celestine_orb.fly");
    public static final Supplier<SoundEvent> CELESTINE_ORB_EXPLODE = register("entity.celestine_orb.explode");
    public static final Supplier<SoundEvent> CELESTINE_ORB_RESONATE = register("entity.celestine_orb.resonate");
    public static final Supplier<SoundEvent> CELESTINE_SHIELD_BURST = register("item.celestine_shield.burst");

    public static final Supplier<SoundEvent> PHOENIX_WAND_CHANNEL = register("item.phoenix_wand.channel");
    public static final Supplier<SoundEvent> PHOENIX_SPELL_IGNITE = register("spell.phoenix.ignite");
    public static final Supplier<SoundEvent> PHOENIX_SPELL_BLAZE = register("spell.phoenix.blaze");
    public static final Supplier<SoundEvent> PHOENIX_SPELL_REBIRTH = register("spell.phoenix.rebirth");
    public static final Supplier<SoundEvent> PHOENIX_SPELL_EMBERS = register("spell.phoenix.embers");
    public static final Supplier<SoundEvent> PHOENIX_SPELL_MUSIC = register("spell.phoenix.music");
    public static final Supplier<SoundEvent> PHOENIX_AMBIENT = register("effect.phoenix.ambient");
    public static final Supplier<SoundEvent> PHOENIX_REVIVE = register("effect.phoenix.revive");

    public static final Supplier<SoundEvent> SHIMMER_GULP = register("item.shimmer.gulp");

    public static final Supplier<SoundEvent> SHIMMERBLOOM_SNEEZE = register("block.shimmerbloom.sneeze");

    public static final Supplier<SoundEvent> GRAVITIUM_BURST = register("block.gravitium_cluster.burst");

    public static final Supplier<SoundEvent> YASHARIUM_SPELL_BURST = register("spell.yasharium.burst");

    private static Supplier<SoundEvent> register(String id) {
        Identifier location = Identifier.fromNamespaceAndPath(Constants.MOD_ID, id);
        return Services.REGISTRY.registerSoundEvent(id, () -> SoundEvent.createVariableRangeEvent(location));
    }

    public static void init() {
    }
}
