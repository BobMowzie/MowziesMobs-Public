package com.bobmowzie.mowziesmobs.client.model.tools.geckolib;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/**
 * Keeps one tree of {@link MowzieGeoBone}s per baked model. The renderer selects the tree for the current pass,
 * resets it, adds the keyframe values and then calls {@link #setCustomAnimations}, as GeckoLib 4 did.
 */
public abstract class MowzieGeoModel<T extends GeoAnimatable> extends GeoModel<T> {
    private record BoneTree(List<MowzieGeoBone> roots, Map<String, MowzieGeoBone> byName) {}

    private final Map<BakedGeoModel, BoneTree> trees = new WeakHashMap<>();
    private BoneTree current;

    public MowzieGeoModel() {
    }

    public void setCustomAnimations(T animatable, long instanceId, MowzieAnimationState<T> animationState) {
    }

    public abstract Identifier getModelResource(T animatable);

    public abstract Identifier getTextureResource(T animatable);

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return getModelResource(MowzieGeoModel.<T>animatableOf(renderState));
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return getTextureResource(MowzieGeoModel.<T>animatableOf(renderState));
    }

    @Override
    public void addAdditionalStateData(T animatable, Object relatedObject, GeoRenderState renderState) {
        super.addAdditionalStateData(animatable, relatedObject, renderState);
        renderState.addGeckolibData(MowzieDataTickets.ANIMATABLE, animatable);
    }

    @SuppressWarnings("unchecked")
    public static <A> A animatableOf(GeoRenderState renderState) {
        return (A) renderState.getGeckolibData(MowzieDataTickets.ANIMATABLE);
    }

    /** Selects the bone tree for this baked model, reset to its initial pose plus this frame's keyframes. */
    public List<MowzieGeoBone> prepareBones(BakedGeoModel bakedModel) {
        current = trees.computeIfAbsent(bakedModel, MowzieGeoModel::buildTree);
        for (MowzieGeoBone bone : current.byName().values()) {
            bone.resetToInitial();
            bone.applyAnimation(bone.getSource().frameSnapshot);
        }
        return current.roots();
    }

    private static BoneTree buildTree(BakedGeoModel bakedModel) {
        List<MowzieGeoBone> roots = new java.util.ArrayList<>();
        Map<String, MowzieGeoBone> byName = new HashMap<>();
        for (GeoBone bone : bakedModel.topLevelBones()) {
            MowzieGeoBone root = new MowzieGeoBone(bone, null);
            roots.add(root);
            index(root, byName);
        }
        return new BoneTree(roots, byName);
    }

    private static void index(MowzieGeoBone bone, Map<String, MowzieGeoBone> byName) {
        byName.put(bone.getName(), bone);
        for (MowzieGeoBone child : bone.getChildBones()) {
            index(child, byName);
        }
    }

    public Optional<MowzieGeoBone> getBone(String boneName) {
        if (current == null) return Optional.empty();
        return Optional.ofNullable(current.byName().get(boneName));
    }

    public MowzieGeoBone getMowzieBone(String boneName) {
        return getBone(boneName).orElse(null);
    }

    public boolean isInitialized() {
        return current != null;
    }

    public float getControllerValueInverted(String controllerName) {
        if (!isInitialized()) return 1.0f;
        Optional<MowzieGeoBone> bone = getBone(controllerName);
        if (bone.isEmpty()) return 1.0f;
        return 1.0f - bone.get().getPosX();
    }

    public float getControllerValue(String controllerName) {
        if (!isInitialized()) return 0.0f;
        Optional<MowzieGeoBone> bone = getBone(controllerName);
        if (bone.isEmpty()) return 0.0f;
        return bone.get().getPosX();
    }

    public double poweredWave(double x, double speed, double offset, double power) {
        return Math.pow(((Math.cos(x * speed + offset) + 1f) / 2.0f), power);
    }

    public double rootWave(double x, double speed, double offset, double power) {
        double baseValue = (Math.cos(x * speed + offset));
        if (baseValue < 0) {
            return (double) -Math.pow(-baseValue, power);
        }
        return (double) Math.pow(baseValue, power);
    }
}
