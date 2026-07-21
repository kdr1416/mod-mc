package com.automationmod.model;

import java.util.Locale;

public class ActionStep {
	private ActionType type;
	private String keyName;
	private int durationTicks;
	private float deltaYaw;
	private float deltaPitch;
	private int rotateDurationTicks;

	public ActionStep() {
		// Constructor mặc định cho Gson
	}

	public ActionType getType() {
		return type;
	}

	public void setType(ActionType type) {
		this.type = type;
	}

	public String getKeyName() {
		return keyName;
	}

	public void setKeyName(String keyName) {
		this.keyName = keyName;
	}

	public int getDurationTicks() {
		return durationTicks;
	}

	public void setDurationTicks(int durationTicks) {
		this.durationTicks = durationTicks;
	}

	public float getDeltaYaw() {
		return deltaYaw;
	}

	public void setDeltaYaw(float deltaYaw) {
		this.deltaYaw = deltaYaw;
	}

	public float getDeltaPitch() {
		return deltaPitch;
	}

	public void setDeltaPitch(float deltaPitch) {
		this.deltaPitch = deltaPitch;
	}

	public int getRotateDurationTicks() {
		return rotateDurationTicks;
	}

	public void setRotateDurationTicks(int rotateDurationTicks) {
		this.rotateDurationTicks = rotateDurationTicks;
	}

	// Các phương thức factory giúp tạo step dễ dàng
	public static ActionStep holdKey(String keyName, int durationTicks) {
		ActionStep step = new ActionStep();
		step.setType(ActionType.HOLD_KEY);
		step.setKeyName(keyName);
		step.setDurationTicks(durationTicks);
		return step;
	}

	public static ActionStep rotateCamera(float deltaYaw, float deltaPitch, int durationTicks) {
		ActionStep step = new ActionStep();
		step.setType(ActionType.ROTATE_CAMERA);
		step.setDeltaYaw(deltaYaw);
		step.setDeltaPitch(deltaPitch);
		step.setRotateDurationTicks(durationTicks);
		return step;
	}

	public static ActionStep delay(int durationTicks) {
		ActionStep step = new ActionStep();
		step.setType(ActionType.DELAY);
		step.setDurationTicks(durationTicks);
		return step;
	}

	// Trả về chuỗi mô tả thân thiện với người dùng
	public String getDisplayDescription() {
		switch (type) {
			case HOLD_KEY:
				// Chuyển đổi ticks sang giây (20 ticks = 1 giây)
				return String.format(Locale.US, "Giữ phím %s trong %.1fs", keyName, durationTicks / 20.0f);
			case ROTATE_CAMERA:
				return String.format(Locale.US, "Xoay camera (Yaw: %+.1f, Pitch: %+.1f) trong %.1fs", deltaYaw, deltaPitch, rotateDurationTicks / 20.0f);
			case DELAY:
				return String.format(Locale.US, "Chờ %.1fs", durationTicks / 20.0f);
			default:
				return "Không xác định";
		}
	}
}
