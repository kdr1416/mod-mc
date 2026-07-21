package com.automationmod.client.gui;

import com.automationmod.client.engine.AutomationEngine;
import com.automationmod.model.ActionStep;
import com.automationmod.model.SequenceTemplate;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class AutomationScreen extends Screen {
	public static SequenceTemplate currentTemplate = new SequenceTemplate();
	private int scrollOffset = 0;
	private static final int MAX_VISIBLE_STEPS = 8;

	private EditBox templateNameField;

	public AutomationScreen() {
		super(Component.literal("Automation Mod - Quản lý Kịch bản"));
	}

	@Override
	protected void init() {
		super.init();
		int centerX = this.width / 2;
		int topY = 30;

		initStepButtons(centerX, topY);

		int controlsY = topY + (MAX_VISIBLE_STEPS * 22) + 10;

		this.addRenderableWidget(Button.builder(Component.literal("Add Action"), button -> {
			this.minecraft.setScreen(new AddActionScreen(this));
		}).bounds(centerX - 150, controlsY, 145, 20).build());

		this.addRenderableWidget(CycleButton.onOffBuilder(currentTemplate.isLoopEnabled())
				.create(centerX + 5, controlsY, 145, 20, Component.literal("Loop"), (button, value) -> {
					currentTemplate.setLoopEnabled(value);
				}));

		controlsY += 25;

		this.addRenderableWidget(Button.builder(Component.literal("Start").withStyle(ChatFormatting.GREEN), button -> {
			AutomationEngine.getInstance().start(currentTemplate);
			this.onClose();
		}).bounds(centerX - 150, controlsY, 145, 20).build());

		this.addRenderableWidget(Button.builder(Component.literal("Stop").withStyle(ChatFormatting.RED), button -> {
			AutomationEngine.getInstance().stop();
		}).bounds(centerX + 5, controlsY, 145, 20).build());

		controlsY += 25;

		this.templateNameField = new EditBox(this.getFont(), centerX - 150, controlsY, 145, 20, Component.literal("Tên kịch bản"));
		this.addRenderableWidget(this.templateNameField);

		this.addRenderableWidget(Button.builder(Component.literal("Save Template"), button -> {
			String name = templateNameField.getValue();
			if (!name.isEmpty()) {
				currentTemplate.setName(name);
				currentTemplate.saveToFile(name);
			}
		}).bounds(centerX + 5, controlsY, 145, 20).build());

		controlsY += 25;

		this.addRenderableWidget(Button.builder(Component.literal("Load Template"), button -> {
			this.minecraft.setScreen(new LoadTemplateScreen(this));
		}).bounds(centerX - 150, controlsY, 300, 20).build());

		this.addRenderableWidget(Button.builder(Component.literal("▲"), button -> {
			if (scrollOffset > 0) {
				scrollOffset--;
				this.rebuildWidgets();
			}
		}).bounds(centerX + 155, topY, 20, 20).build());

		this.addRenderableWidget(Button.builder(Component.literal("▼"), button -> {
			if (currentTemplate != null && scrollOffset + MAX_VISIBLE_STEPS < currentTemplate.getSteps().size()) {
				scrollOffset++;
				this.rebuildWidgets();
			}
		}).bounds(centerX + 155, topY + (MAX_VISIBLE_STEPS * 22) - 22, 20, 20).build());
	}

	private void initStepButtons(int centerX, int topY) {
		if (currentTemplate == null) return;
		List<ActionStep> steps = currentTemplate.getSteps();

		for (int i = 0; i < MAX_VISIBLE_STEPS; i++) {
			int stepIndex = scrollOffset + i;
			if (stepIndex >= steps.size()) break;

			int yPos = topY + (i * 22);

			this.addRenderableWidget(Button.builder(Component.literal("▲"), button -> {
				if (stepIndex > 0) {
					ActionStep step = steps.remove(stepIndex);
					steps.add(stepIndex - 1, step);
					this.rebuildWidgets();
				}
			}).bounds(centerX + 80, yPos, 20, 20).build());

			this.addRenderableWidget(Button.builder(Component.literal("▼"), button -> {
				if (stepIndex < steps.size() - 1) {
					ActionStep step = steps.remove(stepIndex);
					steps.add(stepIndex + 1, step);
					this.rebuildWidgets();
				}
			}).bounds(centerX + 105, yPos, 20, 20).build());

			this.addRenderableWidget(Button.builder(Component.literal("✕").withStyle(ChatFormatting.RED), button -> {
				steps.remove(stepIndex);
				if (scrollOffset > 0 && scrollOffset >= steps.size()) {
					scrollOffset--;
				}
				this.rebuildWidgets();
			}).bounds(centerX + 130, yPos, 20, 20).build());
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(guiGraphics, mouseX, mouseY, delta);

		int centerX = this.width / 2;
		guiGraphics.centeredText(this.getFont(), this.title, centerX, 10, 0xFFFFFF);

		if (currentTemplate != null) {
			List<ActionStep> steps = currentTemplate.getSteps();
			for (int i = 0; i < MAX_VISIBLE_STEPS; i++) {
				int stepIndex = scrollOffset + i;
				if (stepIndex >= steps.size()) break;

				ActionStep step = steps.get(stepIndex);
				int yPos = 30 + (i * 22) + 6;

				String displayText = (stepIndex + 1) + ". " + step.getDisplayDescription();
				guiGraphics.text(this.getFont(), Component.literal(displayText), centerX - 150, yPos, 0xDDDDDD);
			}
		}
	}
}
