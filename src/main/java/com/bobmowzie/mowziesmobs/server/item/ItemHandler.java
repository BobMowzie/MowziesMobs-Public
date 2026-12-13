package com.bobmowzie.mowziesmobs.server.item;

import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.core.registries.BuiltInRegistries;
import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.config.ConfigHandler;
import com.bobmowzie.mowziesmobs.server.entity.EntityHandler;
import com.bobmowzie.mowziesmobs.server.entity.elokosa.PawType;
import com.bobmowzie.mowziesmobs.server.entity.umvuthana.MaskType;
import com.bobmowzie.mowziesmobs.server.sound.MMSounds;
import com.google.common.collect.ImmutableList;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.ProjectileDispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.List;
import net.minecraft.world.level.block.DispenserBlock;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import com.bobmowzie.mowziesmobs.platform.DeferredHolder;
import com.bobmowzie.mowziesmobs.platform.DeferredRegister;

public class ItemHandler {
    // Default attribute values
    private static final int NEGATE_ATTACK_DAMAGE = -2; // 2 as base set for players
    private static final int NEGATE_ATTACK_SPEED = -4; // 4 as base from the attribute

    public static Style TOOLTIP_STYLE = Style.EMPTY.withColor(TextColor.fromLegacyFormat(ChatFormatting.GRAY));

    public static final DeferredRegister<Item> REG = DeferredRegister.create(BuiltInRegistries.ITEM, MMCommon.MODID);

    public static final DeferredHolder<Item, ItemFoliaathSeed> FOLIAATH_SEED = REG.register("foliaath_seed", () -> new ItemFoliaathSeed(new Item.Properties()));
    public static final DeferredHolder<Item, ItemMobRemover> MOB_REMOVER = REG.register("mob_remover", () -> new ItemMobRemover(new Item.Properties()));
    public static final DeferredHolder<Item, ItemWroughtAxe> WROUGHT_AXE = REG.register("wrought_axe", () -> new ItemWroughtAxe(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, ItemWroughtHelm> WROUGHT_HELMET = REG.register("wrought_helmet", () -> new ItemWroughtHelm(new Item.Properties().rarity(Rarity.UNCOMMON).durability(/* Iron */ ArmorType.HELMET.getDurability(15))));
    public static final DeferredHolder<Item, ItemUmvuthanaMask> UMVUTHANA_MASK_FURY = REG.register("umvuthana_mask_fury", () -> new ItemUmvuthanaMask(MaskType.FURY, new Item.Properties().durability(/* Leather */ ArmorType.HELMET.getDurability(5))));
    public static final DeferredHolder<Item, ItemUmvuthanaMask> UMVUTHANA_MASK_FEAR = REG.register("umvuthana_mask_fear", () -> new ItemUmvuthanaMask(MaskType.FEAR, new Item.Properties().durability(/* Leather */ ArmorType.HELMET.getDurability(5))));
    public static final DeferredHolder<Item, ItemUmvuthanaMask> UMVUTHANA_MASK_RAGE = REG.register("umvuthana_mask_rage", () -> new ItemUmvuthanaMask(MaskType.RAGE, new Item.Properties().durability(/* Leather */ ArmorType.HELMET.getDurability(5))));
    public static final DeferredHolder<Item, ItemUmvuthanaMask> UMVUTHANA_MASK_BLISS = REG.register("umvuthana_mask_bliss", () -> new ItemUmvuthanaMask(MaskType.BLISS, new Item.Properties().durability(/* Leather */ ArmorType.HELMET.getDurability(5))));
    public static final DeferredHolder<Item, ItemUmvuthanaMask> UMVUTHANA_MASK_MISERY = REG.register("umvuthana_mask_misery", () -> new ItemUmvuthanaMask(MaskType.MISERY, new Item.Properties().durability(/* Leather */ ArmorType.HELMET.getDurability(5))));
    public static final DeferredHolder<Item, ItemUmvuthanaMask> UMVUTHANA_MASK_FAITH = REG.register("umvuthana_mask_faith", () -> new ItemUmvuthanaMask(MaskType.FAITH, new Item.Properties().durability(/* Leather */ ArmorType.HELMET.getDurability(5))));
    public static final List<DeferredHolder<Item, ItemUmvuthanaMask>> UMVUTHANA_MASKS = List.of(UMVUTHANA_MASK_FURY, UMVUTHANA_MASK_FEAR, UMVUTHANA_MASK_RAGE, UMVUTHANA_MASK_BLISS, UMVUTHANA_MASK_MISERY, UMVUTHANA_MASK_FAITH);
    public static final DeferredHolder<Item, ItemSolVisage> SOL_VISAGE = REG.register("sol_visage", () -> new ItemSolVisage(new Item.Properties().rarity(Rarity.RARE).durability(/* Golden */ ArmorType.HELMET.getDurability(7))));
    public static final DeferredHolder<Item, ItemDart> DART = REG.register("dart", () -> new ItemDart(new Item.Properties()));
    public static final DeferredHolder<Item, ItemSpear> SPEAR = REG.register("spear", () -> new ItemSpear(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, ItemBlowgun> BLOWGUN = REG.register("blowgun", () -> new ItemBlowgun(new Item.Properties().stacksTo(1).durability(300)));
    public static final DeferredHolder<Item, ItemGrantSunsBlessing> GRANT_SUNS_BLESSING = REG.register("grant_suns_blessing", () -> new ItemGrantSunsBlessing(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, ItemIceCrystal> ICE_CRYSTAL = REG.register("ice_crystal", () -> new ItemIceCrystal(new Item.Properties().durability(ConfigHandler.COMMON.TOOLS_AND_ABILITIES.ICE_CRYSTAL.durabilityValue).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, ItemCapturedGrottol> CAPTURED_GROTTOL = REG.register("captured_grottol", () -> new ItemCapturedGrottol(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, ItemGlowingJelly> GLOWING_JELLY = REG.register("glowing_jelly", () -> new ItemGlowingJelly(new Item.Properties().food(ItemGlowingJelly.GLOWING_JELLY_FOOD, ItemGlowingJelly.GLOWING_JELLY_CONSUMABLE)));
    public static final DeferredHolder<Item, ItemNagaFang> NAGA_FANG = REG.register("naga_fang", () -> new ItemNagaFang(new Item.Properties()));
    public static final DeferredHolder<Item, ItemNagaFangDagger> NAGA_FANG_DAGGER = REG.register("naga_fang_dagger", () -> new ItemNagaFangDagger(new Item.Properties()));
    public static final DeferredHolder<Item, ItemEarthrendGauntlet> EARTHREND_GAUNTLET = REG.register("earthrend_gauntlet", () -> new ItemEarthrendGauntlet(new Item.Properties().rarity(Rarity.RARE)));
    // Registered before the staff, which reads it as its repair item.
    public static final DeferredHolder<Item, ItemBluffRod> BLUFF_ROD = REG.register("bluff_rod", () -> new ItemBluffRod(new Item.Properties()));
    public static final DeferredHolder<Item, ItemSculptorStaff> SCULPTOR_STAFF = REG.register("sculptor_staff", () -> new ItemSculptorStaff(new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, ItemSandRake> SAND_RAKE = REG.register("sand_rake", () -> new ItemSandRake(new Item.Properties().durability(64)));
    public static final DeferredHolder<Item, ItemGeomancerArmor> GEOMANCER_BEADS = REG.register("geomancer_beads", () -> new ItemGeomancerArmor(ArmorType.HELMET, new Item.Properties().rarity(Rarity.UNCOMMON).durability(/* Diamond */ ArmorType.HELMET.getDurability(33))));
    public static final DeferredHolder<Item, ItemGeomancerArmor> GEOMANCER_ROBE = REG.register("geomancer_robe", () -> new ItemGeomancerArmor(ArmorType.CHESTPLATE, new Item.Properties().rarity(Rarity.UNCOMMON).durability(/* Diamond */ ArmorType.CHESTPLATE.getDurability(33))));
    public static final DeferredHolder<Item, ItemGeomancerArmor> GEOMANCER_BELT = REG.register("geomancer_belt", () -> new ItemGeomancerArmor(ArmorType.LEGGINGS, new Item.Properties().rarity(Rarity.UNCOMMON).durability(/* Diamond */ ArmorType.LEGGINGS.getDurability(33))));
    public static final DeferredHolder<Item, ItemGeomancerArmor> GEOMANCER_SANDALS = REG.register("geomancer_sandals", () -> new ItemGeomancerArmor(ArmorType.BOOTS, new Item.Properties().rarity(Rarity.UNCOMMON).durability(/* Diamond */ ArmorType.BOOTS.getDurability(33))));
    public static final DeferredHolder<Item, ItemElokosaPaw> ELOKOSA_PAW_FULL = REG.register("elokosa_paw_full", () -> new ItemElokosaPaw(PawType.FULL, new Item.Properties()));
    public static final DeferredHolder<Item, ItemElokosaPaw> ELOKOSA_PAW_GIBBOUS = REG.register("elokosa_paw_gibbous", () -> new ItemElokosaPaw(PawType.GIBBOUS, new Item.Properties()));
    public static final DeferredHolder<Item, ItemElokosaPaw> ELOKOSA_PAW_HALF = REG.register("elokosa_paw_half", () -> new ItemElokosaPaw(PawType.HALF, new Item.Properties()));
    public static final DeferredHolder<Item, ItemElokosaPaw> ELOKOSA_PAW_CRESCENT = REG.register("elokosa_paw_crescent", () -> new ItemElokosaPaw(PawType.CRESCENT, new Item.Properties()));
    public static final DeferredHolder<Item, ItemElokosaPaw> ELOKOSA_PAW_NEW = REG.register("elokosa_paw_new", () -> new ItemElokosaPaw(PawType.NEW, new Item.Properties()));
    public static final ImmutableList<DeferredHolder<Item, ItemElokosaPaw>> ELOKOSA_PAWS = ImmutableList.of(
            ELOKOSA_PAW_FULL,
            ELOKOSA_PAW_GIBBOUS,
            ELOKOSA_PAW_HALF,
            ELOKOSA_PAW_CRESCENT,
            ELOKOSA_PAW_NEW
    );

    public static final DeferredHolder<Item, Item> LOGO = REG.register("logo", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> PETIOLE_MUSIC_DISC = REG.register("music_disc_petiole", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(MMSounds.JUKEBOX_PETIOLE)));

    public static final DeferredHolder<Item, SpawnEggItem> FOLIAATH_SPAWN_EGG = REG.register("foliaath_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.FOLIAATH.get())));
    public static final DeferredHolder<Item, SpawnEggItem> WROUGHTNAUT_SPAWN_EGG = REG.register("wroughtnaut_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.WROUGHTNAUT.get())));
    public static final DeferredHolder<Item, SpawnEggItem> UMVUTHANA_SPAWN_EGG = REG.register("umvuthana_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.UMVUTHANA_MINION.get())));
    public static final DeferredHolder<Item, SpawnEggItem> UMVUTHANA_RAPTOR_SPAWN_EGG = REG.register("umvuthana_raptor_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.UMVUTHANA_RAPTOR.get())));
    public static final DeferredHolder<Item, SpawnEggItem> UMVUTHANA_CRANE_SPAWN_EGG = REG.register("umvuthana_crane_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.UMVUTHANA_CRANE.get())));
    public static final DeferredHolder<Item, SpawnEggItem> UMVUTHI_SPAWN_EGG = REG.register("umvuthi_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.UMVUTHI.get())));
    public static final DeferredHolder<Item, SpawnEggItem> FROSTMAW_SPAWN_EGG = REG.register("frostmaw_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.FROSTMAW.get())));
    public static final DeferredHolder<Item, SpawnEggItem> GROTTOL_SPAWN_EGG = REG.register("grottol_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.GROTTOL.get())));
    public static final DeferredHolder<Item, SpawnEggItem> LANTERN_SPAWN_EGG = REG.register("lantern_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.LANTERN.get())));
    public static final DeferredHolder<Item, SpawnEggItem> NAGA_SPAWN_EGG = REG.register("naga_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.NAGA.get())));
    public static final DeferredHolder<Item, SpawnEggItem> SCULPTOR_SPAWN_EGG = REG.register("sculptor_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.SCULPTOR.get())));
    public static final DeferredHolder<Item, SpawnEggItem> BLUFF_SPAWN_EGG = REG.register("bluff_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.BLUFF.get())));
    public static final DeferredHolder<Item, SpawnEggItem> ELOKOSA_SPAWN_EGG = REG.register("elokosa_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.ELOKOSA_FOLLOWER_TO_HOWLER.get())));
    public static final DeferredHolder<Item, SpawnEggItem> ELOKOSA_HOWLER_SPAWN_EGG = REG.register("elokosa_howler_spawn_egg", () -> new SpawnEggItem(new Item.Properties().spawnEgg(EntityHandler.ELOKOSA_HOWLER.get())));


    // TODO: Some tools missing
    public static void modifyComponents(DefaultItemComponentEvents.ModifyContext event) {
        if (!ConfigHandler.COMMON_CONFIG.isLoaded()) {
            // Should only be the case for data generation
            MMCommon.LOGGER.error("Could not modify default components due to config not being loaded yet");
            return;
        }

        event.modify(WROUGHT_AXE.get(), builder -> {
            if (!ConfigHandler.COMMON.TOOLS_AND_ABILITIES.AXE_OF_A_THOUSAND_METALS.breakable.get()) {
                builder.set(DataComponents.MAX_DAMAGE, null);
                builder.set(DataComponents.DAMAGE, null);
                builder.set(DataComponents.REPAIRABLE, null);
            }

            builder.set(DataComponents.ATTRIBUTE_MODIFIERS, toolAttributes(
                    ToolMaterial.IRON,
                    NEGATE_ATTACK_DAMAGE + ConfigHandler.COMMON.TOOLS_AND_ABILITIES.AXE_OF_A_THOUSAND_METALS.toolConfig.attackDamage.get().floatValue(),
                    NEGATE_ATTACK_SPEED + ConfigHandler.COMMON.TOOLS_AND_ABILITIES.AXE_OF_A_THOUSAND_METALS.toolConfig.attackSpeed.get().floatValue()
            ));
        });

        event.modify(SPEAR.get(), builder -> {
            builder.set(DataComponents.ATTRIBUTE_MODIFIERS, toolAttributes(
                    ToolMaterial.STONE,
                    NEGATE_ATTACK_DAMAGE + ConfigHandler.COMMON.TOOLS_AND_ABILITIES.SPEAR.toolConfig.attackDamage.get().floatValue(),
                    NEGATE_ATTACK_SPEED + ConfigHandler.COMMON.TOOLS_AND_ABILITIES.SPEAR.toolConfig.attackSpeed.get().floatValue()
            ).withModifierAdded(
                    Attributes.ENTITY_INTERACTION_RANGE,
                    new AttributeModifier(ItemSpear.SPEAR_REACH_ID, 1.5, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND
            ));
        });

        event.modify(NAGA_FANG_DAGGER.get(), builder -> {
            builder.set(DataComponents.ATTRIBUTE_MODIFIERS, toolAttributes(
                    ToolMaterial.STONE,
                    NEGATE_ATTACK_DAMAGE + ConfigHandler.COMMON.TOOLS_AND_ABILITIES.NAGA_FANG_DAGGER.toolConfig.attackDamage.get().floatValue(),
                    NEGATE_ATTACK_SPEED + ConfigHandler.COMMON.TOOLS_AND_ABILITIES.NAGA_FANG_DAGGER.toolConfig.attackSpeed.get().floatValue()
            ));
        });

        event.modify(EARTHREND_GAUNTLET.get(), builder -> {
            builder.set(DataComponents.MAX_DAMAGE, ConfigHandler.COMMON.TOOLS_AND_ABILITIES.EARTHREND_GAUNTLET.durability.get());
            builder.set(DataComponents.ENCHANTABLE, null);
            if (!ConfigHandler.COMMON.TOOLS_AND_ABILITIES.EARTHREND_GAUNTLET.breakable.get()) {
                builder.set(DataComponents.MAX_DAMAGE, null);
                builder.set(DataComponents.DAMAGE, null);
                builder.set(DataComponents.REPAIRABLE, null);
            }

            builder.set(DataComponents.ATTRIBUTE_MODIFIERS, toolAttributes(
                    ToolMaterial.STONE,
                    NEGATE_ATTACK_DAMAGE + ConfigHandler.COMMON.TOOLS_AND_ABILITIES.EARTHREND_GAUNTLET.toolConfig.attackDamage.get().floatValue(),
                    NEGATE_ATTACK_SPEED + ConfigHandler.COMMON.TOOLS_AND_ABILITIES.EARTHREND_GAUNTLET.toolConfig.attackSpeed.get().floatValue()
            ));
        });

        event.modify(SOL_VISAGE.get(), builder -> {
            builder.set(DataComponents.ATTRIBUTE_MODIFIERS, MaterialHandler.configuredAttributes(MaterialHandler.SOL_VISAGE_MATERIAL, ArmorType.HELMET, ConfigHandler.COMMON.TOOLS_AND_ABILITIES.SOL_VISAGE.armorConfig));
            if (!ConfigHandler.COMMON.TOOLS_AND_ABILITIES.SOL_VISAGE.breakable.get()) {
                builder.set(DataComponents.MAX_DAMAGE, null);
                builder.set(DataComponents.DAMAGE, null);
                builder.set(DataComponents.REPAIRABLE, null);
            }
        });

        event.modify(WROUGHT_HELMET.get(), builder -> {
            builder.set(DataComponents.ATTRIBUTE_MODIFIERS, MaterialHandler.configuredAttributes(MaterialHandler.ARMOR_WROUGHT_HELM, ArmorType.HELMET, ConfigHandler.COMMON.TOOLS_AND_ABILITIES.WROUGHT_HELM.armorConfig));
            if (!ConfigHandler.COMMON.TOOLS_AND_ABILITIES.WROUGHT_HELM.breakable.get()) {
                builder.set(DataComponents.MAX_DAMAGE, null);
                builder.set(DataComponents.DAMAGE, null);
                builder.set(DataComponents.REPAIRABLE, null);
            }
        });

        event.modify(SCULPTOR_STAFF.get(), builder -> {
            builder.set(DataComponents.ENCHANTABLE, null);
            builder.set(DataComponents.ATTRIBUTE_MODIFIERS, toolAttributes(
                    ToolMaterial.STONE,
                    NEGATE_ATTACK_DAMAGE + ConfigHandler.COMMON.TOOLS_AND_ABILITIES.SCULPTOR_STAFF.toolConfig.attackDamage.get().floatValue(),
                    NEGATE_ATTACK_SPEED + ConfigHandler.COMMON.TOOLS_AND_ABILITIES.SCULPTOR_STAFF.toolConfig.attackSpeed.get().floatValue()
            ));
            builder.set(DataComponents.MAX_DAMAGE, 200);
        });

        event.modify(ICE_CRYSTAL.get(), builder -> {
            builder.set(DataComponents.MAX_DAMAGE, ConfigHandler.COMMON.TOOLS_AND_ABILITIES.ICE_CRYSTAL.durability.get());
            builder.set(DataComponents.ENCHANTABLE, null);
        });

        for (DeferredHolder<Item, ItemUmvuthanaMask> mask : UMVUTHANA_MASKS) {
            event.modify(mask.get(), builder -> builder.set(DataComponents.ATTRIBUTE_MODIFIERS, MaterialHandler.configuredAttributes(MaterialHandler.UMVUTHANA_MASK_MATERIAL, ArmorType.HELMET, ConfigHandler.COMMON.TOOLS_AND_ABILITIES.UMVUTHANA_MASK.armorConfig)));
        }

        for (DeferredHolder<Item, ItemGeomancerArmor> piece : List.of(GEOMANCER_BEADS, GEOMANCER_ROBE, GEOMANCER_BELT, GEOMANCER_SANDALS)) {
            event.modify(piece.get(), builder -> builder.set(DataComponents.ATTRIBUTE_MODIFIERS, MaterialHandler.configuredAttributes(MaterialHandler.GEOMANCER_ARMOR_MATERIAL, piece.get().armorType, ConfigHandler.COMMON.TOOLS_AND_ABILITIES.GEOMANCER_ARMOR.armorConfig)));
        }

        for (DeferredHolder<Item, ItemElokosaPaw> item : ELOKOSA_PAWS) {
            event.modify(item.get(), builder -> {
                builder.set(DataComponents.MAX_DAMAGE, ConfigHandler.COMMON.TOOLS_AND_ABILITIES.ELOKOSA_PAW.numberOfUses.getAsInt());
            });
        }
    }

    private static ItemAttributeModifiers toolAttributes(ToolMaterial material, float attackDamage, float attackSpeed) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamage + material.attackDamageBonus(), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
    }

    public static void initializeDispenserBehaviors() {
        DispenserBlock.registerBehavior(DART.get(), new ProjectileDispenseBehavior(DART.get()));
    }
}