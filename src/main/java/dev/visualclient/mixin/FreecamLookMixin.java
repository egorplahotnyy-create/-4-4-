package dev.visualclient.mixin;

import dev.visualclient.Freecam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Freecam: мышь крутит камеру, а не персонажа. */
@Mixin(Entity.class)
public class FreecamLookMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void visualclient$look(double dx, double dy, CallbackInfo ci) {
        if (!Freecam.active || (Object) this != MinecraftClient.getInstance().player) return;
        Freecam.look(dx, dy);
        ci.cancel();
    }
}
