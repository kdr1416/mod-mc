package com.automationmod.client.gui;

import com.automationmod.model.ActionStep;
import com.automationmod.model.ActionType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AddActionScreen extends Screen {
	private final Screen parent;
	private ActionType selectedType = ActionType.HOLD_KEY;
	
	private CycleButton<String> keyButton;
	private EditBox durationField;
	private EditBox deltaYawField;
	private EditBox deltaPitchField;

	public AddActionScreen(Screen parent) {
		super(Component.literal("Thêm Hành động Mới"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		super.init();
		int centerX = this.width / 2;
		int topY = 40;

		this.addRenderableWidget(CycleButton.<ActionType>builder(type -> Component.literal(type.name()))
				.withValues(ActionType.HOLD_KEY, ActionType.ROTATE_CAMERA, ActionType.DELAY)
				.create(centerX - 100, topY, 200, 20, Component.literal("Loại"), (button, value) -> {
					this.selectedType = value;
					this.rebuildWidgets();
				}));

		topY += 30;

		if (selectedType == ActionType.HOLD_KEY) {
			String[] keys = {"W", "A", "S", "D", "SPACE", "SHIFT", "MOUSE_LEFT", "MOUSE_RIGHT", "CTRL"};
			keyButton = CycleButton.<String>builder(Component::literal)
					.withValues(keys)
					.create(centerX - 100, topY, 200, 20, Component.literal("Phím"), (btn, val) -> {});
			this.addRenderableWidget(keyButton);
			topY += 30;
			
			durationField = new EditBox(this.getFont(), centerX - 100, topY, 200, 20, Component.literal("Thời gian (giây)"));
			durationField.setValue("1.0");
			this.addRenderableWidget(durationField);
			
		} else if (selectedType == ActionType.ROTATE_CAMERA) {
			deltaYawField = new EditBox(this.getFont(), centerX - 100, topY, 200, 20, Component.literal("Yaw Delta"));
			deltaYawField.setValue("90.0");
			this.addRenderableWidget(deltaYawField);
			topY += 30;
			
			deltaPitchField = new EditBox(this.getFont(), centerX - 100, topY, 200, 20, Component.literal("Pitch Delta"));
			deltaPitchField.setValue("0.0");
			this.addRenderableWidget(deltaPitchField);
			topY += 30;
			
			durationField = new EditBox(this.getFont(), centerX - 100, topY, 200, 20, Component.literal("Thời gian (giây)"));
			durationField.setValue("1.0");
			this.addRenderableWidget(durationField);
			
		} else if (selectedType == ActionType.DELAY) {
			durationField = new EditBox(this.getFont(), centerX - 100, topY, 200, 20, Component.literal("Thời gian (giây)"));
			durationField.setValue("1.0");
			this.addRenderableWidget(durationField);
		}

		topY += 40;

		this.addRenderableWidget(Button.builder(Component.literal("Confirm"), button -> {
			ActionStep step = createStep();
			if (step != null) {
				AutomationScreen.currentTemplate.getSteps().add(step);
				this.minecraft.setScreen(this.parent);
			}
		}).bounds(centerX - 100, topY, 95, 20).build());

		this.addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> {
			this.minecraft.setScreen(this.parent);
		}).bounds(centerX + 5, topY, 95, 20).build());
	}

	private ActionStep createStep() {
		try {
			ActionStep step = new ActionStep();
			step.setType(selectedType);
			
			if (durationField != null) {
				float seconds = Float.parseFloat(durationField.getValue());
				int ticks = (int) (seconds * 20);
				step.setDurationTicks(ticks);
			}

			if (selectedType == ActionType.HOLD_KEY) {
				step.setKeyName(keyButton.getValue());
			} else if (selectedType == ActionType.ROTATE_CAMERA) {
				step.setDeltaYaw(Float.parseFloat(deltaYawField.getValue()));
				step.setDeltaPitch(Float.parseFloat(deltaPitchField.getValue()));
				float seconds = Float.parseFloat(durationField.getValue());
				step.setRotateDurationTicks((int) (seconds * 20));
			}
			
			return step;
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
		guiGraphics.centeredText(this.getFont(), this.title, this.width / 2, 15, 0xFFFFFF);
		
		int centerX = this.width / 2;
		
		if (selectedType == ActionType.HOLD_KEY) {
			guiGraphics.text(this.getFont(), Component.literal("Thời gian (giây):"), centerX - 100, 90, 0xA0A0A0);
		} else if (selectedType == ActionType.ROTATE_CAMERA) {
			guiGraphics.text(this.getFont(), Component.literal("Yaw Delta:"), centerX - 100, 60, 0xA0A0A0);
			guiGraphics.text(this.getFont(), Component.literal("Pitch Delta:"), centerX - 100, 90, 0xA0A0A0);
			guiGraphics.text(this.getFont(), Component.literal("Thời gian (giây):"), centerX - 100, 120, 0xA0A0A0);
		} else if (selectedType == ActionType.DELAY) {
			guiGraphics.text(this.getFont(), Component.literal("Thời gian (giây):"), centerX - 100, 60, 0xA0A0A0);
		}
	}
}
