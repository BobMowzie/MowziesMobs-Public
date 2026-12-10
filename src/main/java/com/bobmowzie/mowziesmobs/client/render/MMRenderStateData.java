package com.bobmowzie.mowziesmobs.client.render;

import com.bobmowzie.mowziesmobs.client.render.entity.player.GeckoPlayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

import java.util.Map;

/** Mowzie data copied onto every living entity's render state, for layers added to vanilla renderers. */
public final class MMRenderStateData {
    public static final RenderStateDataKey<Boolean> FROZEN = RenderStateDataKey.create(() -> "mowziesmobs:frozen");
    public static final RenderStateDataKey<Boolean> SUNBLOCK = RenderStateDataKey.create(() -> "mowziesmobs:sunblock");
    /** Set while a player plays an ability animation; {@code AvatarRendererMixin} hands such players to {@code GeckoRenderPlayer}. */
    public static final RenderStateDataKey<GeckoPlayer.GeckoPlayerThirdPerson> GECKO_PLAYER = RenderStateDataKey.create(() -> "mowziesmobs:gecko_player");
    /** Absolute poses of the animated player's main bones, captured at submit for models drawn later in the frame. */
    public static final RenderStateDataKey<Map<String, PoseStack.Pose>> GECKO_PLAYER_POSES = RenderStateDataKey.create(() -> "mowziesmobs:gecko_player_poses");

    private MMRenderStateData() {
    }
}
