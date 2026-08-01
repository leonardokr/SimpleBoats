package com.cruzer.simpleboats.entity.vehicle;

/**
 * Holds the relative offsets, dimensions, and collision properties for all vehicle sub-hitboxes.
 *
 * <p>This configuration class centralizes the physical segment boundaries (hull, mast, and sail)
 * for the Sailboat and Motorboat entities. Modify these constants when the 3D models are updated
 * to ensure that the physical collision boxes remain aligned with the visual models.</p>
 */
public final class BoatHitboxConfig {
    private BoatHitboxConfig() {
    }

    // Sailboat main (center) hitbox and its adjacent hull segments.
    public static final float SAILBOAT_MAIN_WIDTH = 2.8f;
    public static final float SAILBOAT_MAIN_HEIGHT = 0.5f;

    public static final float SAILBOAT_MAIN_FRONT_X = 0.0f;
    public static final float SAILBOAT_MAIN_FRONT_Y = 0.0f;
    public static final float SAILBOAT_MAIN_FRONT_Z = 2.8f;
    public static final float SAILBOAT_MAIN_FRONT_WIDTH = 2.8f;
    public static final float SAILBOAT_MAIN_FRONT_HEIGHT = 0.8f;
    public static final boolean SAILBOAT_MAIN_FRONT_COLLIDABLE = true;

    public static final float SAILBOAT_MAIN_REAR_X = 0.0f;
    public static final float SAILBOAT_MAIN_REAR_Y = 0.0f;
    public static final float SAILBOAT_MAIN_REAR_Z = -2.8f;
    public static final float SAILBOAT_MAIN_REAR_WIDTH = 2.8f;
    public static final float SAILBOAT_MAIN_REAR_HEIGHT = 0.8f;
    public static final boolean SAILBOAT_MAIN_REAR_COLLIDABLE = true;

    // Sailboat mast and sail.
    public static final float SAILBOAT_MAST_X = 0.0f;
    public static final float SAILBOAT_MAST_Y = 0.5f;
    public static final float SAILBOAT_MAST_Z = 0.0f;
    public static final float SAILBOAT_MAST_WIDTH = 0.3f;
    public static final float SAILBOAT_MAST_HEIGHT = 6.5f;
    public static final boolean SAILBOAT_MAST_COLLIDABLE = true;

    public static final float SAILBOAT_SAIL_X = 0.0f;
    public static final float SAILBOAT_SAIL_Y = 2.6f;
    public static final float SAILBOAT_SAIL_Z = 0.0f;
    public static final float SAILBOAT_SAIL_WIDTH = 5.0f;
    public static final float SAILBOAT_SAIL_HEIGHT = 4.0f;
    public static final boolean SAILBOAT_SAIL_COLLIDABLE = false;

    // Sailboat bow.
    public static final float SAILBOAT_BOW_CENTER_X = 0.0f;
    public static final float SAILBOAT_BOW_CENTER_Y = 0.3f;
    public static final float SAILBOAT_BOW_CENTER_Z = 3.5f;
    public static final float SAILBOAT_BOW_CENTER_WIDTH = 1.7f;
    public static final float SAILBOAT_BOW_CENTER_HEIGHT = 1.0f;
    public static final boolean SAILBOAT_BOW_CENTER_COLLIDABLE = true;

    public static final float SAILBOAT_BOW_MID_X = 0.0f;
    public static final float SAILBOAT_BOW_MID_Y = 0.5f;
    public static final float SAILBOAT_BOW_MID_Z = 5.0f;
    public static final float SAILBOAT_BOW_MID_WIDTH = 1.5f;
    public static final float SAILBOAT_BOW_MID_HEIGHT = 1.2f;
    public static final boolean SAILBOAT_BOW_MID_COLLIDABLE = true;

    public static final float SAILBOAT_BOW_TIP_X = 0.0f;
    public static final float SAILBOAT_BOW_TIP_Y = 1.5f;
    public static final float SAILBOAT_BOW_TIP_Z = 6.0f;
    public static final float SAILBOAT_BOW_TIP_WIDTH = 0.6f;
    public static final float SAILBOAT_BOW_TIP_HEIGHT = 1.0f;
    public static final boolean SAILBOAT_BOW_TIP_COLLIDABLE = true;

    // Sailboat stern.
    public static final float SAILBOAT_STERN_CENTER_X = 0.0f;
    public static final float SAILBOAT_STERN_CENTER_Y = 0.3f;
    public static final float SAILBOAT_STERN_CENTER_Z = -3.5f;
    public static final float SAILBOAT_STERN_CENTER_WIDTH = 1.8f;
    public static final float SAILBOAT_STERN_CENTER_HEIGHT = 1.0f;
    public static final boolean SAILBOAT_STERN_CENTER_COLLIDABLE = true;

    public static final float SAILBOAT_STERN_MID_X = 0.0f;
    public static final float SAILBOAT_STERN_MID_Y = 0.5f;
    public static final float SAILBOAT_STERN_MID_Z = -5.0f;
    public static final float SAILBOAT_STERN_MID_WIDTH = 1.5f;
    public static final float SAILBOAT_STERN_MID_HEIGHT = 1.2f;
    public static final boolean SAILBOAT_STERN_MID_COLLIDABLE = true;

    public static final float SAILBOAT_STERN_TIP_X = 0.0f;
    public static final float SAILBOAT_STERN_TIP_Y = 1.5f;
    public static final float SAILBOAT_STERN_TIP_Z = -6.0f;
    public static final float SAILBOAT_STERN_TIP_WIDTH = 0.6f;
    public static final float SAILBOAT_STERN_TIP_HEIGHT = 1.0f;
    public static final boolean SAILBOAT_STERN_TIP_COLLIDABLE = true;

    // Motorboat main (center) hitbox and its adjacent hull segments.
    public static final float MOTORBOAT_MAIN_WIDTH = 2.8f;
    public static final float MOTORBOAT_MAIN_HEIGHT = 0.5f;

    public static final float MOTORBOAT_MAIN_FRONT_X = 0.0f;
    public static final float MOTORBOAT_MAIN_FRONT_Y = 0.0f;
    public static final float MOTORBOAT_MAIN_FRONT_Z = 2.8f;
    public static final float MOTORBOAT_MAIN_FRONT_WIDTH = 2.8f;
    public static final float MOTORBOAT_MAIN_FRONT_HEIGHT = 0.8f;
    public static final boolean MOTORBOAT_MAIN_FRONT_COLLIDABLE = true;

    public static final float MOTORBOAT_MAIN_REAR_X = 0.0f;
    public static final float MOTORBOAT_MAIN_REAR_Y = 0.0f;
    public static final float MOTORBOAT_MAIN_REAR_Z = -2.8f;
    public static final float MOTORBOAT_MAIN_REAR_WIDTH = 2.8f;
    public static final float MOTORBOAT_MAIN_REAR_HEIGHT = 0.8f;
    public static final boolean MOTORBOAT_MAIN_REAR_COLLIDABLE = true;

    // Motorboat bow.
    public static final float MOTORBOAT_BOW_CENTER_X = 0.0f;
    public static final float MOTORBOAT_BOW_CENTER_Y = 0.3f;
    public static final float MOTORBOAT_BOW_CENTER_Z = 3.5f;
    public static final float MOTORBOAT_BOW_CENTER_WIDTH = 1.7f;
    public static final float MOTORBOAT_BOW_CENTER_HEIGHT = 1.0f;
    public static final boolean MOTORBOAT_BOW_CENTER_COLLIDABLE = true;

    public static final float MOTORBOAT_BOW_MID_X = 0.0f;
    public static final float MOTORBOAT_BOW_MID_Y = 0.5f;
    public static final float MOTORBOAT_BOW_MID_Z = 5.0f;
    public static final float MOTORBOAT_BOW_MID_WIDTH = 1.5f;
    public static final float MOTORBOAT_BOW_MID_HEIGHT = 1.2f;
    public static final boolean MOTORBOAT_BOW_MID_COLLIDABLE = true;

    public static final float MOTORBOAT_BOW_TIP_X = 0.0f;
    public static final float MOTORBOAT_BOW_TIP_Y = 1.5f;
    public static final float MOTORBOAT_BOW_TIP_Z = 6.0f;
    public static final float MOTORBOAT_BOW_TIP_WIDTH = 0.6f;
    public static final float MOTORBOAT_BOW_TIP_HEIGHT = 1.0f;
    public static final boolean MOTORBOAT_BOW_TIP_COLLIDABLE = true;

    // Motorboat stern.
    public static final float MOTORBOAT_STERN_CENTER_X = 0.0f;
    public static final float MOTORBOAT_STERN_CENTER_Y = 0.3f;
    public static final float MOTORBOAT_STERN_CENTER_Z = -3.5f;
    public static final float MOTORBOAT_STERN_CENTER_WIDTH = 1.8f;
    public static final float MOTORBOAT_STERN_CENTER_HEIGHT = 1.0f;
    public static final boolean MOTORBOAT_STERN_CENTER_COLLIDABLE = true;

    public static final float MOTORBOAT_STERN_MID_X = 0.0f;
    public static final float MOTORBOAT_STERN_MID_Y = 0.5f;
    public static final float MOTORBOAT_STERN_MID_Z = -5.0f;
    public static final float MOTORBOAT_STERN_MID_WIDTH = 1.5f;
    public static final float MOTORBOAT_STERN_MID_HEIGHT = 1.2f;
    public static final boolean MOTORBOAT_STERN_MID_COLLIDABLE = true;

    public static final float MOTORBOAT_STERN_TIP_X = 0.0f;
    public static final float MOTORBOAT_STERN_TIP_Y = 1.5f;
    public static final float MOTORBOAT_STERN_TIP_Z = -6.0f;
    public static final float MOTORBOAT_STERN_TIP_WIDTH = 0.6f;
    public static final float MOTORBOAT_STERN_TIP_HEIGHT = 1.0f;
    public static final boolean MOTORBOAT_STERN_TIP_COLLIDABLE = true;
}
