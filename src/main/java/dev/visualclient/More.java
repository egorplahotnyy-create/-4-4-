package dev.visualclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Функции v40. AutoClicker и AutoMine действуют только в одиночной игре. */
public final class More {
    private static final Map<Item, Integer> counts = new HashMap<>();
    private static double clicks;
    private static boolean mining, hadTotem, remindTotem;
    private static long lastDayTime = -1;

    private static void warn(MinecraftClient mc, String text, String sound) {
        mc.player.sendMessage(Text.literal(text), true);
        mc.getSoundManager().play(PositionedSoundInstance.master(
                SoundEvent.of(Identifier.of("minecraft", sound)), 1f));
    }

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        boolean play = p != null && mc.world != null && !Panic.on && mc.currentScreen == null && p.isAlive();

        boolean mine = play && Module.AUTO_MINE.enabled && mc.isInSingleplayer()
                && mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.BLOCK;
        if (mine) mc.options.attackKey.setPressed(true);
        else if (mining) mc.options.attackKey.setPressed(false);
        mining = mine;

        if (p == null || mc.world == null || Panic.on) {
            counts.clear();
            hadTotem = false;
            lastDayTime = -1;
            return;
        }

        // Клики идут, пока зажата кнопка атаки и под прицелом не блок (чтобы не мешать копать).
        if (play && Module.AUTO_CLICKER.enabled && mc.isInSingleplayer() && mc.options.attackKey.isPressed()
                && (mc.crosshairTarget == null || mc.crosshairTarget.getType() != HitResult.Type.BLOCK)) {
            clicks += Config.opt("clicker.cps", 8) / 20.0;
            InputUtil.Key key = InputUtil.fromTranslationKey(mc.options.attackKey.getBoundKeyTranslationKey());
            for (; clicks >= 1; clicks--) KeyBinding.onKeyPressed(key);
        } else {
            clicks = 0;
        }

        boolean totem = p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
        // Тотем пропал из руки, а здоровья почти нет: значит он сработал.
        if (Module.TOTEM_USED.enabled && hadTotem && !totem && p.isAlive() && p.getHealth() <= 2f) {
            warn(mc, "§cТотем сработал!", "block.note_block.bell");
        }
        hadTotem = totem;

        boolean forgot = !totem && has(p, Items.TOTEM_OF_UNDYING) && p.getHealth() <= 10f;
        if (Module.TOTEM_REMIND.enabled && forgot && !remindTotem) {
            warn(mc, "§eВозьмите тотем в левую руку", "block.note_block.pling");
        }
        remindTotem = forgot;

        pickups(mc, p);

        long day = mc.world.getTimeOfDay() % 24000;
        if (Module.SUNSET_ALERT.enabled && lastDayTime >= 0 && lastDayTime < 12500 && day >= 12500) {
            warn(mc, "§6Темнеет: скоро появятся мобы", "block.note_block.chime");
        }
        lastDayTime = day;
    }

    private static boolean has(ClientPlayerEntity p, Item item) {
        for (int i = 0; i < 36; i++) if (p.getInventory().getStack(i).isOf(item)) return true;
        return false;
    }

    /** Сообщает, чего в инвентаре стало больше. При открытых окнах только запоминает. */
    private static void pickups(MinecraftClient mc, ClientPlayerEntity p) {
        Map<Item, Integer> now = new HashMap<>();
        for (int i = 0; i < 36; i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (!s.isEmpty()) now.merge(s.getItem(), s.getCount(), Integer::sum);
        }
        if (Module.PICKUP.enabled && mc.currentScreen == null && !counts.isEmpty()) {
            for (var e : now.entrySet()) {
                int added = e.getValue() - counts.getOrDefault(e.getKey(), 0);
                if (added > 0) {
                    p.sendMessage(Text.literal("§a+" + added + " §f"
                            + new ItemStack(e.getKey()).getName().getString()), true);
                    break;
                }
            }
        }
        counts.clear();
        counts.putAll(now);
    }

    /** Строки для InfoPanel. */
    public static void lines(MinecraftClient mc, ClientPlayerEntity p, List<String> lines) {
        BlockPos pos = p.getBlockPos();
        if (Module.CHUNK.enabled) {
            lines.add("Чанк: " + (pos.getX() >> 4) + " " + (pos.getZ() >> 4)
                    + "  внутри: " + (pos.getX() & 15) + " " + (pos.getZ() & 15));
        }
        if (Module.DARK_WARN.enabled && mc.world.getLightLevel(LightType.BLOCK, pos) == 0) {
            lines.add("Нет света от блоков: возможны мобы");
        }
        ItemStack hand = p.getMainHandStack();
        if (Module.TOOL_DUR.enabled && hand.isDamageable()) {
            lines.add("Прочность в руке: " + (hand.getMaxDamage() - hand.getDamage()) + " / " + hand.getMaxDamage());
        }
        if (Module.ITEM_TOTAL.enabled && !hand.isEmpty()) {
            int total = 0;
            for (int i = 0; i < 36; i++) {
                ItemStack s = p.getInventory().getStack(i);
                if (s.isOf(hand.getItem())) total += s.getCount();
            }
            lines.add("Всего таких предметов: " + total);
        }
        if (Module.DATE.enabled) lines.add("Дата: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
    }

    /** Подсказки у прицела. */
    public static void overlay(DrawContext ctx, MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (mc.currentScreen != null) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        int cx = w / 2, cy = h / 2;
        LivingEntity target = mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity le ? le : null;

        if (Module.CRIT_HINT.enabled && target != null && !p.isOnGround() && p.getVelocity().y < 0
                && !p.isTouchingWater() && !p.isClimbing() && !p.isSprinting()
                && p.getAttackCooldownProgress(0f) > 0.9f) {
            ctx.drawCenteredTextWithShadow(mc.textRenderer, "КРИТ", cx, cy - 20, 0xFFFFD35A);
        }
        if (Module.SHIELD_HINT.enabled && target != null && target.isBlocking()) {
            ctx.drawCenteredTextWithShadow(mc.textRenderer, "ЩИТ", cx, cy - 30, 0xFF66CCFF);
        }
        if (Module.TARGET_BAR.enabled && target != null) {
            float k = Math.max(0f, Math.min(1f, target.getHealth() / target.getMaxHealth()));
            ctx.fill(cx - 20, cy + 40, cx + 20, cy + 43, 0x90000000);
            ctx.fill(cx - 20, cy + 40, cx - 20 + Math.round(40 * k), cy + 43,
                    k > 0.5f ? 0xFF55E080 : k > 0.25f ? 0xFFFFC857 : 0xFFFF5566);
        }
        if (Module.HURT_FLASH.enabled && p.hurtTime > 0) {
            int color = (Math.min(10, p.hurtTime) * 14 << 24) | 0xFF2030;
            ctx.fill(0, 0, w, 6, color);
            ctx.fill(0, h - 6, w, h, color);
            ctx.fill(0, 6, 6, h - 6, color);
            ctx.fill(w - 6, 6, w, h - 6, color);
        }
    }
}
