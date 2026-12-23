package dev.visualclient.mixin;

import dev.visualclient.Freecam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Freecam: ставит камеру в свою точку. */
@Mixin(Camera.class)
public abstract class FreecamCameraMixin {
    @Shadow protected abstract void setPos(Vec3d pos);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void visualclient$freecam(CallbackInfo ci) {
        if (!Freecam.active) return;
        Freecam.frame(MinecraftClient.getInstance());
        setRotation(Freecam.yaw, Freecam.pitch);
        setPos(Freecam.pos);
    }
}
