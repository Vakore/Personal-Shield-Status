package dev.shieldvisuals;

import dev.shieldvisuals.mixin.LivingEntityAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.component.BlocksAttacks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client-side tracking of the local player's shield state. Everything here is updated on the
 * client thread at the end of {@link LocalPlayer#tick()} and read while rendering the first-person hands.
 */
public final class ShieldVisuals implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("shieldvisuals");

	public enum Stage {
		/** Not blocking with a shield (or fully confirmed): plain vanilla rendering. */
		VANILLA,
		/** Block delay (5 ticks for a vanilla shield) not yet up on the client. */
		WINDUP,
		/** Client delay is up, but the server has not confirmed the block yet. */
		PENDING
	}

	// Cooldown lowering, indexed by InteractionHand.ordinal(); 0 = normal, 1 = fully lowered.
	private static final float[] lowered = new float[2];
	private static final float[] loweredO = new float[2];

	// Matching client-predicted uses against the server's echoes of them.
	private static boolean wasLocalUsing;
	private static boolean wasServerUsing;
	private static int localStarts;
	private static int serverStarts;
	/** Ticks since the server's using-item flag (for the current use) was first seen, -1 if not using. */
	private static int serverUseTicks = -1;
	private static InteractionHand serverHand = InteractionHand.MAIN_HAND;

	@Override
	public void onInitializeClient() {
		ShieldVisualsConfig.load();
	}

	public static boolean isShield(ItemStack stack) {
		return !stack.isEmpty() && stack.getItem() instanceof ShieldItem;
	}

	public static void tick(LocalPlayer player) {
		ShieldVisualsConfig cfg = ShieldVisualsConfig.INSTANCE;

		for (InteractionHand hand : InteractionHand.values()) {
			int i = hand.ordinal();
			ItemStack stack = player.getItemInHand(hand);
			boolean disabled = isShield(stack) && player.getCooldowns().isOnCooldown(stack);
			loweredO[i] = lowered[i];
			lowered[i] = Mth.clamp(lowered[i] + (disabled ? cfg.cooldownSpeed : -cfg.cooldownSpeed), 0.0F, 1.0F);
		}

		boolean localUsing = player.isUsingItem();
		byte flags = player.getEntityData().get(LivingEntityAccessor.shieldvisuals$getLivingEntityFlags());
		boolean serverUsing = (flags & 1) != 0;
		InteractionHand hand = (flags & 2) != 0 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;

		if (localUsing && !wasLocalUsing) {
			localStarts++;
		}
		if (serverUsing && (!wasServerUsing || hand != serverHand)) {
			serverStarts++;
			serverUseTicks = 0;
		} else if (serverUsing) {
			serverUseTicks++;
		} else {
			serverUseTicks = -1;
		}
		if (!localUsing && !serverUsing) {
			// Both sides idle: resynchronise (covers uses the server rejected).
			localStarts = 0;
			serverStarts = 0;
		}

		wasLocalUsing = localUsing;
		wasServerUsing = serverUsing;
		serverHand = hand;
	}

	public static void reset() {
		lowered[0] = lowered[1] = loweredO[0] = loweredO[1] = 0.0F;
		wasLocalUsing = wasServerUsing = false;
		localStarts = serverStarts = 0;
		serverUseTicks = -1;
	}

	public static float getLowered(InteractionHand hand, float partialTicks) {
		int i = hand.ordinal();
		return Mth.lerp(partialTicks, loweredO[i], lowered[i]);
	}


	public static Stage getStage(LocalPlayer player, InteractionHand hand) {
		if (!player.isUsingItem() || player.getUsedItemHand() != hand) {
			return Stage.VANILLA;
		}
		ItemStack useItem = player.getUseItem();
		if (!isShield(useItem)) {
			return Stage.VANILLA;
		}
		BlocksAttacks blocksAttacks = useItem.get(DataComponents.BLOCKS_ATTACKS);
		int delay = blocksAttacks == null ? 0 : blocksAttacks.blockDelayTicks();

		if (player.getItemBlockingWith() == null) {
			return Stage.WINDUP;
		}

		int required = ShieldVisualsConfig.INSTANCE.waitForServerBlockDelay ? delay : 0;
		boolean confirmed = wasServerUsing
			&& serverHand == hand
			&& serverStarts >= localStarts // the latest server echo belongs to this use, not a stale one
			&& serverUseTicks >= required;
		return confirmed ? Stage.VANILLA : Stage.PENDING;
	}
}
