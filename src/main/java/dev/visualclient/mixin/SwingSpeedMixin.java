package dev.visualclient.mixin;

import dev.visualclient.Config;
import dev.visualclient.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** SwingAnim: скорость взмаха своей руки. Меняется только картинка у вас, перезарядка удара прежняя. */
@Mixin(LivingEntity.class)
public class SwingSpeedMixin {
    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true)
    private void visualclient$speed(CallbackInfoReturnable<Integer> cir) {
        if (!Module.SWING_ANIM.enabled || (Object) this != MinecraftClient.getInstance().player) return;
        float speed = Math.max(25f, Config.opt("swing.speed", 100));
        cir.setReturnValue(Math.max(1, Math.round(cir.getReturnValue() * 100f / speed)));
    }
}
