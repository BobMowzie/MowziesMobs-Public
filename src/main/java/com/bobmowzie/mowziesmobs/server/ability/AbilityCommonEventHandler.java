package com.bobmowzie.mowziesmobs.server.ability;

import com.bobmowzie.mowziesmobs.server.capability.AbilityData;
import com.bobmowzie.mowziesmobs.server.capability.DataHandler;
import com.bobmowzie.mowziesmobs.platform.event.MMEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.bobmowzie.mowziesmobs.platform.event.LivingDamageEvent;
import com.bobmowzie.mowziesmobs.platform.event.LivingEvent;
import com.bobmowzie.mowziesmobs.platform.event.LivingFallEvent;
import com.bobmowzie.mowziesmobs.platform.event.AttackEntityEvent;
import com.bobmowzie.mowziesmobs.platform.event.PlayerInteractEvent;

public class AbilityCommonEventHandler {
    public static void register() {
        AbilityCommonEventHandler handler = new AbilityCommonEventHandler();
        MMEvents.RIGHT_CLICK_EMPTY.register(handler::onPlayerInteract);
        MMEvents.RIGHT_CLICK_BLOCK.register(handler::onPlayerRightClickBlock);
        MMEvents.RIGHT_CLICK_ITEM.register(handler::onPlayerRightClickItem);
        MMEvents.ENTITY_INTERACT.register(handler::onPlayerRightClickEntity);
        MMEvents.LEFT_CLICK_EMPTY.register(handler::onPlayerLeftClickEmpty);
        MMEvents.LEFT_CLICK_BLOCK.register(handler::onPlayerLeftClickBlock);
        MMEvents.ATTACK_ENTITY.register(handler::onLeftClickEntity);
        MMEvents.DAMAGE_POST.register(handler::onTakeDamage);
        MMEvents.JUMP.register(handler::onJump);
        MMEvents.FALL.register(handler::onFall);
    }

    public void onPlayerInteract(PlayerInteractEvent.RightClickEmpty event) {
        Player player = event.getEntity();
        AbilityData data = DataHandler.getData(player, DataHandler.ABILITY_DATA);
        for (Ability<?> ability : data.getAbilities()) {
            if (ability instanceof PlayerAbility) {
                ((PlayerAbility) ability).onRightClickEmpty(event);
            }
        }
    }

    public void onPlayerRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        AbilityData data = DataHandler.getData(player, DataHandler.ABILITY_DATA);
        for (Ability<?> ability : data.getAbilities()) {
            if (ability instanceof PlayerAbility) {
                ((PlayerAbility) ability).onRightClickBlock(event);
            }
        }
    }

    public void onPlayerRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        AbilityData data = DataHandler.getData(player, DataHandler.ABILITY_DATA);
        for (Ability<?> ability : data.getAbilities()) {
            if (ability instanceof PlayerAbility) {
                ((PlayerAbility) ability).onRightClickWithItem(event);
            }
        }
    }

    public void onPlayerRightClickEntity(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        AbilityData data = DataHandler.getData(player, DataHandler.ABILITY_DATA);
        for (Ability<?> ability : data.getAbilities()) {
            if (ability instanceof PlayerAbility) {
                ((PlayerAbility) ability).onRightClickEntity(event);
            }
        }
    }

    public void onPlayerLeftClickEmpty(PlayerInteractEvent.LeftClickEmpty event) {
        Player player = event.getEntity();
        AbilityData data = DataHandler.getData(player, DataHandler.ABILITY_DATA);
        for (Ability<?> ability : data.getAbilities()) {
            if (ability instanceof PlayerAbility) {
                ((PlayerAbility) ability).onLeftClickEmpty(event);
            }
        }
    }

    public void onPlayerLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        AbilityData data = DataHandler.getData(player, DataHandler.ABILITY_DATA);
        for (Ability<?> ability : data.getAbilities()) {
            if (ability instanceof PlayerAbility) {
                ((PlayerAbility) ability).onLeftClickBlock(event);
            }
        }
    }

    public void onLeftClickEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        AbilityData data = DataHandler.getData(player, DataHandler.ABILITY_DATA);
        for (Ability<?> ability : data.getAbilities()) {
            if (ability instanceof PlayerAbility) {
                ((PlayerAbility) ability).onLeftClickEntity(event);
            }
        }
    }

    public void onTakeDamage(LivingDamageEvent.Post event) {
        LivingEntity player = event.getEntity();
        AbilityData data = DataHandler.getData(player, DataHandler.ABILITY_DATA);
        for (Ability<?> ability : data.getAbilities()) {
            ability.onTakeDamage(event);
        }
    }

    public void onJump(LivingEvent.LivingJumpEvent event) {
        LivingEntity player = event.getEntity();
        AbilityData data = DataHandler.getData(player, DataHandler.ABILITY_DATA);
        for (Ability<?> ability : data.getAbilities()) {
            if (ability instanceof PlayerAbility) {
                ((PlayerAbility) ability).onJump(event);
            }
        }
    }

    public void onFall(LivingFallEvent event) {
        LivingEntity player = event.getEntity();
        AbilityData data = DataHandler.getData(player, DataHandler.ABILITY_DATA);
        for (Ability<?> ability : data.getAbilities()) {
            if (ability instanceof PlayerAbility) {
                ((PlayerAbility) ability).onFall(event);
            }
        }
    }
}
