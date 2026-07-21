package com.automationmod.client.mixin;

import com.automationmod.client.engine.AutomationEngine;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.KeyboardInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin an toàn: Khi người chơi tự tay nhấn phím di chuyển (WASD, Space, Shift)
 * trong lúc automation đang chạy, mod sẽ tự động dừng khẩn cấp (emergency stop)
 * và giải phóng tất cả phím đang bị đè.
 */
@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {

	@Inject(method = "tick", at = @At("HEAD"))
	private void onTick(CallbackInfo ci) {
		AutomationEngine engine = AutomationEngine.getInstance();
		if (!engine.isRunning()) return;

		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.screen != null) return;

		com.mojang.blaze3d.platform.Window window = client.getWindow();
		boolean playerPressingMovement =
				InputConstants.isKeyDown(window, GLFW.GLFW_KEY_W) ||
				InputConstants.isKeyDown(window, GLFW.GLFW_KEY_A) ||
				InputConstants.isKeyDown(window, GLFW.GLFW_KEY_S) ||
				InputConstants.isKeyDown(window, GLFW.GLFW_KEY_D) ||
				InputConstants.isKeyDown(window, GLFW.GLFW_KEY_ESCAPE);

		if (playerPressingMovement) {
			engine.emergencyStop();
		}
	}
}
