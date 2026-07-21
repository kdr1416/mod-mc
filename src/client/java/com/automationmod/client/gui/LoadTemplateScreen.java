package com.automationmod.client.gui;

import com.automationmod.model.SequenceTemplate;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class LoadTemplateScreen extends Screen {
	private final Screen parent;

	public LoadTemplateScreen(Screen parent) {
		super(Component.literal("Tải Kịch bản"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		super.init();
		int centerX = this.width / 2;
		int topY = 40;

		List<String> templates = SequenceTemplate.listTemplates();
		
		for (String templateName : templates) {
			this.addRenderableWidget(Button.builder(Component.literal(templateName), button -> {
				SequenceTemplate loaded = SequenceTemplate.loadFromFile(templateName);
				if (loaded != null) {
					AutomationScreen.currentTemplate = loaded;
				}
				this.minecraft.setScreen(this.parent);
			}).bounds(centerX - 100, topY, 200, 20).build());
			
			topY += 25;
		}

		this.addRenderableWidget(Button.builder(Component.literal("Back"), button -> {
			this.minecraft.setScreen(this.parent);
		}).bounds(centerX - 100, Math.max(topY + 10, this.height - 40), 200, 20).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
		guiGraphics.centeredText(this.getFont(), this.title, this.width / 2, 15, 0xFFFFFF);
	}
}
