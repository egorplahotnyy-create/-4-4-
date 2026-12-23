package dev.visualclient.gui;

import dev.visualclient.*;
import dev.visualclient.Module;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Новое меню: боковая панель, две колонки карточек, ползунки, галочки и списки. */
public class JudeGuiScreen extends Screen {
    private static final int BG = 0xA80E0A0C, ROW = 14, WHITE = 0xFFFFFFFF, GREY = 0xFF9C9494, FIELD = 0xC01C1618;
    private static final Module.Category[] TABS = {Module.Category.COMBAT, Module.Category.VISUAL, Module.Category.HUD, Module.Category.MISC};
    // Значки вкладок: меч, глаз, окна, три точки
    private static final String[][] ICONS = {
            {".......##", "......###", ".....###.", "#...###..", ".#.###...", "..###....", "..##.....", ".#..#....", "#....#..."},
            {".........", "..#####..", ".#.....#.", "#..###..#", "#..###..#", ".#.....#.", "..#####..", ".........", "........."},
            {"####.####", "####.####", "####.####", ".........", "####.####", "####.####", "####.####", ".........", "........."},
            {".........", ".........", ".........", "##.##.##.", "##.##.##.", ".........", ".........", ".........", "........."}};
    private static final Set<Module> PARTICLES = EnumSet.range(Module.FLAME, Module.COPPER);
    private static int tab = 0, scroll;

    private static final Identifier LOGO = Identifier.of("visualclient", "textures/gui/hud_logo.png");
    private final Map<String, Float> anim = new HashMap<>();
    private long last = System.nanoTime();
    private float dt;
    private boolean closing;

    private record Opt(String label, float min, float max, float step, String[] choices,
                       Supplier<Float> get, Consumer<Float> set) { }
    private record Hit(int x, int y, int w, int h, Runnable run) { }

    private final List<Hit> hits = new ArrayList<>();
    private TextFieldWidget search;
    private Module binding;
    private Opt drag;
    private int dragX, dragW, maxScroll;
    private final boolean[] down = new boolean[GLFW.GLFW_KEY_LAST + 1];

    public JudeGuiScreen() { super(Text.literal("Jude Client 1.21.11")); }

    private int w() { return Math.min(430, width - 8); }
    private int h() { return Math.min(260, height - 8); }
    private int left() { return (width - w()) / 2; }
    private int top() { return (height - h()) / 2; }

    @Override
    protected void init() {
        String old = search == null ? "" : search.getText();
        search = new TextFieldWidget(textRenderer, left() + 3, top() + h() - 18, 36, 11, Text.literal("Поиск"));
        search.setDrawsBackground(false);
        search.setPlaceholder(Text.literal("Поиск"));
        search.setText(old);
        addDrawableChild(search);
        if (Festive.on() && old.isEmpty() && anim.isEmpty()) {
            client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(
                    net.minecraft.sound.SoundEvent.of(Identifier.of("minecraft", "block.note_block.chime")), 1.2f));
        }
        long win = GLFW.glfwGetCurrentContext();
        for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) down[k] = GLFW.glfwGetKey(win, k) == GLFW.GLFW_PRESS;
    }

    /** Плавно ведёт значение к цели, скорость не зависит от FPS. */
    private float ease(String key, float from, float target, float speed) {
        float v = anim.getOrDefault(key, from);
        v += (target - v) * (1 - (float) Math.exp(-speed * dt));
        anim.put(key, v);
        return v;
    }

    @Override
    public void close() { closing = true; }

    private static Opt slider(String l, float min, float max, float step, Supplier<Float> g, Consumer<Float> s) {
        return new Opt(l, min, max, step, null, g, s);
    }

    private static Opt own(String l, String key, float def, float min, float max, float step) {
        return slider(l, min, max, step, () -> Config.opt(key, def), v -> Config.opt.put(key, v));
    }

    private static Opt choice(String l, String[] c, Supplier<Float> g, Consumer<Float> s) {
        return new Opt(l, 0, c.length - 1, 1, c, g, s);
    }

    private static final String[] VM_PRESETS = {"Своя", "Обычный", "PvP низко", "Мелкий", "К центру", "Сбоку", "Наклон"};
    /** x, высота, вперёд, размер, наклон X, поворот Y, крен Z. */
    private static final int[][] VM_VALUES = {
            {0, 0, 0, 10, 0, 0, 0}, {0, -3, 0, 8, 0, 0, 0}, {1, -2, 1, 6, 0, 0, 0},
            {-4, -1, 1, 8, 0, 0, 0}, {4, -1, 0, 8, 0, 0, 0}, {0, -2, 0, 8, -10, 20, -15}};

    private static void preset(int n) {
        Config.opt.put("vm.preset", (float) n);
        if (n == 0) return;
        int[] p = VM_VALUES[n - 1];
        System.arraycopy(p, 0, Config.vm, 0, 4);
        Config.opt.put("vm.rx", (float) p[4]);
        Config.opt.put("vm.ry", (float) p[5]);
        Config.opt.put("vm.rz", (float) p[6]);
        Module.VIEW_MODEL.enabled = true;
    }

    private static List<Opt> options(Module m) {
        List<Opt> o = new ArrayList<>();
        if (PARTICLES.contains(m)) {
            o.add(own("Количество", m.name() + ".count", 1, 1, 5, 1));
            o.add(own("Радиус", m.name() + ".radius", 1, 0.5f, 2, 0.1f));
        }
        switch (m) {
            case CROSSHAIR -> {
                o.add(own("Длина", "cross.size", 4, 1, 10, 1));
                o.add(own("Отступ", "cross.gap", 2, 0, 8, 1));
                o.add(own("Толщина", "cross.thick", 1, 1, 3, 1));
                o.add(own("Точка", "cross.dot", 1, 0, 1, 1));
            }
            case WINTER -> {
                o.add(own("Снежинки", "winter.count", 140, 20, 140, 10));
                o.add(own("Скорость", "winter.speed", 1, 0.2f, 3, 0.1f));
            }
            case ZOOM -> o.add(slider("Кратность", 2, 8, 1, () -> (float) Config.zoom, v -> Config.zoom = Math.round(v)));
            case SWING_ANIM -> {
                o.add(choice("Режим", Config.SWING_MODES, () -> (float) Config.swingMode, v -> Config.swingMode = Math.round(v)));
                o.add(slider("Размер %", 50, 100, 5, () -> (float) Config.swingScale, v -> Config.swingScale = Math.round(v)));
                o.add(own("Скорость %", "swing.speed", 100, 25, 300, 5));
                o.add(own("Сила %", "swing.power", 100, 25, 150, 5));
                o.add(own("3D руки", "swing.hands", 0, 0, 1, 1));
            }
            case VIEW_MODEL -> {
                o.add(choice("Ракурс", VM_PRESETS, () -> Config.opt("vm.preset", 0), v -> preset(Math.round(v))));
                String[] n = {"В стороны", "Высота", "Вперёд", "Размер"};
                for (int i = 0; i < 4; i++) {
                    int k = i;
                    o.add(slider(n[i], i == 3 ? 3 : -10, i == 3 ? 15 : 10, 1,
                            () -> (float) Config.vm[k], v -> Config.vm[k] = Math.round(v)));
                }
                o.add(own("Наклон X", "vm.rx", 0, -90, 90, 5));
                o.add(own("Поворот Y", "vm.ry", 0, -90, 90, 5));
                o.add(own("Крен Z", "vm.rz", 0, -90, 90, 5));
            }
            case TRAJECTORY -> o.add(choice("Чьи", Config.TRAJ_MODES, () -> (float) Config.trajMode, v -> Config.trajMode = Math.round(v)));
            case TARGET_HUD -> {
                o.add(choice("Стиль", Config.TARGET_STYLES, () -> (float) Config.targetStyle, v -> Config.targetStyle = Math.round(v)));
                o.add(own("Всегда виден", "thud.always", 1, 0, 1, 1));
            }
            case HUD_SCALE -> {
                o.add(slider("Масштаб", 0.5f, 2, 0.1f, () -> Config.hudScale, Config::setHudScale));
                o.add(choice("Стиль", new String[]{"Glass", "Flat"}, () -> (float) Config.hudStyle, v -> Config.hudStyle = Math.round(v)));
            }
            case OPTIMIZER -> o.add(slider("Цель FPS", 60, 150, 30, () -> (float) Config.optimizerFps, v -> Config.optimizerFps = Math.round(v)));
            case TALLIK -> {
                o.add(choice("Режим", Config.TALLIK_MODES, () -> (float) Config.tallikMode, v -> Config.tallikMode = Math.round(v)));
                o.add(slider("Порог HP", 4, 14, 1, () -> (float) Config.tallikHealth, v -> Config.tallikHealth = Math.round(v)));
            }
            case AUTO_DUEL -> o.add(slider("Интервал", 3, 60, 1, () -> (float) Config.autoDuelSeconds, v -> Config.autoDuelSeconds = Math.round(v)));
            case ENEMY_ALERT -> o.add(own("Радиус", "enemy.range", 12, 4, 40, 1));
            case AUTO_CLICKER -> o.add(own("CPS", "clicker.cps", 8, 1, 20, 1));
            case BUILD -> o.add(choice("Постройка", Build.NAMES, () -> (float) Build.selected, v -> Build.selected = Math.round(v)));
            case AUTO_GAPPLE -> o.add(own("Порог HP", "gapple.hp", 10, 4, 18, 1));
            case LOW_HP -> o.add(own("Порог HP", "lowhp.hp", 8, 2, 18, 1));
            case AUTO_EAT -> o.add(own("Уровень еды", "eat.level", 14, 6, 19, 1));
            case ESP -> o.add(slider("Размер", 0.5f, 2.5f, 0.1f, () -> Config.espScale, Config::setEspScale));
            case FREECAM -> o.add(slider("Скорость", 0.1f, 5, 0.1f, () -> Config.freecamSpeed, Config::setFreecamSpeed));
            case GM1 -> o.add(slider("Скорость", 0.05f, 1, 0.05f, () -> Config.gm1Speed, Config::setGm1Speed));
            default -> { }
        }
        return o;
    }

    private void apply(Opt o, double mx) {
        float t = (float) Math.max(0, Math.min(1, (mx - dragX) / dragW));
        float v = o.min + Math.round(t * (o.max - o.min) / o.step) * o.step;
        o.set.accept(Math.min(o.max, v));
    }

    /** Фон не рисуем: ни затемнения, ни размытия, мир виден сквозь меню. */
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        hits.clear();
        long now = System.nanoTime();
        dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        float open = ease("open", 0, closing ? 0 : 1, 16);
        if (closing && open < 0.05f) {
            client.setScreen(null);
            return;
        }
        long win = GLFW.glfwGetCurrentContext();
        if (drag != null) {
            if (GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS) apply(drag, mx);
            else drag = null;
        }
        int x = left(), y = top(), w = w(), h = h();
        var ms = c.getMatrices();
        ms.pushMatrix();
        ms.translate(width / 2f, height / 2f + (1 - open) * 14);
        ms.scale(0.9f + 0.1f * open, 0.9f + 0.1f * open);
        ms.translate(-width / 2f, -height / 2f);

        Festive.snow(c, width, height);

        // Логотип, название, два цвета
        Ui.rrect(c, x, y, 42, 36, 5, BG);
        c.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, x + 4, y + 1, 0, 0, 34, 34, 64, 64, 64, 64);
        hits.add(new Hit(x, y, 42, 36, () -> { Config.opt.remove("c1"); Config.opt.remove("c2"); }));
        Ui.rrect(c, x + 46, y, 150, 36, 5, BG);
        Ui.btext(c, textRenderer, "Jude Client", x + 56, y + 9, WHITE);
        Ui.text(c, textRenderer, Festive.on() ? Festive.greeting() : JudeHud.userName(client), x + 56, y + 21,
                Festive.on() ? 0xFFFFD35A : Config.accent());
        hue(c, x + 200, y + 3, w - 200, "c1", "Цвет 1", Config.accent());
        hue(c, x + 200, y + 20, w - 200, "c2", "Цвет 2", Config.accent2());

        Festive.garland(c, x, y, 42);
        Festive.garland(c, x + 46, y, 150);
        Festive.snowCap(c, x + 46, y, 150);
        Festive.hat(c, x + 2, y + 3);

        // Боковая панель
        Ui.rrect(c, x, y + 40, 42, h - 62, 5, BG);
        int hy = y + 46 + Math.round(ease("tab", tab * 24, tab * 24, 18));
        Ui.rrect(c, x + 4, hy, 34, 20, 4, Ui.alpha(Config.accent(), 0x50));
        c.fill(x + 1, hy + 4, x + 3, hy + 16, Config.accent());
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 46 + i * 24, n = i;
            for (int r = 0; r < 9; r++) {
                for (int q2 = 0; q2 < 9; q2++) {
                    if (ICONS[i][r].charAt(q2) == '#') c.fill(x + 17 + q2, ty + 6 + r, x + 18 + q2, ty + 7 + r, tab == i ? WHITE : GREY);
                }
            }
            hits.add(new Hit(x + 4, ty, 34, 20, () -> { if (tab != n) { tab = n; scroll = 0; anim.put("slide", 24f); anim.put("scroll", 0f); } }));
        }
        Ui.rrect(c, x, y + h - 21, 42, 17, 4, BG);

        // Две колонки карточек
        int areaX = x + 46, areaY = y + 40, areaW = w - 46, areaH = h - 62, cw = (areaW - 4) / 2;
        int off = Math.round(ease("slide", 18, 0, 14) - ease("scroll", 0, scroll, 16));
        int[] col = {areaY + off, areaY + off};
        String q = search.getText().trim().toLowerCase();
        int visibleFrom = hits.size();
        c.enableScissor(areaX, areaY, areaX + areaW, areaY + areaH);
        for (Module m : Module.values()) {
            if (q.isEmpty() ? m.category != TABS[tab] : !m.title.toLowerCase().contains(q)) continue;
            List<Opt> list = options(m);
            int k = col[0] <= col[1] ? 0 : 1, cx = areaX + k * (cw + 4), cy = col[k];
            int ch = 22 + (list.size() + 1) * ROW;
            float hot = ease("h" + m.name(), 0, Ui.in(mx, my, cx, cy, cw, ch) ? 1 : 0, 12);
            float on = ease("e" + m.name(), m.enabled ? 1 : 0, m.enabled ? 1 : 0, 12);
            Ui.rrect(c, cx, cy, cw, ch, 5, Ui.alpha(Ui.mix(BG, 0xFF2C201B, hot), 0xF0));
            if (m.enabled) Festive.garland(c, cx, cy, cw);
            Ui.hgrad(c, cx + 8, cy, cw - 16, 1, Config.accent(), Config.accent2(), on);
            Ui.btext(c, textRenderer, m.title, cx + 7, cy + 6, m.enabled ? WHITE : GREY);
            check(c, m.name(), cx + cw - 16, cy + 5, m.enabled);
            hits.add(new Hit(cx, cy, cw, 18, () -> m.enabled = !m.enabled));
            int ry = cy + 19;
            c.fill(cx + 6, ry - 2, cx + cw - 6, ry - 1, 0x20FFFFFF);
            for (Opt o : list) {
                row(c, m.name() + o.label, o, cx, ry, cw);
                ry += ROW;
            }
            Ui.text(c, textRenderer, "Бинд", cx + 7, ry + 3, GREY);
            box(c, cx + cw - 62, ry + 1, 55, binding == m ? "..." : m.key < 0 ? "NONE" : Binds.name(m.key));
            hits.add(new Hit(cx + cw - 62, ry, 55, 12, () -> binding = m));
            col[k] += ch + 4;
        }
        c.disableScissor();
        // Клики по прокрученному за край не считаются
        for (int i = hits.size() - 1; i >= visibleFrom; i--) {
            Hit t = hits.get(i);
            if (t.y < areaY || t.y > areaY + areaH - 6) hits.remove(i);
        }
        maxScroll = Math.max(0, Math.max(col[0], col[1]) - off - areaY - areaH);
        scroll = Math.min(scroll, maxScroll);

        // Нижняя полоса
        Festive.snowCap(c, x + 46, y + h - 18, areaW);
        Ui.rrect(c, x + 46, y + h - 18, areaW, 18, 5, BG);
        String info = Hud.serverAddress(client) + "  |  " + JudeHud.userName(client);
        Ui.text(c, textRenderer, Ui.trim(textRenderer, info, areaW - 112), x + 54, y + h - 13, WHITE);
        Ui.text(c, textRenderer, "Метки и конфиги", x + w - 92, y + h - 13, GREY);
        hits.add(new Hit(x + w - 96, y + h - 18, 96, 18, () -> client.setScreen(new ClickGuiScreen())));
        search.render(c, mx, my, delta);
        ms.popMatrix();
        keys(win);
    }

    private void check(DrawContext c, String key, int x, int y, boolean on) {
        float t = ease("c" + key, on ? 1 : 0, on ? 1 : 0, 18);
        int s = Math.round(10 * t), pad = (10 - s) / 2;
        Ui.rrect(c, x, y, 10, 10, 2, FIELD);
        if (s > 1) Ui.rrect(c, x + pad, y + pad, s, s, 2, Config.accent());
        if (t > 0.6f) Ui.text(c, textRenderer, "✓", x + 2, y + 1, WHITE);
    }

    private void box(DrawContext c, int x, int y, int w, String s) {
        Ui.rrect(c, x, y, w, 11, 3, FIELD);
        Ui.text(c, textRenderer, Ui.trim(textRenderer, s, w - 12), x + 4, y + 2, WHITE);
        Ui.text(c, textRenderer, ">", x + w - 7, y + 2, GREY);
    }

    private void row(DrawContext c, String key, Opt o, int cx, int y, int cw) {
        float v = o.get.get();
        Ui.text(c, textRenderer, o.label, cx + 7, y + 3, GREY);
        if (o.choices != null) {
            int i = Math.round(v);
            box(c, cx + cw - 82, y + 1, 75, o.choices[i]);
            hits.add(new Hit(cx + cw - 82, y, 75, 12, () -> o.set.accept((float) ((i + 1) % o.choices.length))));
        } else if (o.min == 0 && o.max == 1) {
            check(c, key, cx + cw - 16, y + 2, v > 0.5f);
            hits.add(new Hit(cx + cw - 18, y, 14, 12, () -> o.set.accept(v > 0.5f ? 0f : 1f)));
        } else {
            int tx = cx + cw - 72, tw = 65;
            String s = o.step < 1 ? String.format("%.1f", v) : String.valueOf(Math.round(v));
            Ui.text(c, textRenderer, s, tx - 6 - Ui.tw(textRenderer, s), y + 3, WHITE);
            float frac = (v - o.min) / (o.max - o.min);
            int fill = (int) (tw * ease("s" + key, frac, frac, 20));
            Ui.rrect(c, tx, y + 5, tw, 3, 1, FIELD);
            Ui.hgrad(c, tx, y + 5, fill, 3, Config.accent(), Config.accent2(), 1f);
            Ui.rrect(c, tx + fill - 2, y + 3, 5, 7, 2, WHITE);
            hits.add(new Hit(tx - 3, y, tw + 6, 12, () -> { drag = o; dragX = tx; dragW = tw; }));
        }
    }

    /** Ряд выбора цвета: клик по радуге задаёт цвет темы. */
    private void hue(DrawContext c, int x, int y, int w, String key, String label, int current) {
        Ui.rrect(c, x, y - 3, w, 16, 4, BG);
        Ui.rrect(c, x + 5, y, 8, 8, 2, current);
        Ui.text(c, textRenderer, label, x + 17, y + 1, WHITE);
        int sx = x + 56, sw = w - 62;
        for (int i = 0; i < sw; i++) c.fill(sx + i, y + 2, sx + i + 1, y + 7, 0xFF000000 | java.awt.Color.HSBtoRGB(i / (float) sw, 0.85f, 1f));
        Opt o = slider(label, 0, 1, 0.01f, () -> 0f,
                v -> Config.opt.put(key, (float) (0xFFFFFF & java.awt.Color.HSBtoRGB(v, 0.85f, 1f))));
        hits.add(new Hit(sx, y, sw, 10, () -> { drag = o; dragX = sx; dragW = sw; }));
    }

    private void keys(long win) {
        for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
            boolean d = GLFW.glfwGetKey(win, k) == GLFW.GLFW_PRESS;
            if (d && !down[k]) {
                if (binding != null && k != GLFW.GLFW_KEY_ESCAPE) {
                    binding.key = k == GLFW.GLFW_KEY_DELETE ? -1 : k;
                    binding = null;
                } else if (!search.isFocused() && k == VisualClient.guiKeyCode()) {
                    close();
                }
            }
            down[k] = d;
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        boolean onSearch = Ui.in(click.x(), click.y(), search.getX(), search.getY(), search.getWidth(), search.getHeight());
        search.setFocused(onSearch);
        setFocused(onSearch ? search : null);
        if (onSearch) return search.mouseClicked(click, doubled);
        for (Hit t : new ArrayList<>(hits)) {
            if (Ui.in(click.x(), click.y(), t.x, t.y, t.w, t.h)) {
                t.run.run();
                if (drag != null) apply(drag, click.x());
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hz, double v) {
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.signum(v) * 28));
        return true;
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
