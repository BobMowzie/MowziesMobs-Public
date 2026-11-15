package com.bobmowzie.mowziesmobs.server.item;

import com.bobmowzie.mowziesmobs.server.entity.EntityHandler;
import com.bobmowzie.mowziesmobs.server.entity.grottol.EntityGrottol;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;

import java.util.UUID;

public class ItemCapturedGrottol extends Item {
    public ItemCapturedGrottol(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        Direction facing = context.getClickedFace();
        InteractionHand hand = context.getHand();
        Level world = context.getLevel();
        if (context.getClickedFace() == Direction.DOWN) {
            return InteractionResult.FAIL;
        }
        BlockPos location = pos.relative(facing);
        ItemStack stack = player.getItemInHand(hand);
        if (!player.mayUseItemAt(location, facing, stack)) {
            return InteractionResult.FAIL;
        }
        if (!world.isClientSide()) {
            EntityGrottol grottol = new EntityGrottol(EntityHandler.GROTTOL.get(), world);
            CustomData data = stack.get(DataComponents.CUSTOM_DATA);
            if (data != null) {
                setData(grottol, data.copyTag().getCompoundOrEmpty("EntityTag"));
            }
            grottol.snapTo(location, 0, 0);
            lookAtPlayer(grottol, player);
            grottol.finalizeSpawn((ServerLevelAccessor) world, ((ServerLevelAccessor) world).getCurrentDifficultyAt(location), EntitySpawnReason.MOB_SUMMONED, null);
            world.addFreshEntity(grottol);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }

    private void setData(EntityGrottol grottol, CompoundTag compound) {
        CompoundTag data = save(grottol);
        UUID id = grottol.getUUID();
        data.merge(compound);
        grottol.load(TagValueInput.create(ProblemReporter.DISCARDING, grottol.registryAccess(), data));
        grottol.setUUID(id);
    }

    private void lookAtPlayer(EntityGrottol grottol, Player player) {
        LookControl helper = new LookControl(grottol);
        helper.setLookAt(player, 180, 90);
        helper.tick();
        /*GoalSelector ai = grottol.goalSelector;
        Set<GoalSelector.EntityAITaskEntry> tasks = Sets.newLinkedHashSet(ai..taskEntries);
        ai.taskEntries.removeIf(entry -> !(entry.action instanceof LookAtGoal));
        grottol.getRNG().setSeed("IS MATh RElatEd tO ScIENCe?".hashCode());
        ai.onUpdateTasks();
        grottol.getRNG().setSeed(new Random().nextLong());
        ai.taskEntries.clear();
        ai.taskEntries.addAll(tasks);*/
    }

    public ItemStack create(EntityGrottol grottol) {
        ItemStack stack = new ItemStack(this);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put("EntityTag", save(grottol)));
        return stack;
    }

    private static CompoundTag save(EntityGrottol grottol) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, grottol.registryAccess());
        grottol.saveWithoutId(output);
        return output.buildResult();
    }
}
