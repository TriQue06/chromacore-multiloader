package net.trique.strangerdepths.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.util.HandPosition;

/** Where the head of a charging Celestine Hammer is seen, which differs between your own eyes and everyone else's. */
public final class HammerView {

    private HammerView() {
    }

    public static Vec3 head(LivingEntity user, InteractionHand hand) {
        double side = HandPosition.side(user, hand);
        Minecraft mc = Minecraft.getInstance();
        if (mc.getCameraEntity() == user && mc.options.getCameraType().isFirstPerson()) {
            return HandPosition.fromEyes(user, 0.75, 0.2 * side, -0.1);
        }
        // raised over the shoulder: it turns with the body and does not follow the look up and down
        Vec3 forward = Vec3.directionFromRotation(0.0F, user.yBodyRot);
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        double size = user.getScale();
        return user.getEyePosition()
                .add(forward.scale(-0.32 * size))
                .add(right.scale(0.45 * side * size))
                .add(0.0, 0.65 * size, 0.0);
    }
}
