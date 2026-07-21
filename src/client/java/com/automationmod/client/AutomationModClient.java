package com.automationmod.client;

import com.automationmod.client.engine.AutomationEngine;
import com.automationmod.client.gui.AutomationScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class AutomationModClient implements ClientModInitializer {

	private static KeyMapping openGuiKey;
	private static KeyMapping toggleKey;

	@Override
	public void onInitializeClient() {
		openGuiKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.automation_mod.open_gui",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_K,
				"category.automation_mod.general"
		));

		toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.automation_mod.toggle",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_H,
				"category.automation_mod.general"
		));

		ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
		
		HudElementRegistry.addLast(
				Identifier.of("automation_mod", "hud_overlay"),
				this::renderHud
		);
	}

	private void onClientTick(Minecraft client) {
		if (client.player == null) return;

		while (openGuiKey.consumeClick()) {
			client.setScreen(new AutomationScreen());
		}

		while (toggleKey.consumeClick()) {
			AutomationEngine engine = AutomationEngine.getInstance();
			if (engine.isRunning()) {
				engine.stop();
			} else {
				if (AutomationScreen.currentTemplate != null
						&& !AutomationScreen.currentTemplate.getSteps().isEmpty()) {
					engine.start(AutomationScreen.currentTemplate);
				}
			}
		}

		AutomationEngine.getInstance().tick(client);
	}

	private void renderHud(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) return;

		AutomationEngine engine = AutomationEngine.getInstance();
		MutableComponent statusText;

		if (engine.isRunning()) {
			int step = engine.getCurrentStepIndex() + 1;
			int total = engine.getTotalSteps();
			statusText = Component.literal("[Automation: ")
					.withStyle(ChatFormatting.GRAY)
					.append(Component.literal("RUNNING").withStyle(ChatFormatting.GREEN))
					.append(Component.literal(" (Step " + step + "/" + total + ")]").withStyle(ChatFormatting.GRAY));
		} else {
			statusText = Component.literal("[Automation: ")
					.withStyle(ChatFormatting.GRAY)
					.append(Component.literal("STOPPED").withStyle(ChatFormatting.RED))
					.append(Component.literal("]").withStyle(ChatFormatting.GRAY));
		}

		guiGraphics.text(client.getFont(), statusText, 5, 5, 0xFFFFFF);
	}
}
