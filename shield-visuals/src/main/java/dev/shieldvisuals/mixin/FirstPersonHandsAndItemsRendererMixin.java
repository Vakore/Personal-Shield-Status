package dev.shieldvisuals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.shieldvisuals.ShieldVisuals;
import dev.shieldvisuals.ShieldVisualsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {

	/** Right after the per-arm pushPose: sink a disabled shield (camera-aligned, before any arm/swing transform). */
	@Inject(
		method = "submitArmWithItem",
		at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER)
	)
	private void shieldvisuals$lowerDisabledShield(
		PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, float partialTicks, float xRot,
		InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight,
		PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, CallbackInfo ci
	) {
		if (!ShieldVisuals.isShield(itemStack)) {
			return;
		}
		float lowered = ShieldVisuals.getLowered(hand, partialTicks);
		if (lowered > 0.0F) {
			// Smoothstep so the sink/rise eases in and out.
			float eased = lowered * lowered * (3.0F - 2.0F * lowered);
			poseStack.translate(0.0F, -eased * ShieldVisualsConfig.INSTANCE.cooldownDrop, 0.0F);
		}
	}

	/** Just before the regular (non-crossbow) item is submitted: apply the blocking-stage pose. */
	@Inject(
		method = "submitArmWithItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V",
			ordinal = 1
		)
	)
	private void shieldvisuals$blockStagePose(
		PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, float partialTicks, float xRot,
		InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight,
		PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, CallbackInfo ci
	) {
		if (!ShieldVisuals.isShield(itemStack) || playerState.avatarRenderState == null) {
			return;
		}
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return;
		}
		ShieldVisuals.Stage stage = ShieldVisuals.getStage(player, hand);
		if (stage == ShieldVisuals.Stage.VANILLA) {
			return;
		}

		ShieldVisualsConfig cfg = ShieldVisualsConfig.INSTANCE;
		HumanoidArm mainArm = playerState.avatarRenderState.mainArm;
		HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? mainArm : mainArm.getOpposite();
		// +1 for a right-hand shield, -1 mirrors everything for a left-hand shield.
		float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;

		boolean windup = stage == ShieldVisuals.Stage.WINDUP;
		float yaw, pitch, roll, offsetX, offsetY, offsetZ;
		float pivotX = cfg.pivotX, pivotY = cfg.pivotY, pivotZ = cfg.pivotZ;
		if (cfg.simpleStages && windup) {
			// Mode A stage 1 renders the not-blocking model (see FirstPersonHandsAndItemsMixin), so pivot on its centre.
			yaw = cfg.simpleWindupYaw; pitch = cfg.simpleWindupPitch; roll = cfg.simpleWindupRoll;
			offsetX = cfg.simpleWindupOffsetX; offsetY = cfg.simpleWindupOffsetY; offsetZ = cfg.simpleWindupOffsetZ;
			pivotX = cfg.idlePivotX;
			pivotY = cfg.idlePivotY;
			pivotZ = cfg.idlePivotZ;
		} else if (cfg.simpleStages) {
			yaw = cfg.simplePendingYaw; pitch = cfg.simplePendingPitch; roll = cfg.simplePendingRoll;
			offsetX = cfg.simplePendingOffsetX; offsetY = cfg.simplePendingOffsetY; offsetZ = cfg.simplePendingOffsetZ;
		} else if (windup) {
			yaw = cfg.windupYaw; pitch = cfg.windupPitch; roll = cfg.windupRoll;
			offsetX = cfg.windupOffsetX; offsetY = cfg.windupOffsetY; offsetZ = cfg.windupOffsetZ;
		} else {
			yaw = cfg.pendingYaw; pitch = cfg.pendingPitch; roll = cfg.pendingRoll;
			offsetX = cfg.pendingOffsetX; offsetY = cfg.pendingOffsetY; offsetZ = cfg.pendingOffsetZ;
		}

		poseStack.translate(side * offsetX, offsetY, offsetZ);

		// Rotate about the shield's centre. Negative Y rotation turns the face toward +X (outward for the right hand).
		poseStack.translate(side * pivotX, pivotY, pivotZ);
		poseStack.rotateDegrees(Axis.YP, -side * yaw);
		poseStack.rotateDegrees(Axis.XP, pitch);
		poseStack.rotateDegrees(Axis.ZP, -side * roll);
		poseStack.translate(-side * pivotX, -pivotY, -pivotZ);
	}
}
