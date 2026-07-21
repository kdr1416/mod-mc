package com.automationmod.model;

public enum ActionType {
	HOLD_KEY("Giữ phím"),
	ROTATE_CAMERA("Xoay camera"),
	DELAY("Tạm dừng");

	private final String displayName;

	ActionType(String displayName) {
		this.displayName = displayName;
	}

	public String getDisplayName() {
		return displayName;
	}
}
