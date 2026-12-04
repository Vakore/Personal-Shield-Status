package dev.shieldvisuals.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
	/** The synced flags byte; bit 1 = using item, bit 2 = off hand. Only the server sets these for the local player. */
	@Accessor("DATA_LIVING_ENTITY_FLAGS")
	static EntityDataAccessor<Byte> shieldvisuals$getLivingEntityFlags() {
		throw new AssertionError();
	}
}
