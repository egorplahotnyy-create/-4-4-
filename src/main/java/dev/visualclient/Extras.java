package dev.visualclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;

/** Дополнительные функции Combat и Misc. */
public final class Extras {
    private static int ticks, alertWait, fishWait, rocketRestore = -1, lastSlot = -1, lastHurt;
    private static Item lastItem;
    private static boolean wasAlive = true, recast, jumping, walking, swimming, hadSpare;

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.interactionManager == null || Panic.on) {
            lastSlot = -1;
            recast = false;
            return;
        }
        ticks++;
        if (rocketRestore >= 0) {
            p.getInventory().setSelectedSlot(rocketRestore);
            rocketRestore = -1;
        }
        deathCoords(p);
        hitSound(mc);
        alerts(mc, p);
        antiAfk(mc, p);
        movement(mc, p);
        totemAlert(mc, p);
        targetInfo(mc, p);
        if (mc.currentScreen != null || !p.isAlive()) {
            lastSlot = -1;
            return;
        }
        autoFish(mc, p);
        refill(mc, p);
    }

    private static void sound(MinecraftClient mc, String id, float pitch) {
        mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvent.of(Identifier.of("minecraft", id)), pitch));
    }

    private static void deathCoords(ClientPlayerEntity p) {
        boolean alive = p.isAlive();
        if (Module.DEATH_COORDS.enabled && wasAlive && !alive) {
            p.sendMessage(Text.literal("§cВы погибли: §f" + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ()), false);
        }
        wasAlive = alive;
    }

    private static void hitSound(MinecraftClient mc) {
        int hurt = mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity le
                ? le.hurtTime : 0;
        if (Module.HIT_SOUND.enabled && hurt > lastHurt && mc.player.handSwinging) {
            sound(mc, "entity.experience_orb.pickup", 1.4f);
        }
        lastHurt = hurt;
    }

    private static void alerts(MinecraftClient mc, ClientPlayerEntity p) {
        if (alertWait > 0) {
            alertWait--;
            return;
        }
        String msg = null;
        if (Module.LOW_HP.enabled && p.isAlive() && p.getHealth() <= Config.opt("lowhp.hp", 8)) {
            msg = "§cМало здоровья!";
        } else if (Module.ARMOR_ALERT.enabled) {
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                if (worn(p.getEquippedStack(s))) msg = "§eБроня почти сломана!";
            }
        }
        if (msg == null && Module.TOOL_ALERT.enabled && worn(p.getMainHandStack())) msg = "§eПредмет в руке почти сломан!";
        if (msg != null) {
            p.sendMessage(Text.literal(msg), true);
            sound(mc, "block.note_block.pling", 0.8f);
            alertWait = 100;
        }
    }

    /** Осталось меньше 10% прочности. */
    private static boolean worn(ItemStack s) {
        return s.isDamageable() && s.getMaxDamage() - s.getDamage() < s.getMaxDamage() / 10;
    }

    /** Раз в 40 секунд один прыжок. */
    private static void antiAfk(MinecraftClient mc, ClientPlayerEntity p) {
        if (jumping) {
            mc.options.jumpKey.setPressed(false);
            jumping = false;
        } else if (Module.ANTI_AFK.enabled && ticks % 800 == 0 && mc.currentScreen == null && p.isOnGround()) {
            mc.options.jumpKey.setPressed(true);
            jumping = true;
        }
    }

    /** AutoWalk и AutoSwim. Клавиши отпускаются только если нажали их мы. */
    private static void movement(MinecraftClient mc, ClientPlayerEntity p) {
        boolean walk = Module.AUTO_WALK.enabled && mc.currentScreen == null;
        if (walk) mc.options.forwardKey.setPressed(true);
        else if (walking) mc.options.forwardKey.setPressed(false);
        walking = walk;
        boolean swim = Module.AUTO_SWIM.enabled && mc.currentScreen == null && p.isTouchingWater();
        if (swim) mc.options.jumpKey.setPressed(true);
        else if (swimming) mc.options.jumpKey.setPressed(false);
        swimming = swim;
    }

    private static void totemAlert(MinecraftClient mc, ClientPlayerEntity p) {
        if (ticks % 10 != 0) return;
        int count = p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) ? 1 : 0;
        for (int i = 0; i < 36; i++) {
            if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) count++;
        }
        if (Module.TOTEM_ALERT.enabled && hadSpare && count == 1) {
            p.sendMessage(Text.literal("§cОстался последний тотем!"), true);
            sound(mc, "block.note_block.pling", 0.6f);
        }
        hadSpare = count > 1;
    }

    private static void targetInfo(MinecraftClient mc, ClientPlayerEntity p) {
        if (!Module.TARGET_INFO.enabled || ticks % 5 != 0) return;
        if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity le) {
            p.sendMessage(Text.literal(String.format("%s  §c%.1f HP  §7%.1f м",
                    le.getName().getString(), le.getHealth(), p.distanceTo(le))), true);
        }
    }

    /** Подсекает, когда поплавок резко уходит под воду, и забрасывает снова. */
    private static void autoFish(MinecraftClient mc, ClientPlayerEntity p) {
        if (fishWait > 0) fishWait--;
        if (!Module.AUTO_FISH.enabled || !p.getMainHandStack().isOf(Items.FISHING_ROD)) {
            recast = false;
            return;
        }
        if (fishWait > 0) return;
        if (recast) {
            recast = false;
            if (p.fishHook == null) {
                mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
                fishWait = 40;
            }
        } else if (p.fishHook != null && p.fishHook.isTouchingWater() && p.fishHook.getVelocity().y < -0.15) {
            mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
            recast = true;
            fishWait = 20;
        }
    }

    /** Когда стак в руке закончился, переносит такой же из инвентаря. */
    private static void refill(MinecraftClient mc, ClientPlayerEntity p) {
        PlayerInventory inv = p.getInventory();
        int slot = inv.getSelectedSlot();
        ItemStack now = inv.getStack(slot);
        if (Module.REFILL.enabled && slot == lastSlot && lastItem != null && now.isEmpty()
                && p.currentScreenHandler == p.playerScreenHandler) {
            for (int i = 9; i < 36; i++) {
                if (!inv.getStack(i).isOf(lastItem)) continue;
                mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, i, slot, SlotActionType.SWAP, p);
                break;
            }
        }
        lastSlot = slot;
        lastItem = now.isEmpty() ? null : now.getItem();
    }

    /** Бинд: взять предмет во вторую руку из любого слота. */
    public static void toOffhand(MinecraftClient mc, Item item) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || p.currentScreenHandler != p.playerScreenHandler) return;
        if (p.getOffHandStack().isOf(item)) return;
        for (int i = 0; i < 36; i++) {
            if (!p.getInventory().getStack(i).isOf(item)) continue;
            mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, i < 9 ? 36 + i : i, 40, SlotActionType.SWAP, p);
            return;
        }
        p.sendMessage(Text.literal("§cНужный предмет не найден"), true);
    }

    /** Бинд: фейерверк из хотбара во время полёта на элитрах. */
    public static void firework(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || !p.isGliding() || rocketRestore >= 0) return;
        for (int i = 0; i < 9; i++) {
            if (!p.getInventory().getStack(i).isOf(Items.FIREWORK_ROCKET)) continue;
            rocketRestore = p.getInventory().getSelectedSlot();
            p.getInventory().setSelectedSlot(i);
            mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
            return;
        }
        p.sendMessage(Text.literal("§cФейерверков в хотбаре нет"), true);
    }
}
