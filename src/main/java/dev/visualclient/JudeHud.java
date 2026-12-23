package dev.visualclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** HUD в тёмном стиле: верхняя панель, окна со списками и уведомления. */
public final class JudeHud {
    private static final int BG = 0x99101014, CHIP = 0x66262630, LINE = 0x14FFFFFF;
    private static final int WHITE = 0xFFF0F0F4, GREY = 0xFF77777F;
    private static final int ACCENT = 0xFFFF5566, RED = 0xFFFF5560, BLUE = 0xFF4FA3FF;
    private static final Identifier LOGO = Identifier.of("visualclient", "textures/gui/hud_logo.png");

    // Значки 7x7
    private static final String[] CLOCK = {"..###..", ".#...#.", "#..#..#", "#..##.#", "#.....#", ".#...#.", "..###.."};
    private static final String[] KEYS = {".#...#.", "#.#.#.#", ".#####.", "..#.#..", ".#####.", "#.#.#.#", ".#...#."};
    private static final String[] FLAME = {"...#...", "..##...", "..###..", ".##.##.", "##...##", "##...##", ".#####."};
    private static final String[] SHIELD = {"#######", "#..#..#", "#..#..#", "#.....#", "#..#..#", ".#...#.", "..###.."};
    private static final String[] AXIS = {"#......", "#......", "#......", "#......", "#...#..", "#.##...", "#######"};
    private static final String[] STAR = {"...#...", "..###..", "#######", ".#####.", "..###..", ".##.##.", "#.....#"};
    private static final String[] SERVER = {"#######", "#.....#", "#######", ".......", "#######", "#.....#", "#######"};
    private static final String[] SIGNAL = {"#####..", ".....#.", "###...#", "...#..#", "##..#.#", "..#.#.#", "#.#.#.#"};
    private static final String[] SCREEN = {"##...##", "#.....#", ".......", ".......", ".......", "#.....#", "##...##"};

    /** Ник, с которым запущена игра (или ник NameProtect). */
    public static String userName(MinecraftClient mc) {
        return Module.NAME_PROTECT.enabled ? Config.npNick : mc.getSession().getUsername();
    }

    // ---------- общие части ----------

    private static void icon(DrawContext c, String[] i, int x, int y, int color) {
        for (int r = 0; r < 7; r++) {
            for (int k = 0; k < 7; k++) {
                if (i[r].charAt(k) == '#') c.fill(x + k, y + r, x + k + 1, y + r + 1, color);
            }
        }
    }

    private static void box(DrawContext c, int x, int y, int w, int h) {
        Ui.rrect(c, x, y, w, h, 5, BG);
    }

    private static void logo(DrawContext c, int x, int y, int size) {
        c.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, x, y, 0f, 0f, size, size, 64, 64, 64, 64);
    }

    private static void head(DrawContext c, MinecraftClient mc, Object player, String name, int x, int y, int size) {
        if (player instanceof AbstractClientPlayerEntity pl && TargetHud.drawSkin(c, pl, x, y, size)) return;
        Ui.rrect(c, x, y, size, size, 2, 0xFF34343E);
        String l = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
        Ui.ctext(c, mc.textRenderer, l, x + size / 2, y + (size - 8) / 2, WHITE);
    }

    // ---------- верхняя панель ----------

    public static void watermark(DrawContext c, MinecraftClient mc, Module m) {
        PlayerListEntry pe = mc.getNetworkHandler() == null ? null
                : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        String name = userName(mc);
        String[] text = {name, Hud.serverAddress(mc), mc.getCurrentFps() + " FPS",
                (pe == null ? 0 : pe.getLatency()) + "ms"};
        int w = 26;
        for (String s : text) w += 8 + 11 + Ui.tw(mc.textRenderer, s) + 6;
        m.width = w;
        m.height = 20;
        int x = Hud.clampX(c, m), y = Hud.clampY(c, m);
        box(c, x, y, w, 20);
        logo(c, x + 3, y, 20);
        Festive.hat(c, x + 4, y + 2);
        int cx = x + 26;
        String[][] icons = {null, SERVER, SCREEN, SIGNAL};
        for (int i = 0; i < text.length; i++) {
            c.fill(cx, y + 4, cx + 1, y + 16, LINE);
            cx += 8;
            if (i == 0) head(c, mc, mc.player, name, cx, y + 6, 8);
            else icon(c, icons[i], cx, y + 6, i == 3 ? 0xFF55E080 : GREY);
            Ui.text(c, mc.textRenderer, text[i], cx + 11, y + 6, WHITE);
            cx += 11 + Ui.tw(mc.textRenderer, text[i]) + 6;
        }
    }

    // ---------- окна со списками ----------

    /** Строка окна: значок (предмет, цветная точка или голова), название, метка, значение справа. */
    private record Row(ItemStack item, int dot, String name, String badge, int badgeColor,
                       String value, int bar, Object head) { }

    private static void list(DrawContext c, MinecraftClient mc, Module m, String title, String[] ic, List<Row> rows) {
        int w = 108;
        for (Row r : rows) {
            int rw = 16 + Ui.tw(mc.textRenderer, r.name) + (r.badge == null ? 0 : Ui.tw(mc.textRenderer, r.badge) + 12)
                    + Ui.tw(mc.textRenderer, r.value) + 34;
            w = Math.max(w, rw);
        }
        m.width = w;
        m.height = 22 + rows.size() * 14 + (rows.isEmpty() ? 0 : 4);
        int x = Hud.clampX(c, m), y = Hud.clampY(c, m);
        box(c, x, y, w, m.height);
        icon(c, ic, x + 8, y + 7, ACCENT);
        Ui.btext(c, mc.textRenderer, title, x + 20, y + 7, WHITE);
        if (rows.isEmpty()) return;
        c.fill(x + 7, y + 20, x + w - 7, y + 21, LINE);
        int ry = y + 24;
        for (Row r : rows) {
            int tx = x + 8;
            if (r.item != null) {
                var mat = c.getMatrices();
                mat.pushMatrix();
                mat.translate(tx, ry + 1);
                mat.scale(0.5f, 0.5f);
                c.drawItem(r.item, 0, 0);
                mat.popMatrix();
                tx += 12;
            } else if (r.dot != 0) {
                Ui.rrect(c, tx + 1, ry + 2, 6, 6, 3, r.dot);
                tx += 12;
            } else if (r.head != null) {
                head(c, mc, r.head, r.name, tx, ry + 1, 8);
                tx += 12;
            }
            Ui.text(c, mc.textRenderer, r.name, tx, ry + 1, WHITE);
            if (r.badge != null) {
                int bx = tx + Ui.tw(mc.textRenderer, r.name) + 5, bw = Ui.tw(mc.textRenderer, r.badge) + 6;
                Ui.rrect(c, bx, ry - 1, bw, 12, 3, Ui.alpha(r.badgeColor, 0x28));
                Ui.text(c, mc.textRenderer, r.badge, bx + 3, ry + 1, r.badgeColor);
            }
            int vw = Ui.tw(mc.textRenderer, r.value) + (r.bar != 0 ? 12 : 8);
            Ui.rrect(c, x + w - 6 - vw, ry - 1, vw, 12, 3, CHIP);
            Ui.text(c, mc.textRenderer, r.value, x + w - 2 - vw, ry + 1, GREY);
            if (r.bar != 0) c.fill(x + w - 10, ry + 1, x + w - 9, ry + 9, r.bar);
            ry += 14;
        }
    }

    private static String mmss(long sec) {
        return String.format("%d:%02d", sec / 60, sec % 60);
    }

    private static int timeColor(long sec) {
        return sec <= 20 ? 0xFFFFB347 : sec <= 40 ? RED : ACCENT;
    }

    private static final ItemStack PEARL = new ItemStack(Items.ENDER_PEARL), BARRIER = new ItemStack(Items.BARRIER);
    private static long pearlStart;
    private static long combatUntil;

    public static void cooldowns(DrawContext c, MinecraftClient mc, Module m) {
        long now = System.currentTimeMillis();
        List<Row> rows = new ArrayList<>();
        ItemStack pearl = PEARL;
        float left = mc.player.getItemCooldownManager().getCooldownProgress(pearl, 0f);
        if (left > 0f) {
            if (pearlStart == 0) pearlStart = now;
            // Игра отдаёт только долю кулдауна, секунды считаем по скорости её убывания.
            long sec = left < 0.999f ? Math.round((now - pearlStart) * left / (1f - left) / 1000.0) : 0;
            rows.add(new Row(pearl, 0, "Ender Pearl", null, 0, mmss(sec), ACCENT, null));
        } else {
            pearlStart = 0;
        }
        // Боевой таймер: локальный отсчёт 30 с после полученного урона рядом с игроком.
        boolean enemyNear = mc.world.getPlayers().stream()
                .anyMatch(p -> p != mc.player && p.squaredDistanceTo(mc.player) < 64);
        if (mc.player.hurtTime > 0 && enemyNear) combatUntil = now + 30_000;
        if (combatUntil > now) {
            rows.add(new Row(BARRIER, 0, "Combat Timer", null, 0,
                    mmss((combatUntil - now) / 1000), RED, null));
        }
        list(c, mc, m, "Cooldowns", CLOCK, rows);
    }

    public static void potions(DrawContext c, MinecraftClient mc, Module m) {
        List<Row> rows = new ArrayList<>();
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            if (!e.shouldShowIcon()) continue;
            long sec = e.getDuration() / 20;
            rows.add(new Row(null, 0xFF000000 | e.getEffectType().value().getColor(), effectName(e), null, 0,
                    e.isInfinite() ? "∞" : mmss(sec), e.isInfinite() ? ACCENT : timeColor(sec), null));
        }
        list(c, mc, m, "Potions", FLAME, rows);
    }

    private static String effectName(StatusEffectInstance e) {
        String[] roman = {"", " II", " III", " IV", " V"};
        int a = e.getAmplifier();
        return e.getEffectType().value().getName().getString()
                + (a >= 0 && a < roman.length ? roman[a] : " " + (a + 1));
    }

    public static void keyBinds(DrawContext c, MinecraftClient mc, Module m) {
        List<Row> rows = new ArrayList<>();
        for (Module f : Module.ALL) {
            if (f.enabled && f.key >= 0 && f != Module.HUD_SCALE) {
                rows.add(new Row(null, 0, f.title, null, 0, Binds.name(f.key), 0, null));
            }
        }
        for (Map.Entry<Integer, String> e : Config.comBinds().entrySet()) {
            rows.add(new Row(null, 0, mc.textRenderer.trimToWidth(e.getValue(), 70), null, 0,
                    Binds.name(e.getKey()), 0, null));
        }
        list(c, mc, m, "Keybinds", KEYS, rows);
    }

    private static final Map<String, Long> STAFF_SEEN = new HashMap<>();

    public static void staff(DrawContext c, MinecraftClient mc, Module m) {
        long now = System.currentTimeMillis();
        List<Row> rows = new ArrayList<>();
        Set<String> online = new HashSet<>();
        for (StaffList.Row s : StaffList.rows(mc)) {
            String nick = s.nick();
            online.add(nick);
            long min = (now - STAFF_SEEN.computeIfAbsent(nick, k -> now)) / 60_000;
            String full = s.label().getString().replace(nick, "").toLowerCase();
            boolean admin = full.contains("adm") || full.contains("админ") || full.contains("owner")
                    || full.contains("владел");
            boolean helper = full.contains("helper") || full.contains("хелпер");
            String badge = s.spectator() ? "SPEC" : admin ? "ADMIN" : helper ? "HELPER" : "MODER";
            int color = s.spectator() ? 0xFFFFD35A : admin ? RED : BLUE;
            Object pl = mc.world.getPlayers().stream()
                    .filter(p -> p.getName().getString().equals(nick)).findFirst().orElse(null);
            rows.add(new Row(null, 0, nick, badge, color, min < 60 ? min + "min" : min / 60 + "h " + min % 60 + "m",
                    0, pl == null ? nick : pl));
        }
        STAFF_SEEN.keySet().retainAll(online);
        list(c, mc, m, "Staff List", SHIELD, rows);
    }

    /** Окно подписки: сколько дней и часов осталось. */
    public static void subscription(DrawContext c, MinecraftClient mc, Module m) {
        List<Row> rows = new ArrayList<>();
        long h = Subscription.hoursLeft();
        if (!Subscription.uid().isEmpty())
            rows.add(new Row(null, ACCENT, "UID", null, 0, Subscription.uid(), ACCENT, null));
        if (Subscription.forever()) {
            rows.add(new Row(null, ACCENT, "Срок", null, 0, "бессрочно", ACCENT, null));
        } else if (h < 0) {
            rows.add(new Row(null, GREY, "Срок", null, 0, "не задан", 0, null));
        } else if (h == 0 && Subscription.expired()) {
            rows.add(new Row(null, RED, "Статус", null, 0, "закончилась", RED, null));
        } else {
            int col = h < 24 ? RED : h < 72 ? 0xFFFFB347 : ACCENT;
            rows.add(new Row(null, col, "Дней", null, 0, String.valueOf(h / 24), col, null));
            rows.add(new Row(null, col, "Часов", null, 0, String.valueOf(h % 24), col, null));
        }
        list(c, mc, m, "Subscription", STAR, rows);
    }

    public static void coords(DrawContext c, MinecraftClient mc, Module m) {
        String[] v = {"X " + mc.player.getBlockX(), "Y " + mc.player.getBlockY(), "Z " + mc.player.getBlockZ()};
        int w = 24 + Ui.btw(mc.textRenderer, "Coordinates") + 8;
        for (String s : v) w += Ui.tw(mc.textRenderer, s) + 12;
        m.width = w;
        m.height = 22;
        int x = Hud.clampX(c, m), y = Hud.clampY(c, m);
        box(c, x, y, w, 22);
        icon(c, AXIS, x + 8, y + 7, ACCENT);
        Ui.btext(c, mc.textRenderer, "Coordinates", x + 20, y + 7, WHITE);
        int cx = x + 28 + Ui.btw(mc.textRenderer, "Coordinates");
        for (String s : v) {
            int cw = Ui.tw(mc.textRenderer, s) + 8;
            Ui.rrect(c, cx, y + 5, cw, 12, 3, CHIP);
            Ui.text(c, mc.textRenderer, s, cx + 4, y + 7, GREY);
            cx += cw + 4;
        }
    }

    /** Карточка цели: голова, предметы, ник, здоровье и полоса. */
    public static void target(DrawContext c, MinecraftClient mc, net.minecraft.entity.LivingEntity t,
                              int x, int y, int w, int h, float hp, float max) {
        box(c, x, y, w, h);
        String name = t.getName().getString();
        head(c, mc, t instanceof PlayerEntity ? t : null, name, x + 8, y + 7, 22);
        EquipmentSlot[] slots = {EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND};
        int ix = x + 35;
        for (EquipmentSlot s : slots) {
            ItemStack st = t.getEquippedStack(s);
            if (st.isEmpty()) continue;
            var mat = c.getMatrices();
            mat.pushMatrix();
            mat.translate(ix, y + 6);
            mat.scale(0.6f, 0.6f);
            c.drawItem(st, 0, 0);
            mat.popMatrix();
            ix += 12;
        }
        Ui.text(c, mc.textRenderer, Ui.trim(mc.textRenderer, name, w - 70), x + 35, y + 20, WHITE);
        String v = String.format(java.util.Locale.ROOT, "%.1f", Math.max(0f, hp));
        Ui.text(c, mc.textRenderer, v, x + w - 8 - Ui.tw(mc.textRenderer, v), y + 20, GREY);
        Ui.rrect(c, x + 8, y + h - 7, w - 16, 3, 1, CHIP);
        int fw = (int) ((w - 16) * Math.max(0f, Math.min(1f, hp / max)));
        if (fw > 0) Ui.rrect(c, x + 8, y + h - 7, fw, 3, 1, ACCENT);
    }

    // ---------- уведомления ----------

    private record Note(String a, String bold, String b, int boldColor, long until) { }

    private static final List<Note> NOTES = new ArrayList<>();
    private static final Map<Module, Boolean> STATES = new HashMap<>();
    private static final Set<String> EFFECTS = new HashSet<>(), STAFF = new HashSet<>();
    private static Object lastWorld;

    private static void push(String a, String bold, String b, int color) {
        NOTES.add(new Note(a, bold, b, color, System.currentTimeMillis() + 3000));
        if (NOTES.size() > 4) NOTES.remove(0);
    }

    private static long checkedAt;

    private static void detect(MinecraftClient mc) {
        // При входе в мир только запоминаем состояние, чтобы не засыпать уведомлениями.
        boolean fresh = lastWorld != mc.world;
        lastWorld = mc.world;
        for (Module f : Module.ALL) {
            Boolean old = STATES.put(f, f.enabled);
            if (!fresh && old != null && old != f.enabled) {
                push("Функция ", f.title, f.enabled ? " была включена" : " была выключена", WHITE);
            }
        }
        Set<String> effects = new HashSet<>();
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            String n = effectName(e);
            effects.add(n);
            if (!fresh && !EFFECTS.contains(n)) {
                push("Применен эффект ", n, e.isInfinite() ? "" : " на " + mmss(e.getDuration() / 20), WHITE);
            }
        }
        EFFECTS.clear();
        EFFECTS.addAll(effects);
        Set<String> staff = new HashSet<>();
        for (StaffList.Row s : StaffList.rows(mc)) {
            staff.add(s.nick());
            if (!fresh && !STAFF.contains(s.nick())) push("Стафф ", s.nick(), " подключился на сервер", RED);
        }
        STAFF.clear();
        STAFF.addAll(staff);

    }

    public static void notifications(DrawContext c, MinecraftClient mc, Module m) {
        if (System.currentTimeMillis() - checkedAt >= 100) {
            checkedAt = System.currentTimeMillis();
            detect(mc);
        }
        long now = System.currentTimeMillis();
        NOTES.removeIf(n -> n.until < now);
        m.width = 190;
        m.height = 4 * 20;
        int x = Hud.clampX(c, m), y = Hud.clampY(c, m);
        for (Note n : NOTES) {
            int aw = Ui.tw(mc.textRenderer, n.a), bw = Ui.btw(mc.textRenderer, n.bold);
            int w = 22 + aw + bw + Ui.tw(mc.textRenderer, n.b) + 8;
            int nx = x + (m.width - w) / 2;
            box(c, nx, y, w, 17);
            logo(c, nx + 3, y, 17);
            Ui.text(c, mc.textRenderer, n.a, nx + 22, y + 5, WHITE);
            Ui.btext(c, mc.textRenderer, n.bold, nx + 22 + aw, y + 5, n.boldColor);
            Ui.text(c, mc.textRenderer, n.b, nx + 22 + aw + bw, y + 5, WHITE);
            y += 20;
        }
    }
}
