package com.cruzer.simpleboats.entity.vehicle;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class BoatPartEntity extends Entity {
    private static final EntityDataAccessor<Integer> PARENT_ID = SynchedEntityData.defineId(BoatPartEntity.class,
            EntityDataSerializers.INT);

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
     * Sets the parent entity of this part.
     *
     * @param parent the parent entity
     */
    public void setParent(Entity parent) {
        this.entityData.set(PARENT_ID, parent.getId());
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
        return true;
    }

    /**
     * Checks if this entity can collide with another entity.
     *
     * @param entity the other entity
     * @return true if the entity can collide
     */
    @Override
    public boolean canCollideWith(Entity entity) {
        return true;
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
}
