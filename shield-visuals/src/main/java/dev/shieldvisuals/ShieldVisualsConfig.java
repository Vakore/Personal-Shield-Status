package dev.shieldvisuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tunable values, stored in config/shieldvisuals.json.
 * <p>
 * All directions are written for a shield held in the RIGHT hand and are mirrored automatically
 * for a left-hand shield. Distances are in first-person arm-space units (the vanilla arm sits at
 * x=0.56, y=-0.52, z=-0.72), angles are in degrees.
 * Positive yaw turns the shield's face outward (to the right for a right-hand shield),
 * positive offsetX moves it outward (to the right for a right-hand shield).
 */
public final class ShieldVisualsConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** How far the shield sinks while it is disabled (on cooldown). 1.0 is enough to hide it. */
	public float cooldownDrop = 1.0F;
	/** Height change per tick while sinking/rising. 0.4 matches the vanilla equip animation. */
	public float cooldownSpeed = 0.4F;

	/**
	 * Mode A (default, "simple"): stage 1 = the normal NOT-blocking pose turned simpleWindupYaw outward,
	 * stage 2 = the vanilla blocking pose turned simplePendingYaw outward, stage 3 = vanilla.
	 * Set to false for Mode B (the windup and pending values below). Every stage in both modes has
	 * yaw (outward turn), pitch, roll and offsets (X = outward, Y = up, Z = toward you).
	 */
	public boolean simpleStages = true;
	public float simpleWindupYaw = 20.0F;
	public float simpleWindupPitch = 0.0F;
	public float simpleWindupRoll = 0.0F;
	public float simpleWindupOffsetX = 0.0F;
	public float simpleWindupOffsetY = 0.0F;
	public float simpleWindupOffsetZ = 0.0F;
	public float simplePendingYaw = 10.0F;
	public float simplePendingPitch = 0.0F;
	public float simplePendingRoll = 0.0F;
	public float simplePendingOffsetX = 0.0F;
	public float simplePendingOffsetY = 0.0F;
	public float simplePendingOffsetZ = 0.0F;
	/** Rotation pivot for the not-blocking pose (right-hand space), roughly the shield's centre. */
	public float idlePivotX = 0.26F;
	public float idlePivotY = 0.26F;
	public float idlePivotZ = -0.34F;

	/** Mode B ("detailed"), stage 1: block delay not yet elapsed on the client. */
	public float windupYaw = 50.0F;
	public float windupPitch = 0.0F;
	public float windupRoll = 0.0F;
	public float windupOffsetX = 0.25F;
	public float windupOffsetY = 0.0F;
	public float windupOffsetZ = 0.0F;

	/** Mode B, stage 2: client delay elapsed, server has not confirmed yet. */
	public float pendingYaw = 30.0F;
	public float pendingPitch = 0.0F;
	public float pendingRoll = 0.0F;
	public float pendingOffsetX = 0.0F;
	public float pendingOffsetY = 0.0F;
	public float pendingOffsetZ = 0.0F;

	/** Point (right-hand space) the stage rotations pivot around: roughly the shield's centre. */
	public float pivotX = -0.05F;
	public float pivotY = 0.35F;
	public float pivotZ = -0.4F;

	/**
	 * true: "server confirmed" means the server's using-item echo arrived AND the block delay has
	 * also passed since then, i.e. the earliest moment the client can know the server's block is
	 * really active. false: confirmed as soon as the echo arrives.
	 */
	public boolean waitForServerBlockDelay = true;

	public static ShieldVisualsConfig INSTANCE = new ShieldVisualsConfig();

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("shieldvisuals.json");
	}

	public static void load() {
		Path path = path();
		try {
			if (Files.exists(path)) {
				try (Reader reader = Files.newBufferedReader(path)) {
					ShieldVisualsConfig loaded = GSON.fromJson(reader, ShieldVisualsConfig.class);
					if (loaded != null) {
						INSTANCE = loaded;
					}
				}
			}
		} catch (Exception e) {
			ShieldVisuals.LOGGER.warn("Failed to load {}, using defaults", path, e);
		}
		// (Re)write so newly added fields appear with their defaults.
		save();
	}

	public static void save() {
		Path path = path();
		try (Writer writer = Files.newBufferedWriter(path)) {
			GSON.toJson(INSTANCE, writer);
		} catch (Exception e) {
			ShieldVisuals.LOGGER.warn("Failed to save {}", path, e);
		}
	}
}
