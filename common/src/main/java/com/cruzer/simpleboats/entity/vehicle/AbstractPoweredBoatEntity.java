package com.cruzer.simpleboats.entity.vehicle;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.AABB;
import java.util.List;
import java.util.function.Supplier;

public abstract class AbstractPoweredBoatEntity extends Boat
{
    protected static final EntityDataAccessor<Boolean> UP_INPUT =
            SynchedEntityData.defineId(AbstractPoweredBoatEntity.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Boolean> DOWN_INPUT =
            SynchedEntityData.defineId(AbstractPoweredBoatEntity.class, EntityDataSerializers.BOOLEAN);

    protected static final EntityDataAccessor<Float> POWER_THRUST_LEVEL =
            SynchedEntityData.defineId(AbstractPoweredBoatEntity.class, EntityDataSerializers.FLOAT);

    protected boolean leftInput;
    protected boolean rightInput;

    protected BoatPartEntity[] parts = new BoatPartEntity[0];
    private boolean partsInitialized = false;

    protected static final float DRAG_COMPENSATOR = 0.9f;

    public AbstractPoweredBoatEntity(EntityType<? extends Boat> entityType, Level world, Supplier<Item> supplier)
    {
        super(entityType, world, supplier);
    }

    public float getPowerLevel()
    {
        return this.entityData.get(POWER_THRUST_LEVEL);
    }
    public float getYawVelocity()
    {
        return this.deltaRotation;
    }
    public Status getBoatStatus()
    {
        return this.getStatus();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(UP_INPUT, false);
        builder.define(DOWN_INPUT, false);
        builder.define(POWER_THRUST_LEVEL, 0.0f);
    }

    @Override
    protected int getMaxPassengers()
    {
        return getPoweredBoatMaxPax();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(
            Entity pax,
            EntityDimensions dimensions,
            float scaleFactor
    )
    {
        int index = this.getPassengers().indexOf(pax);
        double y = this.rideHeight(dimensions);

        Vec3 offset = getPaxOffsets(index, y + 0.15);

        return offset.yRot(-this.getYawRad());
    }

    @Override
    protected double rideHeight(EntityDimensions dimensions)
    {
        return 0.4 + dimensions.height() * 0.25;
    }

    @Override
    protected void positionRider(Entity pax, MoveFunction pos)
    {
        super.positionRider(pax, pos);
        this.clampRotation(pax);
    }

    protected Vec3 getPaxOffsets(int index, double y)
    {
        return switch (index)
        {
            case 3 -> new Vec3(-0.5, y,  0.6); // front-left
            case 4 -> new Vec3( 0.5, y,  0.6); // front-right
            case 1 -> new Vec3(-0.5, y, -0.8); // back-left
            case 2 -> new Vec3( 0.5, y, -0.8); // back-right
            case 0 -> new Vec3(0, y + 0.35, -2); // back-center, driver
            default -> Vec3.ZERO;
        };
    }

    protected float getYawRad()
    {
        return this.getYRot() * ((float)Math.PI / 180F);
    }

    public float getForwardSpeed()
    {
        Vec3 vel = this.getDeltaMovement();

        float yawRad = getYawRad();

        double forwardX = -Mth.sin(yawRad);
        double forwardZ =  Mth.cos(yawRad);

        return Mth.abs((float)(vel.x * forwardX + vel.z * forwardZ));
    }

    protected void setPowerLevel(float throttle)
    {
        this.entityData.set(POWER_THRUST_LEVEL, throttle);
    }

    public void applyThrottleIntent(Player player, boolean up, boolean down) {
        if (this.getControllingPassenger() != player) return;

        this.entityData.set(UP_INPUT, up);
        this.entityData.set(DOWN_INPUT, down);
    }

    protected void applyPower()
    {
        float powerLevel = this.entityData.get(POWER_THRUST_LEVEL);

        if (this.entityData.get(UP_INPUT)) {
            powerLevel += getPowerControlRate();
        }
        if (this.entityData.get(DOWN_INPUT)) {
            powerLevel -= getPowerControlRate();
        }

        powerLevel = Mth.clamp(powerLevel, getMinPowerLevel(), 1.0f);
        setPowerLevel(powerLevel);
    }

    protected void applyPoweredMovement(float powerLevel)
    {
        float thrust = powerLevel * getPowerThrust();

        float yawRad = getYawRad();

        Vec3 boost = new Vec3(
                -Mth.sin(yawRad) * thrust,
                0.0,
                Mth.cos(yawRad) * thrust
        );

        this.setDeltaMovement(this.getDeltaMovement().add(boost));
    }

    protected abstract void applyTurning();

    @Override
    public void setInput(boolean left, boolean right, boolean forward, boolean back)
    {
        this.leftInput = left;
        this.rightInput = right;
    }

    @Override
    public void tick()
    {
        if (!this.level().isClientSide() && !partsInitialized) {
            initializeParts();
            partsInitialized = true;
        } else if (this.level().isClientSide() && this.parts.length < getExpectedPartsCount()) {
            findPartsOnClient();
        }

        boolean canUpdateMovement = this.isLocalInstanceAuthoritative();
        boolean isServer = !this.level().isClientSide();
        boolean hasDriver = this.getControllingPassenger() instanceof Player;

        if(hasDriver)
        {
            if (isServer){
                applyPower();
            }
        }
        else
        {
            resetPower();
        }

        if (canUpdateMovement)
        {
            float powerLevel = getPowerLevel();
            applyTurning();
            applyPoweredMovement(powerLevel);

            if (!isServer)
            {
                clientVisualTick(powerLevel);
            }
        }

        super.tick();

        for (BoatPartEntity part : parts) {
            if (part != null) {
                part.updatePartPosition();
            }
        }

        // Auto-climb / vault logic for players in water trying to climb onto the boat
        if (this.level() != null) {
            for (Player player : this.level().players()) {
                if (player.isInWater() && player.getDeltaMovement().y > 0.03) {
                    AABB playerBox = player.getBoundingBox();
                    boolean nearBoat = false;

                    if (this.getBoundingBox().inflate(0.5).intersects(playerBox)) {
                        nearBoat = true;
                    } else {
                        for (BoatPartEntity part : parts) {
                            if (part != null && part.getBoundingBox().inflate(0.5).intersects(playerBox)) {
                                nearBoat = true;
                                break;
                            }
                        }
                    }

                    if (nearBoat) {
                        double deckY = this.getY() + 0.8;
                        if (player.getY() >= this.getY() - 1.2 && player.getY() < deckY) {
                            Vec3 vel = player.getDeltaMovement();
                            if (vel.y < 0.25) {
                                player.setDeltaMovement(vel.x, 0.35, vel.z);
                                player.hurtMarked = true;
                            }
                        }
                    }
                }
            }
        }

        // Push out of walls to prevent clipping/entering solid blocks during movement or rotation
        if (this.level() != null && (!this.level().isClientSide() || this.isLocalInstanceAuthoritative())) {
            Vec3 totalPush = Vec3.ZERO;
            for (HullCollisionPart part : getHullCollisionParts()) {
                AABB box = getCollisionBox(part);
                for (net.minecraft.world.phys.shapes.VoxelShape shape : this.level().getBlockCollisions(this, box)) {
                    if (shape.isEmpty()) continue;
                    for (AABB blockBox : shape.toAabbs()) {
                        if (!box.intersects(blockBox)) continue;

                        double pushX = 0;
                        if (box.getCenter().x > blockBox.getCenter().x) {
                            pushX = blockBox.maxX - box.minX;
                        } else {
                            pushX = blockBox.minX - box.maxX;
                        }

                        double pushZ = 0;
                        if (box.getCenter().z > blockBox.getCenter().z) {
                            pushZ = blockBox.maxZ - box.minZ;
                        } else {
                            pushZ = blockBox.minZ - box.maxZ;
                        }

                        if (Math.abs(pushX) < Math.abs(pushZ)) {
                            totalPush = totalPush.add(pushX, 0, 0);
                            box = box.move(pushX, 0, 0);
                        } else {
                            totalPush = totalPush.add(0, 0, pushZ);
                            box = box.move(0, 0, pushZ);
                        }
                    }
                }
            }
            if (totalPush.lengthSqr() > 0.0001) {
                this.setPos(this.getX() + totalPush.x, this.getY() + totalPush.y, this.getZ() + totalPush.z);
                for (BoatPartEntity part : parts) {
                    if (part != null) {
                        part.updatePartPosition();
                    }
                }
            }
        }
    }

    protected void resetPower()
    {
        setPowerLevel(0.0f);
    }

    protected void clientVisualTick(float powerLevel)
    {
        // Client-side visual effects can be implemented in subclasses
    }

    protected abstract float getPowerControlRate();
    protected abstract float getPowerThrust();
    protected abstract float getMinPowerLevel();
    protected abstract int getPoweredBoatMaxPax();
    protected abstract int getExpectedPartsCount();

    /**
     * Initializes the sub-hitbox part entities.
     */
    protected void initializeParts() {
        parts = createParts();
        for (BoatPartEntity part : parts) {
            part.setParent(this);
            part.setPos(this.getX(), this.getY(), this.getZ());
            this.level().addFreshEntity(part);
            part.syncRelativeDetails();
        }
    }

    private void findPartsOnClient() {
        java.util.List<BoatPartEntity> foundParts = new java.util.ArrayList<>();
        AABB searchBox = this.getBoundingBox().inflate(12.0);
        for (Entity entity : this.level().getEntities(this, searchBox)) {
            if (entity instanceof BoatPartEntity part) {
                if (part.getParent() == this) {
                    foundParts.add(part);
                }
            }
        }
        if (!foundParts.isEmpty()) {
            this.parts = foundParts.toArray(new BoatPartEntity[0]);
        }
    }

    /**
     * Creates the array of parts for this boat.
     *
     * @return the array of boat part entities
     */
    protected BoatPartEntity[] createParts() {
        return new BoatPartEntity[0];
    }

    /**
     * Removes the entity from the level and discards all sub-parts.
     *
     * @param reason the reason for removal
     */
    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        for (BoatPartEntity part : parts) {
            part.discard();
        }
    }

    @Override
    public void move(MoverType moverType, Vec3 movement) {
        Vec3 resolvedMovement = movement;
        for (HullCollisionPart part : getHullCollisionParts()) {
            resolvedMovement = Entity.collideBoundingBox(
                    this,
                    resolvedMovement,
                    getCollisionBox(part),
                    this.level(),
                    List.of()
            );
        }

        super.move(moverType, resolvedMovement);
        for (BoatPartEntity part : parts) {
            if (part != null) {
                part.updatePartPosition();
            }
        }
    }

    protected abstract List<HullCollisionPart> getHullCollisionParts();

    protected record HullCollisionPart(float x, float y, float z, float width, float height) {
    }

    private AABB getCollisionBox(HullCollisionPart part) {
        float yawRad = this.getYRot() * ((float) Math.PI / 180F);
        double worldX = this.getX() + part.x() * Math.cos(yawRad) - part.z() * Math.sin(yawRad);
        double worldZ = this.getZ() + part.x() * Math.sin(yawRad) + part.z() * Math.cos(yawRad);
        double halfWidth = part.width() / 2.0;

        return new AABB(
                worldX - halfWidth,
                this.getY() + part.y(),
                worldZ - halfWidth,
                worldX + halfWidth,
                this.getY() + part.y() + part.height(),
                worldZ + halfWidth
        );
    }
}
