package dev.shieldvisuals.mixin;

import dev.shieldvisuals.ShieldVisuals;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	@Inject(method = "<init>", at = @At("TAIL"))
	private void shieldvisuals$init(CallbackInfo ci) {
		ShieldVisuals.reset();
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void shieldvisuals$tick(CallbackInfo ci) {
		ShieldVisuals.tick((LocalPlayer) (Object) this);
	}
}
