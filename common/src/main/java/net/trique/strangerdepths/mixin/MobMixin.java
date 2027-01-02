package net.trique.strangerdepths.mixin;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.trique.strangerdepths.entity.YasharMesmerizeEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** A mob that sees a bearer of Yashar Mesmerize forgets whatever it was doing and stares at them. */
@Mixin(Mob.class)
public class MobMixin {
    @Shadow @Final protected GoalSelector goalSelector;
    @Shadow @Final protected GoalSelector targetSelector;

    @Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
    private void strangerdepths$stareAtBearer(CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;
        LivingEntity bearer = YasharMesmerizeEntity.findBearerSeenBy(mob);
        if (bearer == null) {
            return;
        }
        this.goalSelector.getAvailableGoals().forEach(WrappedGoal::stop);
        this.targetSelector.getAvailableGoals().forEach(WrappedGoal::stop);
        mob.setTarget(null);
        mob.getNavigation().stop();
        mob.setXxa(0.0F);
        mob.setYya(0.0F);
        mob.setZza(0.0F);
        mob.setJumping(false);
        if (mob instanceof Creeper creeper) {
            creeper.setSwellDir(-1);
        }
        // the head only turns so far, so the body follows
        double yaw = Math.toDegrees(Math.atan2(mob.getX() - bearer.getX(), bearer.getZ() - mob.getZ()));
        mob.setYRot(Mth.approachDegrees(mob.getYRot(), (float) yaw, 10.0F));
        mob.setYBodyRot(mob.getYRot());
        mob.getLookControl().setLookAt(bearer, 30.0F, 30.0F);
        mob.getLookControl().tick();
        // sight is remembered for one tick; the skipped AI step would have cleared it
        mob.getSensing().tick();
        ci.cancel();
    }
}
