package com.bobmowzie.mowziesmobs.client.model.tools.geckolib;

import com.bobmowzie.mowziesmobs.client.model.tools.MathUtils;
import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.cache.model.GeoBone;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;

/**
 * GeckoLib 4 style mutable bone over an immutable GeckoLib 5 {@link GeoBone}.
 * Rotation includes the baked base rotation, as in GeckoLib 4, so upstream model code keeps its maths.
 * {@code MowzieGeoEntityRenderer} walks these instead of GeckoLib's own bone tree.
 */
public class MowzieGeoBone {
    public record InitialSnapshot(float getRotX, float getRotY, float getRotZ, float getOffsetX, float getOffsetY, float getOffsetZ, float getScaleX, float getScaleY, float getScaleZ) {}

    private final GeoBone source;
    private final String name;
    @Nullable
    private final MowzieGeoBone parent;
    private final List<MowzieGeoBone> children = new ArrayList<>();

    private float pivotX, pivotY, pivotZ;
    private float rotX, rotY, rotZ;
    private float posX, posY, posZ;
    private float scaleX = 1, scaleY = 1, scaleZ = 1;
    private boolean hidden;
    private boolean childrenHidden;
    private InitialSnapshot initialSnapshot;

    public Matrix4f rotationOverride;
    public boolean inheritRotation = true;
    public boolean inheritTranslation = true;
    protected boolean forceMatrixTransform = false;
    private boolean isDynamicJoint = false;

    private boolean trackingMatrices;
    private final Matrix4f modelSpaceMatrix = new Matrix4f();
    private final Matrix4f localSpaceMatrix = new Matrix4f();
    private final Matrix4f worldSpaceMatrix = new Matrix4f();
    private final Matrix3f worldSpaceNormal = new Matrix3f();
    private Matrix4f pose = new Matrix4f();

    public MowzieGeoBone(GeoBone source, @Nullable MowzieGeoBone parent) {
        this.source = source;
        this.name = source.name();
        this.parent = parent;
        this.pivotX = source.pivotX();
        this.pivotY = source.pivotY();
        this.pivotZ = source.pivotZ();
        this.rotX = source.baseRotX();
        this.rotY = source.baseRotY();
        this.rotZ = source.baseRotZ();
        saveInitialSnapshot();
        for (GeoBone child : source.children()) {
            children.add(new MowzieGeoBone(child, this));
        }
    }

    /** Copy for dynamic chains: draws the same cubes, keeps the non-dynamic children. */
    public MowzieGeoBone(MowzieGeoBone geoBone) {
        this.source = geoBone.source;
        this.name = geoBone.getName() + "_chain";
        this.parent = null;
        this.pivotX = geoBone.pivotX;
        this.pivotY = geoBone.pivotY;
        this.pivotZ = geoBone.pivotZ;
        this.setPos(geoBone.getPos());
        this.setRot(geoBone.getRot());
        this.setScale(geoBone.getScale());
        this.saveInitialSnapshot();
        this.children.addAll(geoBone.children.stream().filter(b -> !b.isDynamicJoint()).toList());
    }

    public GeoBone getSource() {
        return source;
    }

    public String getName() {
        return name;
    }

    @Nullable
    public MowzieGeoBone getParent() {
        return parent;
    }

    public List<MowzieGeoBone> getChildBones() {
        return children;
    }

    public void saveInitialSnapshot() {
        initialSnapshot = new InitialSnapshot(rotX, rotY, rotZ, posX, posY, posZ, scaleX, scaleY, scaleZ);
    }

    public InitialSnapshot getInitialSnapshot() {
        return initialSnapshot;
    }

    public void resetToInitial() {
        rotX = initialSnapshot.getRotX();
        rotY = initialSnapshot.getRotY();
        rotZ = initialSnapshot.getRotZ();
        posX = initialSnapshot.getOffsetX();
        posY = initialSnapshot.getOffsetY();
        posZ = initialSnapshot.getOffsetZ();
        scaleX = initialSnapshot.getScaleX();
        scaleY = initialSnapshot.getScaleY();
        scaleZ = initialSnapshot.getScaleZ();
    }

    /** Adds GeckoLib 5's keyframe values for this frame on top of the initial pose. */
    public void applyAnimation(@Nullable BoneSnapshot snapshot) {
        if (snapshot == null) return;
        rotX += snapshot.getRotX();
        rotY += snapshot.getRotY();
        rotZ += snapshot.getRotZ();
        posX += snapshot.getTranslateX();
        posY += snapshot.getTranslateY();
        posZ += snapshot.getTranslateZ();
        scaleX *= snapshot.getScaleX();
        scaleY *= snapshot.getScaleY();
        scaleZ *= snapshot.getScaleZ();
        hidden |= snapshot.isHidden();
        childrenHidden |= snapshot.areChildrenHidden();
    }

    // GeckoLib 4 accessors
    public float getRotX() { return rotX; }
    public float getRotY() { return rotY; }
    public float getRotZ() { return rotZ; }
    public void setRotX(float x) { rotX = x; }
    public void setRotY(float y) { rotY = y; }
    public void setRotZ(float z) { rotZ = z; }
    public void updateRotation(float x, float y, float z) { setRot(x, y, z); }

    public float getPosX() { return posX; }
    public float getPosY() { return posY; }
    public float getPosZ() { return posZ; }
    public void setPosX(float x) { posX = x; }
    public void setPosY(float y) { posY = y; }
    public void setPosZ(float z) { posZ = z; }
    public void updatePosition(float x, float y, float z) { setPos(x, y, z); }

    public float getScaleX() { return scaleX; }
    public float getScaleY() { return scaleY; }
    public float getScaleZ() { return scaleZ; }
    public void setScaleX(float x) { scaleX = x; }
    public void setScaleY(float y) { scaleY = y; }
    public void setScaleZ(float z) { scaleZ = z; }
    public void updateScale(float x, float y, float z) { setScale(x, y, z); }

    public float getPivotX() { return pivotX; }
    public float getPivotY() { return pivotY; }
    public float getPivotZ() { return pivotZ; }
    public void setPivotX(float x) { pivotX = x; }
    public void setPivotY(float y) { pivotY = y; }
    public void setPivotZ(float z) { pivotZ = z; }
    public void updatePivot(float x, float y, float z) { pivotX = x; pivotY = y; pivotZ = z; }

    public boolean isHidden() { return hidden; }
    /** Hides the children too, as GeckoLib 4 did; {@link #setChildrenHidden} can differ afterwards. */
    public void setHidden(boolean hidden) {
        this.hidden = hidden;
        this.childrenHidden = hidden;
    }
    public boolean isHidingChildren() { return childrenHidden; }
    public void setChildrenHidden(boolean hideChildren) { this.childrenHidden = hideChildren; }

    // Position utils
    public void addPos(Vec3 vec) {
        addPos((float) vec.x(), (float) vec.y(), (float) vec.z());
    }

    public void addPos(float x, float y, float z) {
        addPosX(x);
        addPosY(y);
        addPosZ(z);
    }

    public void addPos(double x, double y, double z) {
        addPosX(x);
        addPosY(y);
        addPosZ(z);
    }

    public void addPosX(float x) { setPosX(getPosX() + x); }
    public void addPosX(double x) { setPosX(getPosX() + (float) x); }
    public void addPosY(float y) { setPosY(getPosY() + y); }
    public void addPosY(double y) { setPosY(getPosY() + (float) y); }
    public void addPosZ(float z) { setPosZ(getPosZ() + z); }
    public void addPosZ(double z) { setPosZ(getPosZ() + (float) z); }

    public void setPos(Vec3 vec) {
        setPos((float) vec.x(), (float) vec.y(), (float) vec.z());
    }

    public void setPos(float x, float y, float z) {
        setPosX(x);
        setPosY(y);
        setPosZ(z);
    }

    public Vec3 getPos() {
        return new Vec3(getPosX(), getPosY(), getPosZ());
    }

    // Rotation utils
    public void addRot(Vec3 vec) {
        addRot((float) vec.x(), (float) vec.y(), (float) vec.z());
    }

    public void addRot(float x, float y, float z) {
        addRotX(x);
        addRotY(y);
        addRotZ(z);
    }

    public void addRotX(float x) { setRotX(getRotX() + x); }
    public void addRotY(float y) { setRotY(getRotY() + y); }
    public void addRotZ(float z) { setRotZ(getRotZ() + z); }

    public void addRot(double x, double y, double z) {
        addRotX(x);
        addRotY(y);
        addRotZ(z);
    }

    public void addRotX(double x) { setRotX(getRotX() + (float) x); }
    public void addRotY(double y) { setRotY(getRotY() + (float) y); }
    public void addRotZ(double z) { setRotZ(getRotZ() + (float) z); }

    public void setRot(Vector3d vec) {
        setRot((float) vec.x(), (float) vec.y(), (float) vec.z());
    }

    public void setRot(Vec3 vec) {
        setRot((float) vec.x(), (float) vec.y(), (float) vec.z());
    }

    public void setRot(float x, float y, float z) {
        setRotX(x);
        setRotY(y);
        setRotZ(z);
    }

    public Vector3d getRot() {
        return new Vector3d(getRotX(), getRotY(), getRotZ());
    }

    // Scale utils
    public void multiplyScale(Vec3 vec) {
        multiplyScale((float) vec.x(), (float) vec.y(), (float) vec.z());
    }

    public void multiplyScale(float x, float y, float z) {
        setScaleX(getScaleX() * x);
        setScaleY(getScaleY() * y);
        setScaleZ(getScaleZ() * z);
    }

    public void setScale(Vec3 vec) {
        setScale((float) vec.x(), (float) vec.y(), (float) vec.z());
    }

    public void setScale(Vector3d vec) {
        setScale((float) vec.x(), (float) vec.y(), (float) vec.z());
    }

    public void setScale(float x, float y, float z) {
        setScaleX(x);
        setScaleY(y);
        setScaleZ(z);
    }

    public void setScale(float scale) {
        setScale(scale, scale, scale);
    }

    public Vector3d getScale() {
        return new Vector3d(getScaleX(), getScaleY(), getScaleZ());
    }

    public void addRotationOffsetFromBone(MowzieGeoBone source) {
        setRotX(getRotX() + source.getRotX() - source.getInitialSnapshot().getRotX());
        setRotY(getRotY() + source.getRotY() - source.getInitialSnapshot().getRotY());
        setRotZ(getRotZ() + source.getRotZ() - source.getInitialSnapshot().getRotZ());
    }

    public void setForceMatrixTransform(boolean forceMatrixTransform) {
        this.forceMatrixTransform = forceMatrixTransform;
    }

    public boolean isForceMatrixTransform() {
        return forceMatrixTransform;
    }

    // Matrix tracking, filled by MowzieGeoEntityRenderer while it walks the bones
    public boolean isTrackingMatrices() {
        return trackingMatrices;
    }

    public void setTrackingMatrices(boolean trackingMatrices) {
        this.trackingMatrices = trackingMatrices;
    }

    public Matrix4f getModelSpaceMatrix() {
        setTrackingMatrices(true);
        return modelSpaceMatrix;
    }

    public void setModelSpaceMatrix(Matrix4f matrix) {
        modelSpaceMatrix.set(matrix);
    }

    public Matrix4f getLocalSpaceMatrix() {
        setTrackingMatrices(true);
        return localSpaceMatrix;
    }

    public void setLocalSpaceMatrix(Matrix4f matrix) {
        localSpaceMatrix.set(matrix);
    }

    public Matrix4f getWorldSpaceMatrix() {
        setTrackingMatrices(true);
        return worldSpaceMatrix;
    }

    public void setWorldSpaceMatrix(Matrix4f matrix) {
        worldSpaceMatrix.set(matrix);
    }

    public Matrix3f getWorldSpaceNormal() {
        return worldSpaceNormal;
    }

    public void setWorldSpaceNormal(Matrix3f normal) {
        worldSpaceNormal.set(normal);
    }

    public Vector3d getWorldPosition() {
        Vector4f vec = getWorldSpaceMatrix().transform(new Vector4f(0, 0, 0, 1));
        return new Vector3d(vec.x(), vec.y(), vec.z());
    }

    public Vector3d getModelPosition() {
        Vector4f vec = getModelSpaceMatrix().transform(new Vector4f(0, 0, 0, 1));
        return new Vector3d(-vec.x() * 16f, vec.y() * 16f, vec.z() * 16f);
    }

    public Vector3d getLocalPosition() {
        Vector4f vec = getLocalSpaceMatrix().transform(new Vector4f(0, 0, 0, 1));
        return new Vector3d(vec.x(), vec.y(), vec.z());
    }

    public Matrix4f getModelRotationMat() {
        Matrix4f matrix = new Matrix4f(getModelSpaceMatrix());
        removeMatrixTranslation(matrix);
        return matrix;
    }

    public static void removeMatrixTranslation(Matrix4f matrix) {
        matrix.m30(0);
        matrix.m31(0);
        matrix.m32(0);
    }

    public void setModelXformOverride(Matrix4f mat) {
        rotationOverride = mat;
    }

    public void setWorldPos(Entity entity, Vec3 worldPos, float delta) {
        PoseStack matrixStack = new PoseStack();
        float dx = (float) (entity.xOld + (entity.getX() - entity.xOld) * delta);
        float dy = (float) (entity.yOld + (entity.getY() - entity.yOld) * delta);
        float dz = (float) (entity.zOld + (entity.getZ() - entity.zOld) * delta);
        matrixStack.translate(dx, dy, dz);
        float dYaw = Mth.rotLerp(delta, entity.yRotO, entity.getYRot());
        matrixStack.rotate(MathUtils.quatFromRotationXYZ(0, -dYaw + 180, 0, true));
        matrixStack.scale(-1, -1, 1);
        matrixStack.translate(0, -1.5f, 0);
        PoseStack.Pose matrixEntry = matrixStack.last();
        Matrix4f matrix4f = matrixEntry.pose();
        matrix4f.invert();

        Vector4f vec = new Vector4f((float) worldPos.x(), (float) worldPos.y(), (float) worldPos.z(), 1);
        vec.mul(matrix4f);
        setPosX(vec.x() * 16);
        setPosY(vec.y() * 16);
        setPosZ(vec.z() * 16);
    }

    public void setDynamicJoint(boolean dynamicJoint) {
        isDynamicJoint = dynamicJoint;
    }

    public boolean isDynamicJoint() {
        return isDynamicJoint;
    }

    public void setPose(Matrix4f pose) {
        this.pose = pose;
    }

    public Matrix4f getPose() {
        setTrackingMatrices(true);
        return pose;
    }
}
