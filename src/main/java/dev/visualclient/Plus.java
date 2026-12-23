package dev.visualclient;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** Информационные функции Combat и Misc (v37): только показывают и сигналят. */
public final class Plus {
    private static final long START = System.currentTimeMillis();

    private static LivingEntity target;
    private static float targetHealth, ownHealth = -1;
    private static int sinceHit = 1000, combo, kills, enemyWait;
    private static boolean counted, shieldDown, sneaking;
    private static int shotWait, ggWait, playedTicks;
    private static boolean fullWarned, arrowsWarned, elytraWarned, wasDead;
    private static BlockPos deathPos;
    private static net.minecraft.registry.RegistryKey<World> deathWorld;
    private static List<String> cached = new ArrayList<>();
    private static long cachedAt;
    private static double reach, lastX, lastZ, speed;
    private static float damage;
    private static long markerUntil, damageUntil;

    public static void init() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (player == mc.player && entity instanceof LivingEntity le && le.isAlive()) {
                if (le != target) counted = false;
                target = le;
                targetHealth = le.getHealth();
                sinceHit = 0;
                reach = player.getEyePos().distanceTo(hit != null ? hit.getPos()
                        : le.getBoundingBox().getCenter());
            }
            return ActionResult.PASS;
        });
    }

    private static void sound(MinecraftClient mc, String id, float pitch) {
        mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvent.of(Identifier.of("minecraft", id)), pitch));
    }

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        boolean sneak = p != null && !Panic.on && Module.TOGGLE_SNEAK.enabled && mc.currentScreen == null;
        if (sneak) mc.options.sneakKey.setPressed(true);
        else if (sneaking) mc.options.sneakKey.setPressed(false);
        sneaking = sneak;

        if (p == null || mc.world == null || Panic.on) {
            target = null;
            ownHealth = -1;
            combo = 0;
            return;
        }

        double dx = p.getX() - lastX, dz = p.getZ() - lastZ;
        speed = Math.sqrt(dx * dx + dz * dz) * 20;
        lastX = p.getX();
        lastZ = p.getZ();

        float health = p.getHealth();
        if (!p.isAlive() || (ownHealth >= 0 && health < ownHealth)) combo = 0;
        ownHealth = health;

        if (sinceHit < 1000) sinceHit++;
        if (target != null) {
            float now = target.getHealth();
            // Удар прошёл: цель получила урон в течение полусекунды после нашего клика.
            if (sinceHit <= 10 && (target.hurtTime >= 9 || now < targetHealth)) {
                combo++;
                markerUntil = System.currentTimeMillis() + 250;
                if (now < targetHealth) {
                    damage = targetHealth - now;
                    damageUntil = System.currentTimeMillis() + 1200;
                }
                targetHealth = now;
                sinceHit = 11;
            }
            if (!counted && sinceHit <= 60 && (now <= 0 || target.isDead())) {
                kills++;
                counted = true;
                if (Module.AUTO_GG.enabled && ggWait == 0 && target instanceof PlayerEntity
                        && mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler().sendChatMessage("gg");
                    ggWait = 200;
                }
            }
            if (sinceHit > 100) {
                target = null;
                combo = 0;
            }
        }

        if (enemyWait > 0) enemyWait--;
        if (Module.ENEMY_ALERT.enabled && enemyWait == 0) {
            float range = Config.opt("enemy.range", 12);
            for (PlayerEntity other : mc.world.getPlayers()) {
                String name = other.getName().getString();
                if (other == p || !other.isAlive() || other.isSpectator() || Config.isWhitelisted(name)
                        || p.distanceTo(other) > range) continue;
                p.sendMessage(Text.literal("§cРядом игрок: §f" + name + " §7" + Math.round(p.distanceTo(other)) + " м"), true);
                sound(mc, "block.note_block.pling", 1.6f);
                enemyWait = 100;
                break;
            }
        }

        boolean down = p.getItemCooldownManager().isCoolingDown(new ItemStack(Items.SHIELD));
        if (Module.SHIELD_ALERT.enabled && down && !shieldDown) {
            p.sendMessage(Text.literal("§cВаш щит выбили!"), true);
            sound(mc, "item.shield.break", 1f);
        }
        shieldDown = down;

        if (ggWait > 0) ggWait--;
        alerts(mc, p);
        deathGps(mc, p);
    }

    private static void warn(MinecraftClient mc, String text) {
        mc.player.sendMessage(Text.literal(text), true);
        sound(mc, "block.note_block.pling", 1f);
    }

    /** Каждое предупреждение звучит один раз и взводится снова, когда причина пропала. */
    private static void alerts(MinecraftClient mc, ClientPlayerEntity p) {
        if (shotWait > 0) shotWait--;
        if (Module.EFFECT_ALERT.enabled && shotWait == 0) {
            for (var effect : p.getStatusEffects()) {
                int left = effect.getDuration();
                if (effect.isInfinite() || left > 200 || left <= 180) continue;
                warn(mc, "§eЗаканчивается: " + effect.getEffectType().value().getName().getString());
                shotWait = 40;
                break;
            }
        }

        boolean full = true;
        for (int i = 0; i < 36; i++) {
            if (p.getInventory().getStack(i).isEmpty()) {
                full = false;
                break;
            }
        }
        if (Module.INV_FULL.enabled && full && !fullWarned) warn(mc, "§eИнвентарь заполнен");
        fullWarned = full;

        ItemStack hand = p.getMainHandStack();
        boolean low = (hand.isOf(Items.BOW) || hand.isOf(Items.CROSSBOW))
                && count(p, Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW) <= 8;
        if (Module.ARROW_ALERT.enabled && low && !arrowsWarned) warn(mc, "§cМало стрел!");
        arrowsWarned = low;

        ItemStack chest = p.getEquippedStack(EquipmentSlot.CHEST);
        boolean broken = p.isGliding() && chest.isOf(Items.ELYTRA)
                && chest.getMaxDamage() - chest.getDamage() < chest.getMaxDamage() / 10;
        if (Module.ELYTRA_ALERT.enabled && broken && !elytraWarned) warn(mc, "§cЭлитра почти сломана!");
        elytraWarned = broken;

        // 72000 тиков: один час игры.
        if (++playedTicks % 72000 == 0 && Module.BREAK_REMIND.enabled) warn(mc, "§bПрошёл час. Сделайте перерыв!");
    }

    private static void deathGps(MinecraftClient mc, ClientPlayerEntity p) {
        boolean dead = !p.isAlive();
        if (dead && !wasDead) {
            deathPos = p.getBlockPos();
            deathWorld = mc.world.getRegistryKey();
        } else if (!dead && deathPos != null) {
            // Метка ставится только в том же измерении и если возродились не на месте смерти.
            if (mc.world.getRegistryKey() == deathWorld) {
                if (Module.DEATH_GPS.enabled && p.squaredDistanceTo(deathPos.getX(), p.getY(), deathPos.getZ()) > 25) {
                    Gps.set(deathPos.getX(), deathPos.getZ());
                }
                deathPos = null;
            }
        }
        wasDead = dead;
    }

    private static int count(ClientPlayerEntity p, Item... items) {
        int n = 0;
        for (int i = 0; i <= 36; i++) {
            ItemStack s = i == 36 ? p.getOffHandStack() : p.getInventory().getStack(i);
            for (Item item : items) if (s.isOf(item)) n += s.getCount();
        }
        return n;
    }

    private static List<String> collect(MinecraftClient mc, ClientPlayerEntity p) {
        List<String> lines = new ArrayList<>();
        BlockPos pos = p.getBlockPos();
        if (Module.COMBO.enabled) lines.add("Комбо: " + combo);
        if (Module.REACH_INFO.enabled) lines.add(String.format("Дистанция удара: %.2f", reach));
        if (Module.KILL_COUNT.enabled) lines.add("Убийства: " + kills);
        if (Module.PVP_COUNT.enabled) {
            lines.add("Тотемы: " + count(p, Items.TOTEM_OF_UNDYING)
                    + "  Гэпплы: " + count(p, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE));
            lines.add("Жемчуг: " + count(p, Items.ENDER_PEARL)
                    + "  Стрелы: " + count(p, Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW));
        }
        if (Module.SPEEDOMETER.enabled) lines.add(String.format("Скорость: %.1f б/с", speed));
        if (Module.SESSION.enabled) {
            long s = (System.currentTimeMillis() - START) / 1000;
            lines.add(String.format("В игре: %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60));
        }
        if (Module.MEMORY.enabled) {
            Runtime r = Runtime.getRuntime();
            lines.add("Память: " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " МБ");
        }
        if (Module.BIOME.enabled) {
            lines.add("Биом: " + mc.world.getBiome(pos).getKey().map(k -> k.getValue().getPath()).orElse("?"));
        }
        if (Module.LIGHT.enabled) lines.add("Свет блоков: " + mc.world.getLightLevel(LightType.BLOCK, pos));
        if (Module.GAME_DAY.enabled) {
            long t = mc.world.getTimeOfDay();
            long day = t % 24000;
            lines.add(String.format("День %d, %02d:%02d", t / 24000 + 1, (day / 1000 + 6) % 24, day % 1000 * 60 / 1000));
        }
        if (Module.NETHER_POS.enabled) {
            if (mc.world.getRegistryKey() == World.NETHER) {
                lines.add("Обычный мир: " + pos.getX() * 8 + " " + pos.getZ() * 8);
            } else if (mc.world.getRegistryKey() == World.OVERWORLD) {
                lines.add("Ад: " + Math.floorDiv(pos.getX(), 8) + " " + Math.floorDiv(pos.getZ(), 8));
            }
        }
        if (Module.FREE_SLOTS.enabled) {
            int free = 0;
            for (int i = 0; i < 36; i++) if (p.getInventory().getStack(i).isEmpty()) free++;
            lines.add("Свободно ячеек: " + free);
        }
        if (Module.BLOCK_INFO.enabled && mc.crosshairTarget instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            lines.add("Блок: " + mc.world.getBlockState(hit.getBlockPos()).getBlock().getName().getString());
        }
        if (Module.ARMOR_DUR.enabled) {
            EquipmentSlot[] parts = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            String[] names = {"Шлем", "Нагрудник", "Поножи", "Ботинки"};
            for (int i = 0; i < 4; i++) {
                ItemStack s = p.getEquippedStack(parts[i]);
                if (!s.isDamageable()) continue;
                lines.add(names[i] + ": " + (s.getMaxDamage() - s.getDamage()) * 100 / s.getMaxDamage() + "%");
            }
        }
        if (Module.ONLINE.enabled && mc.getNetworkHandler() != null) {
            lines.add("Онлайн: " + mc.getNetworkHandler().getPlayerList().size());
        }
        More.lines(mc, p, lines);
        Sense.lines(mc, p, lines);
        return lines;
    }

    /** Строки включённых функций одним окном. */
    public static void panel(DrawContext ctx, MinecraftClient mc, Module m) {
        ClientPlayerEntity p = mc.player;
        // Строки собираются 10 раз в секунду, а не каждый кадр: меньше мусора в памяти.
        long time = System.currentTimeMillis();
        if (time - cachedAt >= 100) {
            cachedAt = time;
            cached = collect(mc, p);
        }
        List<String> lines = new ArrayList<>(cached);
        if (lines.isEmpty()) {
            if (!(mc.currentScreen instanceof dev.visualclient.gui.HudEditorScreen)) {
                m.width = 0;
                m.height = 0;
                return;
            }
            lines.add("InfoPanel");
        }
        int w = 0;
        for (String line : lines) w = Math.max(w, mc.textRenderer.getWidth(line));
        m.width = w + 12;
        m.height = lines.size() * 11 + 7;
        int x = Hud.clampX(ctx, m), y = Hud.clampY(ctx, m);
        Ui.panel(ctx, x, y, m.width, m.height);
        for (int i = 0; i < lines.size(); i++) {
            ctx.drawTextWithShadow(mc.textRenderer, lines.get(i), x + 6, y + 5 + i * 11, 0xFFFFFFFF);
        }
    }

    /** Элементы вокруг прицела. */
    public static void overlay(DrawContext ctx, MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (mc.currentScreen != null) return;
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
        long now = System.currentTimeMillis();
        if (Module.HIT_MARKER.enabled && now < markerUntil) {
            for (int i = 3; i < 7; i++) {
                ctx.fill(cx - i, cy - i, cx - i + 1, cy - i + 1, 0xFFFFFFFF);
                ctx.fill(cx + i, cy - i, cx + i + 1, cy - i + 1, 0xFFFFFFFF);
                ctx.fill(cx - i, cy + i, cx - i + 1, cy + i + 1, 0xFFFFFFFF);
                ctx.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, 0xFFFFFFFF);
            }
        }
        if (Module.COOLDOWN_BAR.enabled) {
            float k = p.getAttackCooldownProgress(0f);
            if (k < 1f) {
                ctx.fill(cx - 10, cy + 10, cx + 10, cy + 12, 0x80000000);
                ctx.fill(cx - 10, cy + 10, cx - 10 + Math.round(20 * k), cy + 12, Config.accent());
            }
        }
        if (Module.DAMAGE_NUM.enabled && now < damageUntil) {
            ctx.drawTextWithShadow(mc.textRenderer, String.format("-%.1f", damage), cx + 12, cy - 12, 0xFFFF5555);
        }
        if (Module.TARGET_ARMOR.enabled && mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof PlayerEntity other) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                    EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
            for (int i = 0; i < slots.length; i++) {
                ItemStack s = other.getEquippedStack(slots[i]);
                if (s.isEmpty()) continue;
                ctx.drawItem(s, cx - 45 + i * 18, cy + 18);
                ctx.drawStackOverlay(mc.textRenderer, s, cx - 45 + i * 18, cy + 18);
            }
        }
    }
}
