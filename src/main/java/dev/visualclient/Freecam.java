package dev.visualclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.Perspective;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Freecam: от игрока отлетает только камера, как в режиме наблюдателя. Персонаж стоит на месте.
 * Работает только в одиночной игре.
 */
public final class Freecam {
    public static final float[] SPEEDS = {0.1f, 0.2f, 0.4f, 0.7f, 1.0f, 2.0f};

    public static boolean active;
    public static Vec3d pos = Vec3d.ZERO;
    public static float yaw, pitch;
    private static Perspective previous;
    private static long lastFrame;

    public static void tick(MinecraftClient mc) {
        boolean want = Module.FREECAM.enabled && mc.player != null && mc.player.isAlive();
        if (want && !mc.isInSingleplayer()) {
            Module.FREECAM.enabled = false;
            mc.player.sendMessage(Text.literal("§cFreecam работает только в одиночной игре"), false);
            want = false;
        }
        if (want && !active) {
            pos = mc.player.getEyePos();
            yaw = mc.player.getYaw();
            pitch = mc.player.getPitch();
            previous = mc.options.getPerspective();
            lastFrame = System.nanoTime();
            active = true;
        } else if (!want && active) {
            active = false;
            mc.options.setPerspective(previous);
        }
        // Вид от третьего лица нужен, чтобы было видно своего персонажа и не было руки перед камерой.
        if (active) mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
    }

    /** Движение считается каждый кадр, поэтому камера летит плавно. */
    public static void frame(MinecraftClient mc) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1.0e9f);
        lastFrame = now;
        if (mc.currentScreen != null) return;
        GameOptions o = mc.options;
        double forward = axis(o.forwardKey.isPressed(), o.backKey.isPressed());
        double side = axis(o.leftKey.isPressed(), o.rightKey.isPressed());
        double up = axis(o.jumpKey.isPressed(), o.sneakKey.isPressed());
        double r = Math.toRadians(yaw);
        Vec3d move = new Vec3d(-Math.sin(r) * forward + Math.cos(r) * side, up,
                Math.cos(r) * forward + Math.sin(r) * side);
        if (move.lengthSquared() < 1.0e-6) return;
        // 0.1 в настройках соответствует 10 блокам в секунду, с клавишей спринта вдвое быстрее.
        double speed = Config.freecamSpeed * 100.0 * (o.sprintKey.isPressed() ? 2 : 1);
        pos = pos.add(move.normalize().multiply(speed * dt));
    }

    private static double axis(boolean plus, boolean minus) {
        return (plus ? 1 : 0) - (minus ? 1 : 0);
    }

    public static void look(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = MathHelper.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
    }

    public static void nextSpeed() {
        int i = 0;
        while (i < SPEEDS.length && SPEEDS[i] <= Config.freecamSpeed + 0.001f) i++;
        Config.setFreecamSpeed(SPEEDS[i % SPEEDS.length]);
    }

    /** Панель сверху по центру: режим и скорость. */
    public static void render(DrawContext ctx, MinecraftClient mc) {
        if (!active) return;
        String title = "FREECAM";
        String hint = "WASD, Space/Shift, спринт: быстрее";
        String speed = String.format(java.util.Locale.ROOT, "Скорость x%.1f", Config.freecamSpeed / 0.1f);
        int w = Math.max(mc.textRenderer.getWidth(hint), mc.textRenderer.getWidth(speed)) + 20;
        int x = (ctx.getScaledWindowWidth() - w) / 2, y = 4;
        Ui.panel(ctx, x, y, w, 44);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, title, x + w / 2, y + 6, 0xFFFFD35A);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, hint, x + w / 2, y + 18, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, speed, x + w / 2, y + 29, 0xFFB4B4C0);
    }
}
