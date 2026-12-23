package dev.visualclient.mixin;

import dev.visualclient.Config;
import dev.visualclient.Module;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * SwingAnim: предмет в руке меньше, а при ударе уходит вперёд и вращается (3D).
 * Оба метода стабильны между версиями; require = 0, чтобы при смене имён игра не падала.
 */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Shadow
    protected abstract void renderArmHoldingItem(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                                                 float equipProgress, float swingProgress, Arm arm);

    @Inject(method = "applyEquipOffset", at = @At("TAIL"), require = 0)
    private void visualclient$smaller(MatrixStack matrices, Arm arm, float equipProgress, CallbackInfo ci) {
        float k = Module.SWING_ANIM.enabled ? Config.swingScale / 100f : 1f;
        if (Module.VIEW_MODEL.enabled) k *= Config.vm[3] / 10f;
        if (Module.VIEW_MODEL.enabled) {
            float side = arm == Arm.RIGHT ? 1f : -1f;
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Config.opt("vm.rx", 0)));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * Config.opt("vm.ry", 0)));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * Config.opt("vm.rz", 0)));
        }
        matrices.scale(k, k, k);
    }

    /** Сдвиг всей руки (и пустой тоже): ViewModel и гребки при плавании в режиме 3D. */
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void visualclient$push(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
                                   float swing, ItemStack item, float equip, MatrixStack matrices,
                                   OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.push();
        float side = (hand == Hand.MAIN_HAND) == (player.getMainArm() == Arm.RIGHT) ? 1f : -1f;
        if (Module.VIEW_MODEL.enabled) {
            matrices.translate(side * Config.vm[0] * 0.08f, Config.vm[1] * 0.08f, -Config.vm[2] * 0.08f);
        }
        // 3D руки: вместе с предметом рисуется сама рука игрока с его скином.
        if (Module.SWING_ANIM.enabled && Config.opt("swing.hands", 0) > 0.5f && !item.isEmpty()
                && !player.isUsingItem() && !player.isInvisible()
                && !item.contains(net.minecraft.component.DataComponentTypes.MAP_ID)) {
            matrices.push();
            renderArmHoldingItem(matrices, queue, light, equip, swing,
                    hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite());
            matrices.pop();
        }
        if (Module.LOW_SHIELD.enabled && item.isOf(net.minecraft.item.Items.SHIELD)) {
            matrices.translate(0f, -0.25f, 0f);
        }
        if (Module.SWING_ANIM.enabled && Config.swingMode == 3 && player.isSwimming()) {
            float t = (player.age + tickProgress) * 0.35f;
            matrices.translate(side * 0.18f * MathHelper.sin(t), 0.08f * MathHelper.cos(t), -0.2f * MathHelper.cos(t));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 25f * MathHelper.sin(t)));
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void visualclient$pop(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
                                  float swing, ItemStack item, float equip, MatrixStack matrices,
                                  OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.pop();
    }

    @Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true, require = 0)
    private void visualclient$swing(MatrixStack matrices, Arm arm, float swingProgress, CallbackInfo ci) {
        if (!Module.SWING_ANIM.enabled) return;
        ci.cancel();
        if (swingProgress <= 0f) return;

        float side = arm == Arm.RIGHT ? 1f : -1f;
        float s = MathHelper.clamp(swingProgress, 0f, 1f);
        float arc = MathHelper.sin(s * MathHelper.PI);
        float ease = s * s * (3f - 2f * s);
        float angle = ease * 360f;

        float p = Config.opt("swing.power", 100) / 100f;
        // fast растёт резко в начале удара: так взмах читается чётче.
        float fast = MathHelper.sin(MathHelper.sqrt(s) * MathHelper.PI);
        float a = arc * p, f = fast * p;

        // Режимы с полным оборотом: предмет уходит вперёд и наклоняется к экрану.
        if (Config.swingMode <= 3) {
            matrices.translate(side * 0.10f * a, -0.04f * a, -0.40f * a);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-28f * a));
        }
        switch (Config.swingMode) {
            case 0 -> matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * angle));
            case 1 -> matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * angle));
            case 2 -> matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-angle));
            case 3 -> {
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * 70f * a));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-side * 25f * a));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-55f * a));
            }
            case 4 -> { // Smooth: мягкая дуга
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * 30f * a));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-45f * a));
            }
            case 5 -> { // Slash: косой рубящий удар
                matrices.translate(-side * 0.25f * f, 0.05f * f, -0.15f * f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 60f * f));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-70f * f));
            }
            case 6 -> { // Stab: выпад вперёд
                matrices.translate(-side * 0.12f * f, 0.06f * f, -0.60f * f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-60f * f));
            }
            case 7 -> { // Old: как в 1.7/1.8
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (45f - 20f * a)));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-side * 20f * f));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-80f * f));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * 45f));
            }
            case 9 -> { // 3D Pro: объёмный взмах с разворотом кисти и возвратом по дуге
                float twist = MathHelper.sin(s * MathHelper.TAU) * p;
                matrices.translate(-side * 0.22f * f, 0.12f * twist, -0.35f * a);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * 55f * f));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 40f * twist));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-65f * a));
            }
            default -> { // Push: толчок без вращения
                matrices.translate(0f, 0f, -0.45f * a);
            }
        }
    }
}
