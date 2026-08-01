package com.cruzer.simpleboats.entity.vehicle;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class BoatPartEntity extends Entity {
    private static final EntityDataAccessor<Integer> PARENT_ID = SynchedEntityData.defineId(BoatPartEntity.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RELATIVE_X = SynchedEntityData.defineId(BoatPartEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RELATIVE_Y = SynchedEntityData.defineId(BoatPartEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RELATIVE_Z = SynchedEntityData.defineId(BoatPartEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PART_WIDTH = SynchedEntityData.defineId(BoatPartEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PART_HEIGHT = SynchedEntityData.defineId(BoatPartEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> IS_COLLIDABLE = SynchedEntityData.defineId(BoatPartEntity.class,
            EntityDataSerializers.BOOLEAN);

    private EntityDimensions dimensions = EntityDimensions.scalable(1.0f, 1.0f);

    /**
     * Constructs a new BoatPartEntity.
     *
     * @param type  the entity type
     * @param level the level the entity belongs to
     */
    public BoatPartEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    /**
     * Defines the synchronized data parameters for this entity.
     *
     * @param builder the synchronized entity data builder
     */
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(PARENT_ID, -1);
        builder.define(RELATIVE_X, 0.0f);
        builder.define(RELATIVE_Y, 0.0f);
        builder.define(RELATIVE_Z, 0.0f);
        builder.define(PART_WIDTH, 1.0f);
        builder.define(PART_HEIGHT, 1.0f);
        builder.define(IS_COLLIDABLE, false);
    }

    /**
     * Reads additional save data from ValueInput.
     *
     * @param input the value input to read from
     */
    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    /**
     * Adds additional save data to ValueOutput.
     *
     * @param output the value output to write to
     */
    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }

    /**
     * Called when a synchronized data parameter is updated.
     *
     * @param accessor the updated data accessor
     */
    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (PART_WIDTH.equals(accessor) || PART_HEIGHT.equals(accessor)) {
            updateDimensions();
        }
    }

    /**
     * Updates the entity dimensions based on the synchronized data.
     */
    private void updateDimensions() {
        float width = this.entityData.get(PART_WIDTH);
        float height = this.entityData.get(PART_HEIGHT);
        if (width > 0.0f && height > 0.0f) {
            this.dimensions = EntityDimensions.scalable(width, height);
            this.refreshDimensions();
        }
    }

    /**
     * Sets the relative offset, dimensions and collision state of this part.
     *
     * @param x          the relative X offset
     * @param y          the relative Y offset
     * @param z          the relative Z offset
     * @param width      the width of the part
     * @param height     the height of the part
     * @param collidable whether the part blocks physical movement
     */
    public void setRelativeDetails(float x, float y, float z, float width, float height, boolean collidable) {
        this.entityData.set(RELATIVE_X, x);
        this.entityData.set(RELATIVE_Y, y);
        this.entityData.set(RELATIVE_Z, z);
        this.entityData.set(PART_WIDTH, width);
        this.entityData.set(PART_HEIGHT, height);
        this.entityData.set(IS_COLLIDABLE, collidable);
        updateDimensions();
    }

    /**
     * Marks the current part state dirty so it is sent to clients after spawning.
     */
    public void syncRelativeDetails() {
        this.entityData.set(RELATIVE_X, this.entityData.get(RELATIVE_X), true);
        this.entityData.set(RELATIVE_Y, this.entityData.get(RELATIVE_Y), true);
        this.entityData.set(RELATIVE_Z, this.entityData.get(RELATIVE_Z), true);
        this.entityData.set(PART_WIDTH, this.entityData.get(PART_WIDTH), true);
        this.entityData.set(PART_HEIGHT, this.entityData.get(PART_HEIGHT), true);
        this.entityData.set(IS_COLLIDABLE, this.entityData.get(IS_COLLIDABLE), true);
    }

    /**
     * Retrieves the dimensions of this entity for the given pose.
     *
     * @param pose the entity pose
     * @return the dimensions of the entity
     */
    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.dimensions;
    }

    /**
     * Sets the parent entity of this part.
     *
     * @param parent the parent entity
     */
    public void setParent(Entity parent) {
        this.entityData.set(PARENT_ID, parent.getId(), true);
    }

    /**
     * Retrieves the parent entity of this part.
     *
     * @return the parent entity, or null if not found
     */
    public Entity getParent() {
        int id = this.entityData.get(PARENT_ID);
        return id == -1 ? null : this.level().getEntity(id);
    }

    /**
     * Checks if this entity can be collided with.
     *
     * @param entity the entity checking collision
     * @return true if the entity can be collided with
     */
    @Override
    public boolean canBeCollidedWith(Entity entity) {
        Entity parent = getParent();
        if (parent == null) return false;
        if (entity == parent || parent.hasPassenger(entity)) return false;
        return this.entityData.get(IS_COLLIDABLE);
    }

    /**
     * Checks if this entity can collide with another entity.
     *
     * @param entity the other entity
     * @return true if the entity can collide
     */
    @Override
    public boolean canCollideWith(Entity entity) {
        Entity parent = getParent();
        if (parent == null) return false;
        if (entity == parent || parent.hasPassenger(entity)) return false;
        return this.entityData.get(IS_COLLIDABLE);
    }

    public boolean isPartCollidable() {
        return this.entityData.get(IS_COLLIDABLE);
    }

    /**
     * Returns this part's world-space box for the parent's current position and rotation.
     */
    public AABB getBoundingBoxAtParent(Entity parent) {
        float yawRad = parent.getYRot() * ((float) Math.PI / 180F);
        double localX = this.entityData.get(RELATIVE_X);
        double localY = this.entityData.get(RELATIVE_Y);
        double localZ = this.entityData.get(RELATIVE_Z);
        double worldX = parent.getX() + localX * Math.cos(yawRad) - localZ * Math.sin(yawRad);
        double worldZ = parent.getZ() + localX * Math.sin(yawRad) + localZ * Math.cos(yawRad);
        float width = this.entityData.get(PART_WIDTH);
        float height = this.entityData.get(PART_HEIGHT);
        double halfWidth = width / 2.0;

        return new AABB(
                worldX - halfWidth,
                parent.getY() + localY,
                worldZ - halfWidth,
                worldX + halfWidth,
                parent.getY() + localY + height,
                worldZ + halfWidth
        );
    }

    /**
     * Checks if this entity is pickable.
     *
     * @return true if the entity can be picked/interacted with
     */
    @Override
    public boolean isPickable() {
        return true;
    }

    /**
     * Checks if this entity should be saved to the level data.
     *
     * @return false to prevent saving parts independently
     */
    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    /**
     * Forwards server-side damage taken by this part to its parent entity.
     *
     * @param level  the server level
     * @param source the source of the damage
     * @param amount the amount of damage
     * @return true if the damage was handled
     */
    @SuppressWarnings("deprecation")
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        Entity parent = getParent();
        if (parent != null) {
            parent.hurt(source, amount);
            return true;
        }
        return false;
    }

    /**
     * Forwards client-side damage taken by this part to its parent entity.
     *
     * @param source the source of the damage
     * @return true if the damage was handled
     */
    @Override
    public boolean hurtClient(DamageSource source) {
        Entity parent = getParent();
        if (parent != null) {
            return parent.hurtClient(source);
        }
        return false;
    }

    /**
     * Forwards interactions with this part to its parent entity.
     *
     * @param player the player interacting
     * @param hand   the hand used for interaction
     * @param vec    the position vector of the interaction
     * @return the interaction result
     */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 vec) {
        Entity parent = getParent();
        return parent != null ? parent.interact(player, hand, vec) : InteractionResult.PASS;
    }

    public void updatePartPosition() {
        Entity parent = getParent();
        if (parent == null || parent.isRemoved()) {
            return;
        }

        float yawRad = parent.getYRot() * ((float) Math.PI / 180F);
        double localX = this.entityData.get(RELATIVE_X);
        double localY = this.entityData.get(RELATIVE_Y);
        double localZ = this.entityData.get(RELATIVE_Z);

        double worldX = localX * Math.cos(yawRad) - localZ * Math.sin(yawRad);
        double worldZ = localX * Math.sin(yawRad) + localZ * Math.cos(yawRad);

        this.setPos(parent.getX() + worldX, parent.getY() + localY, parent.getZ() + worldZ);
    }

    /**
     * Ticks this entity, updating its position relative to its parent.
     */
    @Override
    public void tick() {
        super.tick();

        Entity parent = getParent();

        if (parent == null || parent.isRemoved()) {
            if (!this.level().isClientSide()) {
                this.discard();
            }
            return;
        }

        updatePartPosition();
    }
}
