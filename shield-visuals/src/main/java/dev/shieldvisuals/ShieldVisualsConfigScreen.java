package dev.shieldvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntFunction;

/** Settings screen built from vanilla option widgets. Changes apply live and are saved on close. */
public class ShieldVisualsConfigScreen extends OptionsSubScreen {
	private static final String KEY = "shieldvisuals.options.";

	public ShieldVisualsConfigScreen(Screen lastScreen) {
		super(lastScreen, Minecraft.getInstance().options, Component.translatable("shieldvisuals.options.title"));
	}

	@Override
	protected void addOptions() {
		if (this.list == null) {
			return;
		}
		ShieldVisualsConfig c = ShieldVisualsConfig.INSTANCE;

		this.list.addHeader(Component.translatable(KEY + "section.cooldown"));
		this.list.addSmall(
			hundredths("cooldownDrop", 0, 200, () -> c.cooldownDrop, v -> c.cooldownDrop = v),
			hundredths("cooldownSpeed", 1, 100, () -> c.cooldownSpeed, v -> c.cooldownSpeed = v)
		);

		this.list.addHeader(Component.translatable(KEY + "section.stages"));
		this.list.addSmall(
			OptionInstance.createBoolean(
				KEY + "simpleStages",
				tooltip("simpleStages")::apply,
				(caption, value) -> Options.genericValueLabel(caption, Component.translatable(KEY + (value ? "modeA" : "modeB"))),
				c.simpleStages,
				v -> c.simpleStages = v
			),
			toggle("waitForServerBlockDelay", c.waitForServerBlockDelay, v -> c.waitForServerBlockDelay = v)
		);

		// Each mode: stage 1 in the left column, stage 2 in the right column.
		this.list.addHeader(Component.translatable(KEY + "section.simple"));
		this.list.addSmall(
			degrees("simpleWindupYaw", () -> c.simpleWindupYaw, v -> c.simpleWindupYaw = v),
			degrees("simplePendingYaw", () -> c.simplePendingYaw, v -> c.simplePendingYaw = v),
			degrees("simpleWindupPitch", () -> c.simpleWindupPitch, v -> c.simpleWindupPitch = v),
			degrees("simplePendingPitch", () -> c.simplePendingPitch, v -> c.simplePendingPitch = v),
			degrees("simpleWindupRoll", () -> c.simpleWindupRoll, v -> c.simpleWindupRoll = v),
			degrees("simplePendingRoll", () -> c.simplePendingRoll, v -> c.simplePendingRoll = v),
			hundredths("simpleWindupOffsetX", -100, 100, () -> c.simpleWindupOffsetX, v -> c.simpleWindupOffsetX = v),
			hundredths("simplePendingOffsetX", -100, 100, () -> c.simplePendingOffsetX, v -> c.simplePendingOffsetX = v),
			hundredths("simpleWindupOffsetY", -100, 100, () -> c.simpleWindupOffsetY, v -> c.simpleWindupOffsetY = v),
			hundredths("simplePendingOffsetY", -100, 100, () -> c.simplePendingOffsetY, v -> c.simplePendingOffsetY = v),
			hundredths("simpleWindupOffsetZ", -100, 100, () -> c.simpleWindupOffsetZ, v -> c.simpleWindupOffsetZ = v),
			hundredths("simplePendingOffsetZ", -100, 100, () -> c.simplePendingOffsetZ, v -> c.simplePendingOffsetZ = v)
		);

		this.list.addHeader(Component.translatable(KEY + "section.detailed"));
		this.list.addSmall(
			degrees("windupYaw", () -> c.windupYaw, v -> c.windupYaw = v),
			degrees("pendingYaw", () -> c.pendingYaw, v -> c.pendingYaw = v),
			degrees("windupPitch", () -> c.windupPitch, v -> c.windupPitch = v),
			degrees("pendingPitch", () -> c.pendingPitch, v -> c.pendingPitch = v),
			degrees("windupRoll", () -> c.windupRoll, v -> c.windupRoll = v),
			degrees("pendingRoll", () -> c.pendingRoll, v -> c.pendingRoll = v),
			hundredths("windupOffsetX", -100, 100, () -> c.windupOffsetX, v -> c.windupOffsetX = v),
			hundredths("pendingOffsetX", -100, 100, () -> c.pendingOffsetX, v -> c.pendingOffsetX = v),
			hundredths("windupOffsetY", -100, 100, () -> c.windupOffsetY, v -> c.windupOffsetY = v),
			hundredths("pendingOffsetY", -100, 100, () -> c.pendingOffsetY, v -> c.pendingOffsetY = v),
			hundredths("windupOffsetZ", -100, 100, () -> c.windupOffsetZ, v -> c.windupOffsetZ = v),
			hundredths("pendingOffsetZ", -100, 100, () -> c.pendingOffsetZ, v -> c.pendingOffsetZ = v)
		);

		this.list.addHeader(Component.translatable(KEY + "section.pivots"));
		this.list.addSmall(
			hundredths("pivotX", -200, 200, () -> c.pivotX, v -> c.pivotX = v),
			hundredths("idlePivotX", -200, 200, () -> c.idlePivotX, v -> c.idlePivotX = v),
			hundredths("pivotY", -200, 200, () -> c.pivotY, v -> c.pivotY = v),
			hundredths("idlePivotY", -200, 200, () -> c.idlePivotY, v -> c.idlePivotY = v),
			hundredths("pivotZ", -200, 200, () -> c.pivotZ, v -> c.pivotZ = v),
			hundredths("idlePivotZ", -200, 200, () -> c.idlePivotZ, v -> c.idlePivotZ = v)
		);
	}

	@Override
	protected void addFooter() {
		LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
		footer.addChild(Button.builder(Component.translatable(KEY + "reset"), button -> {
			ShieldVisualsConfig.INSTANCE = new ShieldVisualsConfig();
			ShieldVisualsConfig.save();
			this.minecraft.gui.setScreen(new ShieldVisualsConfigScreen(this.lastScreen));
		}).width(150).build());
		footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).width(150).build());
	}

	@Override
	public void removed() {
		ShieldVisualsConfig.save();
	}

	// ---- option builders -------------------------------------------------------------------

	private static OptionInstance.TooltipSupplier<Object> tooltip(String name) {
		return OptionInstance.cachedConstantTooltip(Component.translatable(KEY + name + ".tooltip"));
	}

	private static OptionInstance<Boolean> toggle(String name, boolean initial, Consumer<Boolean> setter) {
		return OptionInstance.createBoolean(KEY + name, tooltip(name)::apply, initial, setter::accept);
	}

	private static OptionInstance<Integer> slider(
		String name, int min, int max, int initial, IntFunction<String> format, Consumer<Integer> setter
	) {
		return new OptionInstance<>(
			KEY + name,
			tooltip(name)::apply,
			(caption, value) -> Options.genericValueLabel(caption, Component.literal(format.apply(value))),
			new OptionInstance.IntRange(min, max),
			Mth.clamp(initial, min, max),
			setter::accept
		);
	}

	/** Whole degrees, -90 to 90. */
	private static OptionInstance<Integer> degrees(String name, DoubleSupplier getter, Consumer<Float> setter) {
		return slider(name, -90, 90, (int) Math.round(getter.getAsDouble()), v -> v + "°", v -> setter.accept((float) v));
	}

	/** A decimal value stored as hundredths on the slider. */
	private static OptionInstance<Integer> hundredths(String name, int min, int max, DoubleSupplier getter, Consumer<Float> setter) {
		return slider(
			name, min, max, (int) Math.round(getter.getAsDouble() * 100.0),
			v -> String.format(Locale.ROOT, "%.2f", v / 100.0),
			v -> setter.accept(v / 100.0F)
		);
	}
}
