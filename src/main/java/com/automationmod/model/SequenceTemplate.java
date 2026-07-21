package com.automationmod.model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SequenceTemplate {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private String name;
	private List<ActionStep> steps = new ArrayList<>();
	private boolean loopEnabled;

	public SequenceTemplate() {
		// Constructor mặc định cho Gson
	}

	public SequenceTemplate(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public List<ActionStep> getSteps() {
		return steps;
	}

	public void setSteps(List<ActionStep> steps) {
		this.steps = steps;
	}

	public boolean isLoopEnabled() {
		return loopEnabled;
	}

	public void setLoopEnabled(boolean loopEnabled) {
		this.loopEnabled = loopEnabled;
	}

	public void addStep(ActionStep step) {
		this.steps.add(step);
	}

	public void removeStep(int index) {
		if (index >= 0 && index < steps.size()) {
			steps.remove(index);
		}
	}

	public void moveStepUp(int index) {
		if (index > 0 && index < steps.size()) {
			Collections.swap(steps, index, index - 1);
		}
	}

	public void moveStepDown(int index) {
		if (index >= 0 && index < steps.size() - 1) {
			Collections.swap(steps, index, index + 1);
		}
	}

	// Trả về thư mục config của mod, tạo mới nếu chưa tồn tại
	public static Path getConfigDir() {
		Path configDir = FabricLoader.getInstance().getConfigDir().resolve("automation_mod");
		if (!Files.exists(configDir)) {
			try {
				Files.createDirectories(configDir);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return configDir;
	}

	// Lưu template này ra file dưới định dạng JSON
	public void saveToFile(String fileName) {
		Path path = getConfigDir().resolve(fileName + ".json");
		try (Writer writer = Files.newBufferedWriter(path)) {
			GSON.toJson(this, writer);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// Tải template từ file JSON
	public static SequenceTemplate loadFromFile(String fileName) {
		Path path = getConfigDir().resolve(fileName + ".json");
		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path)) {
				return GSON.fromJson(reader, SequenceTemplate.class);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return null;
	}

	// Lấy danh sách tên tất cả các template hiện có (không bao gồm đuôi .json)
	public static List<String> listTemplates() {
		Path configDir = getConfigDir();
		try (Stream<Path> paths = Files.list(configDir)) {
			return paths
					.filter(p -> p.toString().endsWith(".json"))
					.map(p -> p.getFileName().toString().replace(".json", ""))
					.collect(Collectors.toList());
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList<>();
		}
	}
}
