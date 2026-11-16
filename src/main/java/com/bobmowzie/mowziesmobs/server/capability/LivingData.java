package com.bobmowzie.mowziesmobs.server.capability;

import net.minecraft.nbt.NbtOps;
import com.google.common.collect.Maps;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import com.bobmowzie.mowziesmobs.platform.NbtSerializable;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class LivingData implements NbtSerializable {
    float lastDamage = 0;
    boolean hasSunblock;
    private final Map<Holder<MobEffect>, MobEffectInstance> eclipsedEffects = Maps.newHashMap();

    public void setLastDamage(float damage) {
        lastDamage = damage;
    }

    public float getLastDamage() {
        return lastDamage;
    }

    public void setHasSunblock(boolean hasSunblock) {
        this.hasSunblock = hasSunblock;
    }

    public boolean getHasSunblock() {
        return hasSunblock;
    }

    public void tick(LivingEntity entity) {
//            if (!hasSunblock && entity.isPotionActive(EffectHandler.SUNBLOCK)) hasSunblock = true;
    }

    public void eclipseEffect(MobEffectInstance mobEffectInstance) {
        eclipsedEffects.put(mobEffectInstance.getEffect(), mobEffectInstance);
    }

    public void unEclipseEffects(LivingEntity entity) {
        if (!this.eclipsedEffects.isEmpty()) {
            for (MobEffectInstance mobeffectinstance : this.eclipsedEffects.values()) {
                entity.addEffect(mobeffectinstance);
            }
            this.eclipsedEffects.clear();
        }
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag compound = new CompoundTag();
        if (!this.eclipsedEffects.isEmpty()) {
            ListTag listtag = new ListTag();

            for (MobEffectInstance mobeffectinstance : this.eclipsedEffects.values()) {
                MobEffectInstance.CODEC.encodeStart(NbtOps.INSTANCE, mobeffectinstance).ifSuccess(listtag::add);
            }

            compound.put("eclipsed_effects", listtag);
        }
        return compound;
    }

    @Override
    public void deserializeNBT(CompoundTag compound) {
        if (compound.contains("eclipsed_effects")) {
            ListTag listtag = compound.getListOrEmpty("eclipsed_effects");

            for (int i = 0; i < listtag.size(); i++) {
                MobEffectInstance mobeffectinstance = MobEffectInstance.CODEC.parse(NbtOps.INSTANCE, listtag.get(i)).result().orElse(null);
                if (mobeffectinstance != null) {
                    this.eclipsedEffects.put(mobeffectinstance.getEffect(), mobeffectinstance);
                }
            }
        }
    }
}
