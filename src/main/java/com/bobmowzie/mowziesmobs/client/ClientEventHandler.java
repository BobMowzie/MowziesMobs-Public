package com.bobmowzie.mowziesmobs.client;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.gui.CustomBossBar;
import com.bobmowzie.mowziesmobs.platform.event.ComputeFovModifierEvent;
import com.bobmowzie.mowziesmobs.platform.event.InputEvent;
import com.bobmowzie.mowziesmobs.platform.event.LevelTickEvent;
import com.bobmowzie.mowziesmobs.platform.event.MMClientEvents;
import com.bobmowzie.mowziesmobs.platform.event.MMEvents;
import com.bobmowzie.mowziesmobs.platform.event.PlayerTickEvent;
import com.bobmowzie.mowziesmobs.client.model.entity.ModelGeckoPlayerFirstPerson;
import com.bobmowzie.mowziesmobs.client.model.entity.ModelGeckoPlayerThirdPerson;
import com.bobmowzie.mowziesmobs.client.render.MMRenderType;
import com.bobmowzie.mowziesmobs.client.render.block.SculptorBlockMarking;
import com.bobmowzie.mowziesmobs.client.render.entity.player.GeckoFirstPersonRenderer;
import com.bobmowzie.mowziesmobs.client.render.entity.player.GeckoPlayer;
import com.bobmowzie.mowziesmobs.client.render.entity.player.GeckoRenderPlayer;
import com.bobmowzie.mowziesmobs.client.sound.BossMusicPlayer;
import com.bobmowzie.mowziesmobs.server.capability.AbilityData;
import com.bobmowzie.mowziesmobs.server.capability.DataHandler;
import com.bobmowzie.mowziesmobs.server.capability.FrozenData;
import com.bobmowzie.mowziesmobs.server.capability.PlayerData;
import com.bobmowzie.mowziesmobs.server.config.ConfigHandler;
import com.bobmowzie.mowziesmobs.server.entity.effects.EntityCameraShake;
import com.bobmowzie.mowziesmobs.server.entity.frostmaw.EntityFrozenController;
import com.bobmowzie.mowziesmobs.server.item.ItemBlowgun;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import com.bobmowzie.mowziesmobs.platform.event.RenderHandEvent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.bobmowzie.mowziesmobs.platform.event.RenderFrameEvent;
import com.bobmowzie.mowziesmobs.platform.event.ViewportEvent;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import com.bobmowzie.mowziesmobs.platform.event.CustomizeGuiOverlayEvent;

public class ClientEventHandler {
    /** {@link #onRenderLiving} and {@link #onRenderLivingState} are called from {@code LivingEntityRendererMixin}. */
    public static void register() {
        MMEvents.PLAYER_TICK.register(ClientEventHandler::onPlayerTick);
        MMClientEvents.LEVEL_TICK.register(ClientEventHandler::onLevelTick);
        MMClientEvents.INTERACTION_KEY.register(ClientEventHandler::onInteractionKeyMappingTriggered);
        MMClientEvents.COMPUTE_FOV_MODIFIER.register(ClientEventHandler::updateFOV);
        MMClientEvents.RENDER_HAND.register(ClientEventHandler::onHandRender);
        MMClientEvents.RENDER_FRAME_PRE.register(ClientEventHandler::onRenderTick);
        MMClientEvents.COMPUTE_CAMERA_ANGLES.register(ClientEventHandler::onSetupCamera);
        MMClientEvents.BOSS_EVENT_PROGRESS.register(ClientEventHandler::onRenderBossBar);
        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, MMCommon.resource("frozen_overlay"), ClientEventHandler::onRenderOverlay);
        HudElementRegistry.replaceElement(VanillaHudElements.MOUNT_HEALTH, mountHealth -> (graphics, deltaTracker) -> {
            if (!onRenderHUD()) mountHealth.extractRenderState(graphics, deltaTracker);
        });
        LevelRenderEvents.COLLECT_SUBMITS.register(ClientEventHandler::onRenderLevelStage);
    }

    private static final Identifier FROZEN_BLUR = Identifier.withDefaultNamespace("textures/misc/powder_snow_outline.png");

    public static void onHandRender(RenderHandEvent event) {
        if (!ConfigHandler.CLIENT.customPlayerAnims.get()) return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        boolean shouldAnimate = false;
        AbilityData data = DataHandler.getData(player, DataHandler.ABILITY_DATA);
        shouldAnimate = data.getActiveAbility() != null;
//        shouldAnimate = (player.ticksExisted / 20) % 2 == 0;
        if (shouldAnimate) {
            GeckoPlayer.GeckoPlayerFirstPerson geckoPlayer = GeckoFirstPersonRenderer.GECKO_PLAYER_FIRST_PERSON;

            if (geckoPlayer != null) {
                ModelGeckoPlayerFirstPerson geckoFirstPersonModel = (ModelGeckoPlayerFirstPerson) geckoPlayer.getModel();
                GeckoFirstPersonRenderer firstPersonRenderer = (GeckoFirstPersonRenderer) geckoPlayer.getPlayerRenderer();

                if (geckoFirstPersonModel != null && firstPersonRenderer != null) {
                    if (!geckoFirstPersonModel.isUsingSmallArms() && player.getSkin().model().name().equals("slim")) {
                        firstPersonRenderer.setSmallArms();
                    }
                    event.setCanceled(true);

                    if (event.isCanceled()) {
                        float delta = event.getPartialTick();
                        float f1 = Mth.lerp(delta, player.xRotO, player.getXRot());
                        firstPersonRenderer.renderItemInFirstPerson(player, f1, delta, event.getHand(), event.getSwingProgress(), event.getItemStack(), event.getEquipProgress(), event.getPoseStack(), event.getSubmitNodeCollector(), event.getPackedLight(), geckoPlayer);
                    }
                }
            }
        }
    }

    public static void renderLivingEvent(RenderLivingEvent.Pre<? extends LivingEntity, ? extends EntityModel<? extends LivingEntity>> event) {
        if (event.getEntity() instanceof Player player) {
            if (!ConfigHandler.CLIENT.customPlayerAnims.get()) return;
            if (ConfigHandler.CLIENT.hidePlayerAnimsInFirstPerson.get() && player == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON) return;
            float delta = event.getPartialTick();
            AbilityData abilityData = DataHandler.getData(player, DataHandler.ABILITY_DATA);
//            if ((player.tickCount / 20) % 2 == 0) {
            if (abilityData.getActiveAbility() != null) {
                GeckoPlayer.GeckoPlayerThirdPerson geckoPlayer = DataHandler.getData(player, DataHandler.PLAYER_DATA).getGeckoPlayer();

                if (geckoPlayer != null) {
                    ModelGeckoPlayerThirdPerson geckoPlayerModel = (ModelGeckoPlayerThirdPerson) geckoPlayer.getModel();
                    GeckoRenderPlayer animatedPlayerRenderer = (GeckoRenderPlayer) geckoPlayer.getPlayerRenderer();

                    if (geckoPlayerModel != null && animatedPlayerRenderer != null) {
                        event.setCanceled(true);

                        if (event.isCanceled()) {
                            animatedPlayerRenderer.render((AbstractClientPlayer) event.getEntity(), event.getEntity().getYRot(), delta, event.getPoseStack(), event.getSubmitNodeCollector(), event.getPackedLight(), geckoPlayer);
                        }
                    }
                }
            }
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();

        if (player.level().isClientSide()) {
            GeckoPlayer geckoPlayer = DataHandler.getData(player, DataHandler.PLAYER_DATA).getGeckoPlayer();
            if (geckoPlayer != null) geckoPlayer.tick();
            if (player == Minecraft.getInstance().player) GeckoFirstPersonRenderer.GECKO_PLAYER_FIRST_PERSON.tick();
        }
//        if(player.getInventory().getArmor(3).is(ItemHandler.SOL_VISAGE.asItem())){
//            int tick = player.tickCount;
//            double orbitSpeed = 50;
//            double orbitSize = 0.6;
//            double xOffset = (Math.sin(tick * orbitSpeed) * orbitSize);
//            double zOffset= (Math.cos(tick * orbitSpeed) * orbitSize);
//            Vec3 particleVec = Vec3.ZERO.add(xOffset, 2.2f, zOffset).yRot((float)Math.toRadians(-player.getYHeadRot())).xRot((float) Math.toRadians(0f)).add(player.position());
//            Vec3 particleVec2 = Vec3.ZERO.add(-xOffset, 2.2f, -zOffset).yRot((float)Math.toRadians(-player.getYHeadRot())).xRot((float) Math.toRadians(0f)).add(player.position());
//
//            player.level.addParticle(ParticleTypes.SMALL_FLAME, particleVec.x, particleVec.y, particleVec.z, 0d, 0d, 0d);
//            player.level.addParticle(ParticleTypes.SMALL_FLAME, particleVec2.x, particleVec2.y, particleVec2.z, 0d, 0d, 0d);
//
//        }
    }

    public static void onRenderTick(RenderFrameEvent.Pre event) {
        Player player = Minecraft.getInstance().player;

        if (player == null) {
            return;
        }

//        if (player != null) {
//            PlayerCapability.Capability playerCapability = CapabilityHandler.getCapability(player, CapabilityHandler.PLAYER_CAPABILITY);
//            if (playerCapability != null && playerCapability.getGeomancy().canUse(player) && playerCapability.getGeomancy().isSpawningBoulder() && playerCapability.getGeomancy().getSpawnBoulderCharge() > 2) {
//                Vector3d lookPos = playerCapability.getGeomancy().getLookPos();
//                Vector3d playerEyes = player.getEyePosition(Minecraft.getInstance().getRenderPartialTicks());
//                Vector3d vec = playerEyes.subtract(lookPos).normalize();
//                float yaw = (float) Math.atan2(vec.z, vec.x);
//                float pitch = (float) Math.asin(vec.y);
//                player.rotationYaw = (float) (yaw * 180f/Math.PI + 90);
//                player.rotationPitch = (float) (pitch * 180f/Math.PI);
//                player.rotationYawHead = player.rotationYaw;
//                player.prevRotationYaw = player.rotationYaw;
//                player.prevRotationPitch = player.rotationPitch;
//                player.prevRotationYawHead = player.rotationYawHead;
//            }
        FrozenData data = DataHandler.getData(player, DataHandler.FROZEN_DATA);
        if (data.getFrozen() && data.getPrevFrozen()) {
            player.setYRot(data.getFrozenYaw());
            player.setXRot(data.getFrozenPitch());
            player.yHeadRot = data.getFrozenYawHead();
            player.yRotO = player.getYRot();
            player.xRotO = player.getXRot();
            player.yHeadRotO = player.yHeadRot;
        }
    }

    public static void onRenderLiving(LivingEntity entity) {
        FrozenData data = DataHandler.getData(entity, DataHandler.FROZEN_DATA);
        if (data.getFrozen() && data.getPrevFrozen()) {
            entity.setYRot(entity.yRotO = data.getFrozenYaw());
            entity.setXRot(entity.xRotO = data.getFrozenPitch());
            entity.yHeadRot = entity.yHeadRotO = data.getFrozenYawHead();
            entity.yBodyRot = entity.yBodyRotO = data.getFrozenRenderYawOffset();
            entity.walkAnimation.setSpeed(0);
            entity.walkAnimation.update(0, 0, 1);
            entity.setShiftKeyDown(false);
        }
    }

    /** Frozen swing pose; the render state is already filled, so this sets it directly. */
    public static void onRenderLivingState(LivingEntity entity, LivingEntityRenderState state) {
        if (!(state instanceof ArmedEntityRenderState armedState)) return;
        FrozenData data = DataHandler.getData(entity, DataHandler.FROZEN_DATA);
        if (data.getFrozen() && data.getPrevFrozen()) {
            armedState.swingAnimation = data.getFrozenSwingProgress();
            if (armedState instanceof HumanoidRenderState humanoidState) humanoidState.isCrouching = false;
        }
    }

    public static void onRenderOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (Minecraft.getInstance().player != null) {
            FrozenData data = DataHandler.getData(Minecraft.getInstance().player, DataHandler.FROZEN_DATA);

            if (data.getFrozen() && Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, FROZEN_BLUR, 0, 0, 0, 0, graphics.guiWidth(), graphics.guiHeight(), graphics.guiWidth(), graphics.guiHeight());
            }
        }
    }

    /** Clears the frozen action bar message; returns true to hide the mount health bar. */
    public static boolean onRenderHUD() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.isPassenger()) {
            if (player.getVehicle() instanceof EntityFrozenController) {
                Minecraft.getInstance().gui.hud.setOverlayMessage(Component.empty(), false);
                return true;
            }
        }
        return false;
    }

    public static void updateFOV(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        if (player.isUsingItem() && player.getUseItem().getItem() instanceof ItemBlowgun) {
            int i = player.getTicksUsingItem();
            float f1 = (float)i / 5.0F;
            if (f1 > 1.0F) {
                f1 = 1.0F;
            } else {
                f1 = f1 * f1;
            }

            event.setNewFovModifier(1.0F - f1 * 0.15F);
        }
    }

    public static void onSetupCamera(ViewportEvent.ComputeCameraAngles event) {
        Player player = Minecraft.getInstance().player;
        float delta = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float ticksExistedDelta = player.tickCount + delta;

        if (ConfigHandler.CLIENT.doCameraShakes.get() && !Minecraft.getInstance().isPaused()) {
            float shakeAmplitude = 0;
            for (EntityCameraShake cameraShake : player.level().getEntitiesOfClass(EntityCameraShake.class, player.getBoundingBox().inflate(20, 20, 20))) {
                if (cameraShake.distanceTo(player) < cameraShake.getRadius()) {
                    shakeAmplitude += cameraShake.getShakeAmount(player, delta);
                }
            }
            if (shakeAmplitude > 1.0f) shakeAmplitude = 1.0f;
            event.setPitch((float) (event.getPitch() + shakeAmplitude * Math.cos(ticksExistedDelta * 3 + 2) * 25));
            event.setYaw((float) (event.getYaw() + shakeAmplitude * Math.cos(ticksExistedDelta * 5 + 1) * 25));
            event.setRoll((float) (event.getRoll() + shakeAmplitude * Math.cos(ticksExistedDelta * 4) * 25));
        }
    }

    public static void onRenderBossBar(CustomizeGuiOverlayEvent.BossEventProgress event){
        if (!ConfigHandler.CLIENT.customBossBars.get()) return;
        Identifier bossRegistryName = ClientProxy.bossBarRegistryNames.getOrDefault(event.getBossEvent().getId(), null);
        if (bossRegistryName == null) return;
        CustomBossBar customBossBar = CustomBossBar.customBossBars.getOrDefault(bossRegistryName, null);
        if (customBossBar == null) return;

        event.setCanceled(true);
        customBossBar.renderBossBar(event);
    }

    private static Identifier SCULPTOR_BLOCK_GLOW = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/entity/sculptor_highlight.png");

    public static void onRenderLevelStage(LevelRenderContext context) {
        ClientLevel level = Minecraft.getInstance().level;
        if (Minecraft.getInstance().player != null && level != null) {
            Vec3 cameraPos = context.levelState().cameraRenderState.pos;
            double d0 = cameraPos.x();
            double d1 = cameraPos.y();
            double d2 = cameraPos.z();
            PoseStack poseStack = context.poseStack();
            float tick = context.levelState().gameTime + context.levelState().worldPartialTicks;
            for (Long2ObjectMap.Entry<SculptorBlockMarking> entry : ClientProxy.sculptorMarkedBlocks.long2ObjectEntrySet()) {
                BlockPos blockpos2 = BlockPos.of(entry.getLongKey());
                poseStack.pushPose();
                poseStack.translate((double) blockpos2.getX() - d0, (double) blockpos2.getY() - d1, (double) blockpos2.getZ() - d2);
                float blockOffset = (blockpos2.getX() + blockpos2.getY() + blockpos2.getZ()) * 0.25f;
                RenderType renderType = MMRenderType.highlight(SCULPTOR_BLOCK_GLOW, tick * 0.02f + blockOffset, tick * 0.01f + blockOffset);
                renderBreakingTexture(level.getBlockState(blockpos2), blockpos2, poseStack, level.getRandom(), renderType, context.submitNodeCollector());
                poseStack.popPose();
            }
        }
    }

    /** Draws every face of the block model; upstream's tesselateBlock also skipped faces hidden by neighbours. */
    private static void renderBreakingTexture(BlockState state, BlockPos pos, PoseStack poseStack, RandomSource random, RenderType renderType, SubmitNodeCollector collector) {
        if (state.getRenderShape() != RenderShape.MODEL) return;
        List<BlockStateModelPart> parts = new ArrayList<>();
        random.setSeed(state.getSeed(pos));
        Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state).collectParts(random, parts);
        collector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
            VertexConsumer decal = new SheetedDecalTextureGenerator(buffer, pose, 0.25F);
            QuadInstance quadInstance = new QuadInstance();
            quadInstance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
            for (BlockStateModelPart part : parts) {
                for (Direction direction : Direction.values()) {
                    for (BakedQuad quad : part.getQuads(direction)) decal.putBakedQuad(pose, quad, quadInstance);
                }
                for (BakedQuad quad : part.getQuads(null)) decal.putBakedQuad(pose, quad, quadInstance);
            }
        });
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel().isClientSide()) {
            MMCommon.PROXY.updateMarkedBlocks();
            BossMusicPlayer.tick();
        }
    }

    public static void onInteractionKeyMappingTriggered(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        if (event.getKeyMapping() == Minecraft.getInstance().options.keyAttack) {
            PlayerData data = DataHandler.getData(player, DataHandler.PLAYER_DATA);
            if (data != null) {
                data.pressedAttackKey(player);
            }
        } else if (event.getKeyMapping() == Minecraft.getInstance().options.keyUse) {
            PlayerData data = DataHandler.getData(player, DataHandler.PLAYER_DATA);
            if (data != null) {
                data.pressedUseKey(player);
            }
        }
    }
}
