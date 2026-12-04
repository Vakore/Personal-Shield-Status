package dev.shieldvisuals.mixin;

import dev.shieldvisuals.ShieldVisuals;
import dev.shieldvisuals.ShieldVisualsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Simple mode, stage 1: show the normal (not-blocking) shield model while the block delay runs.
 * The "using_item" model condition checks for the exact ItemStack being used, so resolving the
 * model from a copy of the stack selects the not-blocking variant, with all components (patterns) kept.
 */
@Mixin(FirstPersonHandsAndItems.class)
public abstract class FirstPersonHandsAndItemsMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void shieldvisuals$idleModelDuringWindup(LocalPlayer player, float partialTicks, FirstPersonHandsAndItemsRenderState state, CallbackInfo ci) {
		if (!ShieldVisualsConfig.INSTANCE.simpleStages) {
			return;
		}
		for (InteractionHand hand : InteractionHand.values()) {
			if (ShieldVisuals.getStage(player, hand) != ShieldVisuals.Stage.WINDUP) {
				continue;
			}
			boolean isMainHand = hand == InteractionHand.MAIN_HAND;
			ItemStack shown = isMainHand ? state.mainHandItem : state.offHandItem;
			if (!ShieldVisuals.isShield(shown)) {
				continue;
			}
			HumanoidArm arm = isMainHand ? player.getMainArm() : player.getMainArm().getOpposite();
			ItemDisplayContext context = arm == HumanoidArm.RIGHT ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
			ItemStackRenderState renderState = isMainHand ? state.mainHandRenderState : state.offHandRenderState;
			renderState.clear();
			Minecraft.getInstance().getItemModelResolver()
				.updateForTopItem(renderState, shown.copy(), context, player.level(), player, player.getId() + context.ordinal());
		}
	}
}
