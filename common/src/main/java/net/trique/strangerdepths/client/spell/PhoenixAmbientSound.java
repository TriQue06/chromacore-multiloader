package net.trique.strangerdepths.client.spell;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.trique.strangerdepths.registry.ModMobEffects;
import net.trique.strangerdepths.registry.ModSounds;

/**
 * Quiet fire ambience the local player hears while they carry Phoenix. Loops, follows the player,
 * fades in and out instead of cutting.
 */
public class PhoenixAmbientSound extends AbstractTickableSoundInstance {

    private static final float MAX_VOLUME = 0.35F;
    private static PhoenixAmbientSound current;

    private final LocalPlayer player;
    private float level;

    private PhoenixAmbientSound(LocalPlayer player) {
        super(ModSounds.PHOENIX_AMBIENT.get(), SoundSource.PLAYERS, RandomSource.create());
        this.player = player;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01F;
        this.x = player.getX();
        this.y = player.getY();
        this.z = player.getZ();
    }

    /** Client tick: start the loop when Phoenix is gained. */
    public static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) {
            current = null;
            return;
        }
        boolean active = player.hasEffect(ModMobEffects.holder(ModMobEffects.PHOENIX));
        if (active && (current == null || current.isStopped() || current.player != player)) {
            current = new PhoenixAmbientSound(player);
            mc.getSoundManager().play(current);
        }
    }

    @Override
    public void tick() {
        if (this.player.isRemoved()) {
            this.stop();
            return;
        }
        boolean active = this.player.hasEffect(ModMobEffects.holder(ModMobEffects.PHOENIX));
        this.level = active ? Math.min(1.0F, this.level + 0.05F) : this.level - 0.08F;
        if (this.level <= 0.0F && !active) {
            this.stop();
            return;
        }
        this.volume = Math.max(0.01F, this.level * MAX_VOLUME);
        this.x = this.player.getX();
        this.y = this.player.getY();
        this.z = this.player.getZ();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }
}
