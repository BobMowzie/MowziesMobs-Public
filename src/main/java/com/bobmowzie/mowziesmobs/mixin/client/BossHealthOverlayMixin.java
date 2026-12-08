package com.bobmowzie.mowziesmobs.mixin.client;

import com.bobmowzie.mowziesmobs.platform.event.CustomizeGuiOverlayEvent;
import com.bobmowzie.mowziesmobs.platform.event.MMClientEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.UUID;

/** Vanilla's boss bar loop with NeoForge's per-bar event (cancel and increment), which can't be injected mid-loop. */
@Mixin(BossHealthOverlay.class)
public abstract class BossHealthOverlayMixin {
    @Shadow @Final private Map<UUID, LerpingBossEvent> events;
    @Shadow @Final private Minecraft minecraft;

    @Shadow
    protected abstract void extractBar(GuiGraphicsExtractor graphics, int x, int y, BossEvent event);

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void mowziesMobs$extractWithEvents(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ci.cancel();
        if (events.isEmpty()) return;
        graphics.nextStratum();
        ProfilerFiller profiler = Profiler.get();
        profiler.push("bossHealth");
        int width = graphics.guiWidth();
        int y = 12;
        for (LerpingBossEvent event : events.values()) {
            int x = width / 2 - 91;
            CustomizeGuiOverlayEvent.BossEventProgress progress = MMClientEvents.BOSS_EVENT_PROGRESS.post(
                    new CustomizeGuiOverlayEvent.BossEventProgress(graphics, event, x, y, 10 + minecraft.font.lineHeight));
            if (!progress.isCanceled()) {
                extractBar(graphics, x, y, event);
                Component name = event.getName();
                graphics.text(minecraft.font, name, width / 2 - minecraft.font.width(name) / 2, y - 9, -1);
            }
            y += progress.getIncrement();
            if (y >= graphics.guiHeight() / 3) break;
        }
        profiler.pop();
    }
}
