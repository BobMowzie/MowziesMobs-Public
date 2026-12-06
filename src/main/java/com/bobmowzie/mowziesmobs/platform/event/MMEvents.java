package com.bobmowzie.mowziesmobs.platform.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import com.bobmowzie.mowziesmobs.platform.item.MMItemExtensions;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

/**
 * Event buses standing in for NeoForge's game bus. Mixins and Fabric callbacks post here;
 * a cancelled interaction returns FAIL to Fabric, which also stops later Fabric listeners.
 */
public final class MMEvents {
    public static final EventBus<EntityJoinLevelEvent> ENTITY_JOIN_LEVEL = new EventBus<>();
    public static final EventBus<EntityTickEvent.Post> ENTITY_TICK = new EventBus<>();
    public static final EventBus<PlayerTickEvent.Post> PLAYER_TICK = new EventBus<>();
    public static final EventBus<MobEffectEvent.Applicable> EFFECT_APPLICABLE = new EventBus<>();
    public static final EventBus<MobEffectEvent.Added> EFFECT_ADDED = new EventBus<>();
    public static final EventBus<MobEffectEvent.Remove> EFFECT_REMOVE = new EventBus<>();
    public static final EventBus<LivingDamageEvent.Pre> DAMAGE_PRE = new EventBus<>();
    public static final EventBus<LivingDamageEvent.Post> DAMAGE_POST = new EventBus<>();
    public static final EventBus<LivingDeathEvent> DEATH = new EventBus<>();
    public static final EventBus<LivingFallEvent> FALL = new EventBus<>();
    public static final EventBus<LivingEvent.LivingJumpEvent> JUMP = new EventBus<>();
    public static final EventBus<LivingEntityUseItemEvent.Start> USE_ITEM_START = new EventBus<>();
    public static final EventBus<LivingEquipmentChangeEvent> EQUIPMENT_CHANGE = new EventBus<>();
    public static final EventBus<BlockEvent.EntityPlaceEvent> BLOCK_PLACE = new EventBus<>();
    public static final EventBus<BlockEvent.BreakEvent> BLOCK_BREAK = new EventBus<>();
    public static final EventBus<PlayerInteractEvent.RightClickEmpty> RIGHT_CLICK_EMPTY = new EventBus<>();
    public static final EventBus<PlayerInteractEvent.RightClickBlock> RIGHT_CLICK_BLOCK = new EventBus<>();
    public static final EventBus<PlayerInteractEvent.RightClickItem> RIGHT_CLICK_ITEM = new EventBus<>();
    public static final EventBus<PlayerInteractEvent.EntityInteract> ENTITY_INTERACT = new EventBus<>();
    public static final EventBus<PlayerInteractEvent.LeftClickEmpty> LEFT_CLICK_EMPTY = new EventBus<>();
    public static final EventBus<PlayerInteractEvent.LeftClickBlock> LEFT_CLICK_BLOCK = new EventBus<>();
    public static final EventBus<AttackEntityEvent> ATTACK_ENTITY = new EventBus<>();
    public static final EventBus<CriticalHitEvent> CRITICAL_HIT = new EventBus<>();
    public static final EventBus<EntityMountEvent> MOUNT = new EventBus<>();
    public static final EventBus<PlayerEvent.PlayerRespawnEvent> PLAYER_RESPAWN = new EventBus<>();
    public static final EventBus<MobSpawnEvent.SpawnPlacementCheck> SPAWN_PLACEMENT_CHECK = new EventBus<>();
    public static final EventBus<com.ilexiconn.llibrary.server.event.AnimationEvent.Start<?>> ANIMATION_START = new EventBus<>();
    public static final EventBus<com.ilexiconn.llibrary.server.event.AnimationEvent.Tick<?>> ANIMATION_TICK = new EventBus<>();

    private MMEvents() {
    }

    /** Hooks the buses that Fabric API already has callbacks for. The rest are posted from mixins. */
    public static void init() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> ENTITY_JOIN_LEVEL.post(new EntityJoinLevelEvent(entity, level)));
        ServerEntityEvents.EQUIPMENT_CHANGE.register((entity, slot, from, to) -> EQUIPMENT_CHANGE.post(new LivingEquipmentChangeEvent(entity, slot, from, to)));
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> DAMAGE_POST.post(new LivingDamageEvent.Post(entity, source, damageTaken)));
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> DEATH.post(new LivingDeathEvent(entity, source)));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> PLAYER_RESPAWN.post(new PlayerEvent.PlayerRespawnEvent(newPlayer)));
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) ->
                !BLOCK_BREAK.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled());

        UseBlockCallback.EVENT.register((player, level, hand, hit) ->
                result(RIGHT_CLICK_BLOCK.post(new PlayerInteractEvent.RightClickBlock(player, hand, hit))));
        UseItemCallback.EVENT.register((player, level, hand) ->
                result(RIGHT_CLICK_ITEM.post(new PlayerInteractEvent.RightClickItem(player, hand))));
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
                result(ENTITY_INTERACT.post(new PlayerInteractEvent.EntityInteract(player, hand, entity))));
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) ->
                result(LEFT_CLICK_BLOCK.post(new PlayerInteractEvent.LeftClickBlock(player, hand, pos, direction))));
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (ATTACK_ENTITY.post(new AttackEntityEvent(player, entity)).isCanceled()) return InteractionResult.FAIL;
            ItemStack stack = player.getMainHandItem();
            boolean cancelled = stack.getItem() instanceof MMItemExtensions item && item.onLeftClickEntity(stack, player, entity);
            return cancelled ? InteractionResult.FAIL : InteractionResult.PASS;
        });
    }

    private static InteractionResult result(Event event) {
        return event.isCanceled() ? InteractionResult.FAIL : InteractionResult.PASS;
    }
}
