package net.trique.chromacore.item;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.trique.chromacore.registry.ModMobEffects;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Shimmer Capsule, worn in the Curios capsule slot. */
public class ShimmerAccessoryItem extends Item implements GeoItem, ICurioItem {

    private static final int CAPSULE_SHIMMER = ShimmerItem.DRINK_EFFECT_DURATION / 2;
    private static final int CAPSULE_REFRESH_THRESHOLD = 20;
    private static final int CAPSULE_PUMP_CYCLE = 20;
    private static final String CAPSULE_POWERED_SINCE = "chromacore_capsule_powered_since";
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ShimmerAccessoryItem(Properties properties) {
        super(properties);
        GeoItem.registerSyncedAnimatable(this);
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        return context.identifier().equals("capsule");
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        // the renderer and the activation animation find the stack by this id (cosmetic copies too)
        if (context.entity().level() instanceof ServerLevel level) {
            GeoItem.getOrAssignId(stack, level);
            if (!context.cosmetic() && context.entity() instanceof Player player
                    && player.isAlive() && !player.isSpectator()) {
                tickCapsule(level, player, stack);
            }
        }
    }

    private void tickCapsule(ServerLevel level, Player player, ItemStack stack) {
        var shimmer = ModMobEffects.holder(ModMobEffects.SHIMMER);
        long now = level.getGameTime();
        MobEffectInstance current = player.getEffect(shimmer);
        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        long poweredSince = data.getLongOr(CAPSULE_POWERED_SINCE, -1L);
        boolean needsDose = current == null || (!current.isInfiniteDuration()
                && current.getAmplifier() == 0 && current.getDuration() <= CAPSULE_REFRESH_THRESHOLD);
        if (needsDose && ShimmerItem.consumeDose(player)) {
            player.addEffect(new MobEffectInstance(shimmer, CAPSULE_SHIMMER, 0));
            poweredSince = now;
            data.putLong(CAPSULE_POWERED_SINCE, now);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
        }

        long elapsed = now - poweredSince;
        if (poweredSince < 0 || elapsed < 0 || elapsed >= CAPSULE_SHIMMER || !player.hasEffect(shimmer)) return;
        int phase = (int) (elapsed % CAPSULE_PUMP_CYCLE);
        if (phase == 0) {
            playActivation(level, player, stack);
        } else if (phase == 2 || phase == 8 || phase == 14) {
            // Match the three downward piston keyframes at 0.1, 0.4 and 0.7 seconds.
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.25F, 1.45F);
        }
    }

    private void playActivation(ServerLevel level, Player player, ItemStack stack) {
        triggerAnim(player, GeoItem.getOrAssignId(stack, level), "activation", "activate");
    }

    // ---------------------------------------------------------------- GeckoLib

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<ShimmerAccessoryItem>("activation", 0, state -> PlayState.STOP)
                .triggerableAnim("activate", RawAnimation.begin().thenPlay("animation.shimmer_capsule.new")));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
