package dev.visualclient.mixin;

import dev.visualclient.Freecam;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Freecam: пока летает камера, персонаж не получает команд движения. */
@Mixin(KeyboardInput.class)
public abstract class FreecamInputMixin extends Input {
    @Inject(method = "tick", at = @At("TAIL"))
    private void visualclient$still(CallbackInfo ci) {
        if (!Freecam.active) return;
        this.playerInput = PlayerInput.DEFAULT;
        this.movementVector = Vec2f.ZERO;
    }
}
