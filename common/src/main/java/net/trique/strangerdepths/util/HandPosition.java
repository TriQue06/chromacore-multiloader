package net.trique.strangerdepths.util;

import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

/** Finds spots around the item someone is holding, for particles and projectiles. */
public final class HandPosition {

    private HandPosition() {
    }

    /** 1 if {@code hand} is on the user's right side, -1 if it is on the left. */
    public static double side(LivingEntity user, InteractionHand hand) {
        return (hand == InteractionHand.MAIN_HAND) == (user.getMainArm() == HumanoidArm.RIGHT) ? 1.0 : -1.0;
    }

    /** The point this many blocks forward, right and up from the user's eyes, as seen by the user. */
    public static Vec3 fromEyes(LivingEntity user, double forward, double right, double up) {
        Vec3 look = user.getLookAngle();
        Vec3 rightVector = look.cross(new Vec3(0.0, 1.0, 0.0));
        // looking straight up or down there is no "right": take any
        rightVector = rightVector.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : rightVector.normalize();
        Vec3 upVector = rightVector.cross(look).normalize();
        return user.getEyePosition()
                .add(look.scale(forward))
                .add(rightVector.scale(right))
                .add(upVector.scale(up));
    }
}
