package com.etheller.warsmash.android;

import android.util.SparseArray;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;

import com.etheller.warsmash.input.gamepad.GamepadButton;
import com.etheller.warsmash.input.gamepad.GamepadState;

/**
 * Reads a gamepad's buttons, sticks and triggers out of an activity's events. What it takes must go no further: the
 * system would turn it into arrow keys, Back and the like.
 */
final class AndroidGamepadSource {
	/** A trigger that shares its axis with other pads' right stick counts once it was seen at rest, below this. */
	private static final float AT_REST = 0.25f;

	/** Which of a pad's axes are its right stick and its triggers. Pads differ in it, and tell which axes they have. */
	private static final class Axes {
		final int vendorId;
		final int productId;
		final int rightX;
		final int rightY;
		/** The triggers are on Z and RZ, as some drivers give them; then the right stick is on RX and RY. */
		final boolean triggersOnZ;
		boolean leftSeen;
		boolean rightSeen;

		Axes(final InputDevice device) {
			this.vendorId = device.getVendorId();
			this.productId = device.getProductId();
			final boolean z = has(device, MotionEvent.AXIS_Z) && has(device, MotionEvent.AXIS_RZ);
			final boolean r = has(device, MotionEvent.AXIS_RX) && has(device, MotionEvent.AXIS_RY);
			this.triggersOnZ = z && r && !has(device, MotionEvent.AXIS_LTRIGGER) && !has(device, MotionEvent.AXIS_BRAKE);
			final boolean stickOnZ = !r || (z && !this.triggersOnZ);
			this.rightX = stickOnZ ? MotionEvent.AXIS_Z : MotionEvent.AXIS_RX;
			this.rightY = stickOnZ ? MotionEvent.AXIS_RZ : MotionEvent.AXIS_RY;
		}

		private static boolean has(final InputDevice device, final int axis) {
			return device.getMotionRange(axis, InputDevice.SOURCE_JOYSTICK) != null;
		}
	}

	private final GamepadState pad;
	private final SparseArray<Axes> devices = new SparseArray<>();

	AndroidGamepadSource(final GamepadState pad) {
		this.pad = pad;
	}

	/** Whether a gamepad is connected or built in. */
	static boolean hasGamepad() {
		for (final int id : InputDevice.getDeviceIds()) {
			final InputDevice device = InputDevice.getDevice(id);
			if ((device != null) && !device.isVirtual() && hasSource(device.getSources(), InputDevice.SOURCE_GAMEPAD)) {
				return true;
			}
		}
		return false;
	}

	/** The button an Android key is, or null for a key that is none of a gamepad's. */
	static GamepadButton button(final int keyCode) {
		switch (keyCode) {
		case KeyEvent.KEYCODE_BUTTON_A:
			return GamepadButton.A;
		case KeyEvent.KEYCODE_BUTTON_B:
			return GamepadButton.B;
		case KeyEvent.KEYCODE_BUTTON_X:
			return GamepadButton.X;
		case KeyEvent.KEYCODE_BUTTON_Y:
			return GamepadButton.Y;
		case KeyEvent.KEYCODE_BUTTON_L1:
			return GamepadButton.LB;
		case KeyEvent.KEYCODE_BUTTON_R1:
			return GamepadButton.RB;
		case KeyEvent.KEYCODE_BUTTON_L2:
			return GamepadButton.LT;
		case KeyEvent.KEYCODE_BUTTON_R2:
			return GamepadButton.RT;
		case KeyEvent.KEYCODE_BUTTON_THUMBL:
			return GamepadButton.L3;
		case KeyEvent.KEYCODE_BUTTON_THUMBR:
			return GamepadButton.R3;
		case KeyEvent.KEYCODE_BUTTON_SELECT:
			return GamepadButton.SELECT;
		case KeyEvent.KEYCODE_BUTTON_START:
			return GamepadButton.START;
		case KeyEvent.KEYCODE_DPAD_LEFT:
			return GamepadButton.DPAD_LEFT;
		case KeyEvent.KEYCODE_DPAD_UP:
			return GamepadButton.DPAD_UP;
		case KeyEvent.KEYCODE_DPAD_RIGHT:
			return GamepadButton.DPAD_RIGHT;
		case KeyEvent.KEYCODE_DPAD_DOWN:
			return GamepadButton.DPAD_DOWN;
		default:
			return null;
		}
	}

	private static boolean hasSource(final int sources, final int source) {
		return (sources & source) == source;
	}

	/** Whether the key comes from a gamepad: Android gives the arrow keys of a keyboard the codes of a D-pad. */
	static boolean isFromGamepad(final KeyEvent event) {
		if (KeyEvent.isGamepadButton(event.getKeyCode()) || isGamepad(event.getSource())) {
			return true;
		}
		// Some pads report the D-pad as keys of a keyboard; the pad is then known by its device.
		final InputDevice device = event.getDevice();
		return (device != null) && (device.getKeyboardType() != InputDevice.KEYBOARD_TYPE_ALPHABETIC)
				&& isGamepad(device.getSources());
	}

	private static boolean isGamepad(final int sources) {
		return hasSource(sources, InputDevice.SOURCE_GAMEPAD) || hasSource(sources, InputDevice.SOURCE_JOYSTICK);
	}

	/** @return whether the pad takes the key */
	boolean onKeyEvent(final KeyEvent event) {
		final GamepadButton button = button(event.getKeyCode());
		if ((button == null) || !this.pad.isEnabled() || !isFromGamepad(event)) {
			return false;
		}
		use(event.getDeviceId(), event.getDevice());
		if (event.getAction() == KeyEvent.ACTION_UP) {
			this.pad.button(button, false);
		}
		else if ((event.getAction() == KeyEvent.ACTION_DOWN) && (event.getRepeatCount() == 0)) {
			this.pad.button(button, true);
		}
		return true;
	}

	/** @return whether the pad takes the motion */
	boolean onGenericMotionEvent(final MotionEvent event) {
		if (!hasSource(event.getSource(), InputDevice.SOURCE_JOYSTICK) || !this.pad.isEnabled()
				|| (event.getActionMasked() != MotionEvent.ACTION_MOVE)) {
			return false;
		}
		final Axes axes = use(event.getDeviceId(), event.getDevice());
		// A quick press can begin and end within one event, in the samples it brings along.
		for (int i = 0; i <= event.getHistorySize(); i++) {
			this.pad.hat(axis(event, MotionEvent.AXIS_HAT_X, i), axis(event, MotionEvent.AXIS_HAT_Y, i));
			readTriggers(event, axes, i);
		}
		final int now = event.getHistorySize();
		this.pad.sticks(axis(event, MotionEvent.AXIS_X, now), axis(event, MotionEvent.AXIS_Y, now),
				axis(event, axes == null ? MotionEvent.AXIS_Z : axes.rightX, now),
				axis(event, axes == null ? MotionEvent.AXIS_RZ : axes.rightY, now));
		return true;
	}

	/** An axis in one of the event's samples: the earlier ones first, then the event's own. */
	private static float axis(final MotionEvent event, final int axis, final int sample) {
		return sample < event.getHistorySize() ? event.getHistoricalAxisValue(axis, sample) : event.getAxisValue(axis);
	}

	private void readTriggers(final MotionEvent event, final Axes axes, final int sample) {
		if ((axes != null) && axes.triggersOnZ) {
			// These rest at -1, but an axis that has not moved yet is reported in the middle.
			final float left = (axis(event, MotionEvent.AXIS_Z, sample) + 1) / 2;
			final float right = (axis(event, MotionEvent.AXIS_RZ, sample) + 1) / 2;
			axes.leftSeen |= left < AT_REST;
			axes.rightSeen |= right < AT_REST;
			this.pad.triggers(axes.leftSeen ? left : 0, axes.rightSeen ? right : 0);
			return;
		}
		this.pad.triggers(
				Math.max(axis(event, MotionEvent.AXIS_LTRIGGER, sample), axis(event, MotionEvent.AXIS_BRAKE, sample)),
				Math.max(axis(event, MotionEvent.AXIS_RTRIGGER, sample), axis(event, MotionEvent.AXIS_GAS, sample)));
	}

	private Axes use(final int deviceId, final InputDevice device) {
		Axes axes = this.devices.get(deviceId);
		if ((axes == null) && (device != null)) {
			axes = new Axes(device);
			this.devices.put(deviceId, axes);
		}
		if (axes != null) {
			this.pad.setPad(axes.vendorId, axes.productId);
		}
		return axes;
	}

	/** A device was taken away or is another one now: what a pad held is let go of, and it is asked for its axes anew. */
	void deviceChanged(final int deviceId) {
		if (this.devices.get(deviceId) != null) {
			this.devices.remove(deviceId);
			this.pad.releaseAll();
		}
	}
}
