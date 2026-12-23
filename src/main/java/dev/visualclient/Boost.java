package dev.visualclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.particle.ParticlesMode;

/**
 * UltraBoost: самые лёгкие настройки графики. Прежние значения лежат в конфиге клиента,
 * поэтому возвращаются даже после перезапуска игры.
 */
public final class Boost {
    public static void tick(MinecraftClient mc) {
        GameOptions o = mc.options;
        if (o == null) return;
        boolean saved = Config.opt.containsKey("boost.view");
        if (!Module.ULTRA_BOOST.enabled) {
            if (saved) restore(o);
            return;
        }
        // FastMode и Optimizer меняют те же настройки. Сначала даём им вернуть ваши значения.
        if (Module.FAST_MODE.enabled || Module.OPTIMIZER.enabled) {
            Module.FAST_MODE.enabled = false;
            Module.OPTIMIZER.enabled = false;
            return;
        }
        if (saved) return;
        Config.opt.put("boost.vsync", o.getEnableVsync().getValue() ? 1f : 0f);
        Config.opt.put("boost.maxfps", (float) o.getMaxFps().getValue());
        Config.opt.put("boost.view", (float) o.getViewDistance().getValue());
        Config.opt.put("boost.sim", (float) o.getSimulationDistance().getValue());
        Config.opt.put("boost.entities", o.getEntityDistanceScaling().getValue().floatValue());
        Config.opt.put("boost.blend", (float) o.getBiomeBlendRadius().getValue());
        Config.opt.put("boost.shadows", o.getEntityShadows().getValue() ? 1f : 0f);
        Config.opt.put("boost.particles", (float) o.getParticles().getValue().ordinal());
        Config.opt.put("boost.clouds", (float) o.getCloudRenderMode().getValue().ordinal());
        o.getViewDistance().setValue(Math.min(o.getViewDistance().getValue(), 5));
        o.getSimulationDistance().setValue(5);
        o.getEntityDistanceScaling().setValue(0.5);
        o.getBiomeBlendRadius().setValue(0);
        o.getEntityShadows().setValue(false);
        o.getParticles().setValue(ParticlesMode.MINIMAL);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        // Вертикальная синхронизация и лимит кадров часто держат FPS на 60.
        o.getEnableVsync().setValue(false);
        o.getMaxFps().setValue(260);
        Config.save();
    }

    private static void restore(GameOptions o) {
        o.getViewDistance().setValue(Math.round(Config.opt("boost.view", 12)));
        o.getSimulationDistance().setValue(Math.round(Config.opt("boost.sim", 12)));
        o.getEntityDistanceScaling().setValue((double) Config.opt("boost.entities", 1));
        o.getBiomeBlendRadius().setValue(Math.round(Config.opt("boost.blend", 2)));
        o.getEntityShadows().setValue(Config.opt("boost.shadows", 1) > 0.5f);
        o.getParticles().setValue(ParticlesMode.values()[Math.round(Config.opt("boost.particles", 0))]);
        o.getCloudRenderMode().setValue(CloudRenderMode.values()[Math.round(Config.opt("boost.clouds", 2))]);
        if (Config.opt.containsKey("boost.maxfps")) {
            o.getEnableVsync().setValue(Config.opt("boost.vsync", 1) > 0.5f);
            o.getMaxFps().setValue(Math.round(Config.opt("boost.maxfps", 120)));
        }
        Config.opt.keySet().removeIf(k -> k.startsWith("boost."));
        Config.save();
    }
}
