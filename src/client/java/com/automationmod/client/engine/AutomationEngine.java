package com.automationmod.client.engine;

import com.automationmod.model.ActionStep;
import com.automationmod.model.SequenceTemplate;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import java.util.HashSet;
import java.util.Set;

public class AutomationEngine {

	private static final AutomationEngine INSTANCE = new AutomationEngine();

	public enum State {
		IDLE,
		RUNNING
	}

	private State currentState = State.IDLE;
	private SequenceTemplate currentTemplate;
	private int currentStepIndex = 0;
	private int ticksElapsed = 0;
	private Set<KeyMapping> pressedKeys = new HashSet<>();

	private float yawPerTick = 0;
	private float pitchPerTick = 0;

	private AutomationEngine() {
	}

	public static AutomationEngine getInstance() {
		return INSTANCE;
	}

	public void start(SequenceTemplate template) {
		this.currentTemplate = template;
		this.currentState = State.RUNNING;
		this.currentStepIndex = 0;
		this.ticksElapsed = 0;
		this.pressedKeys.clear();
	}

	public void stop() {
		this.currentState = State.IDLE;
		
		for (KeyMapping key : pressedKeys) {
			key.setDown(false);
		}
		pressedKeys.clear();
		this.currentTemplate = null;
		this.currentStepIndex = 0;
		this.ticksElapsed = 0;
	}

	public void emergencyStop() {
		stop();
	}

	public void tick(Minecraft client) {
		if (currentState != State.RUNNING || currentTemplate == null || client.player == null) {
			return;
		}

		if (currentStepIndex >= currentTemplate.getSteps().size()) {
			stop();
			return;
		}

		ActionStep step = currentTemplate.getSteps().get(currentStepIndex);

		switch (step.getType()) {
			case HOLD_KEY:
				if (ticksElapsed == 0) {
					KeyMapping keyMapping = resolveKeyBinding(client, step.getKeyName());
					if (keyMapping != null) {
						keyMapping.setDown(true);
						pressedKeys.add(keyMapping);
					}
				}
				ticksElapsed++;
				if (ticksElapsed >= step.getDurationTicks()) {
					KeyMapping keyMapping = resolveKeyBinding(client, step.getKeyName());
					if (keyMapping != null) {
						keyMapping.setDown(false);
						pressedKeys.remove(keyMapping);
					}
					advanceToNextStep();
				}
				break;

			case ROTATE_CAMERA:
				if (ticksElapsed == 0) {
					int rotateDuration = step.getRotateDurationTicks();
					if (rotateDuration > 0) {
						yawPerTick = step.getDeltaYaw() / (float) rotateDuration;
						pitchPerTick = step.getDeltaPitch() / (float) rotateDuration;
					} else {
						yawPerTick = step.getDeltaYaw();
						pitchPerTick = step.getDeltaPitch();
					}
				}

				if (ticksElapsed < step.getRotateDurationTicks()) {
					client.player.setYRot(client.player.getYRot() + yawPerTick);
					float newPitch = client.player.getXRot() + pitchPerTick;
					
					if (newPitch > 90.0f) newPitch = 90.0f;
					if (newPitch < -90.0f) newPitch = -90.0f;
					
					client.player.setXRot(newPitch);
				}

				ticksElapsed++;
				if (ticksElapsed >= step.getRotateDurationTicks()) {
					advanceToNextStep();
				}
				break;

			case DELAY:
				ticksElapsed++;
				if (ticksElapsed >= step.getDurationTicks()) {
					advanceToNextStep();
				}
				break;
		}
	}

	private void advanceToNextStep() {
		ticksElapsed = 0;
		currentStepIndex++;
		if (currentStepIndex >= currentTemplate.getSteps().size()) {
			if (currentTemplate.isLoopEnabled()) {
				currentStepIndex = 0;
			} else {
				stop();
			}
		}
	}

	private KeyMapping resolveKeyBinding(Minecraft client, String keyName) {
		if (keyName == null) return null;
		switch (keyName.toUpperCase()) {
			case "W": return client.options.keyUp;
			case "A": return client.options.keyLeft;
			case "S": return client.options.keyDown;
			case "D": return client.options.keyRight;
			case "SPACE": return client.options.keyJump;
			case "SHIFT": return client.options.keyShift;
			case "MOUSE_LEFT": return client.options.keyAttack;
			case "MOUSE_RIGHT": return client.options.keyUse;
			case "CTRL": return client.options.keySprint;
			default: return null;
		}
	}

	public State getState() {
		return currentState;
	}

	public int getCurrentStepIndex() {
		return currentStepIndex;
	}

	public int getTotalSteps() {
		if (currentTemplate != null && currentTemplate.getSteps() != null) {
			return currentTemplate.getSteps().size();
		}
		return 0;
	}

	public boolean isRunning() {
		return currentState == State.RUNNING;
	}
}
