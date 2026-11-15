package com.bobmowzie.mowziesmobs.server.item;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.config.ConfigHandler;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;
import java.util.Map;

public class MaterialHandler {
    public static final TagKey<Item> REPAIRS_UMVUTHANA_MASK = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MMCommon.MODID, "repairs_umvuthana_mask"));
    public static final TagKey<Item> REPAIRS_GEOMANCER_ARMOR = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MMCommon.MODID, "repairs_geomancer_armor"));

    // Base values; the configurable multipliers are applied in ItemHandler.modifyComponents
    public static final ArmorMaterial SOL_VISAGE_MATERIAL = new ArmorMaterial(7,
            Map.of(ArmorType.HELMET, ArmorMaterials.GOLD.defense().get(ArmorType.HELMET)),
            ArmorMaterials.GOLD.enchantmentValue(), ArmorMaterials.GOLD.equipSound(),
            ArmorMaterials.GOLD.toughness(), ArmorMaterials.GOLD.knockbackResistance(),
            ItemTags.REPAIRS_GOLD_ARMOR, asset("sol_visage"));

    public static final ArmorMaterial UMVUTHANA_MASK_MATERIAL = new ArmorMaterial(5,
            Map.of(ArmorType.HELMET, ArmorMaterials.LEATHER.defense().get(ArmorType.HELMET)),
            ArmorMaterials.LEATHER.enchantmentValue(), ArmorMaterials.LEATHER.equipSound(),
            ArmorMaterials.LEATHER.toughness(), ArmorMaterials.LEATHER.knockbackResistance(),
            REPAIRS_UMVUTHANA_MASK, asset("umvuthana_mask"));

    public static final ArmorMaterial ARMOR_WROUGHT_HELM = new ArmorMaterial(15,
            Map.of(ArmorType.HELMET, ArmorMaterials.IRON.defense().get(ArmorType.HELMET)),
            ArmorMaterials.IRON.enchantmentValue(), ArmorMaterials.IRON.equipSound(),
            ArmorMaterials.IRON.toughness(), 0.1f,
            ItemTags.REPAIRS_IRON_ARMOR, asset("wrought_helm"));

    public static final ArmorMaterial GEOMANCER_ARMOR_MATERIAL = new ArmorMaterial(33,
            Map.of(ArmorType.BOOTS, 2, ArmorType.LEGGINGS, 6, ArmorType.CHESTPLATE, 7, ArmorType.HELMET, 2),
            ArmorMaterials.IRON.enchantmentValue(), ArmorMaterials.IRON.equipSound(),
            ArmorMaterials.IRON.toughness(), 0,
            REPAIRS_GEOMANCER_ARMOR, asset("geomancer_armor"));

    private static ResourceKey<EquipmentAsset> asset(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(MMCommon.MODID, name));
    }

    public static ItemAttributeModifiers configuredAttributes(ArmorMaterial material, ArmorType type, ConfigHandler.ArmorConfig config) {
        float defenseMultiplier = config.damageReductionMultiplier.get().floatValue();
        Map<ArmorType, Integer> defense = new EnumMap<>(ArmorType.class);
        material.defense().forEach((armorType, value) -> defense.put(armorType, (int) (value * defenseMultiplier)));
        return new ArmorMaterial(material.durability(), defense, material.enchantmentValue(), material.equipSound(),
                material.toughness() * config.toughnessMultiplier.get().floatValue(), material.knockbackResistance(),
                material.repairIngredient(), material.assetId()).createAttributes(type);
    }
}
