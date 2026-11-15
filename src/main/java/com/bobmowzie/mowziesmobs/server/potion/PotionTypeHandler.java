package com.bobmowzie.mowziesmobs.server.potion;

import net.minecraft.core.registries.BuiltInRegistries;
import com.bobmowzie.mowziesmobs.MMCommon;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import com.bobmowzie.mowziesmobs.platform.DeferredHolder;
import com.bobmowzie.mowziesmobs.platform.DeferredRegister;

/**
 * Created by BobMowzie on 1/10/2019.
 */
public final class PotionTypeHandler {
    private PotionTypeHandler() {}
    
	public static final DeferredRegister<Potion> REG = DeferredRegister.create(BuiltInRegistries.POTION, MMCommon.MODID);

    public static final DeferredHolder<Potion, Potion> POISON_RESIST = REG.register("poison_resist", () -> new Potion("poison_resist", new MobEffectInstance(EffectHandler.POISON_RESIST, 3600)));
    public static final DeferredHolder<Potion, Potion> LONG_POISON_RESIST = REG.register("long_poison_resist", () -> new Potion("long_poison_resist", new MobEffectInstance(EffectHandler.POISON_RESIST, 9600)));

    // Brewing mixes are data recipes in 26.x: data/mowziesmobs/recipe/brewing.
}
