package com.etheller.warsmash.android;

import java.util.ArrayList;
import java.util.List;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import com.etheller.warsmash.input.gamepad.GamepadButton;
import com.etheller.warsmash.input.gamepad.GamepadHop;
import com.etheller.warsmash.input.gamepad.GamepadPointer;
import com.etheller.warsmash.input.gamepad.GamepadSettings;
import com.etheller.warsmash.input.gamepad.GamepadState;
import com.etheller.warsmash.input.gamepad.GamepadStick;

/**
 * A gamepad on the launcher's pages: the right stick moves a pointer and the D-pad takes it from button to button, A
 * and the right trigger touch what is under it as a finger does, the left stick scrolls and B goes back. The pointer
 * hides as soon as a finger is used.
 */
final class LauncherGamepad implements GamepadState.Listener, Choreographer.FrameCallback {
	private static final float ARROW_DP = 26;
	/** The left stick turns a mouse's wheel, this many notches a second when it is pushed all the way. */
	private static final float SCROLL_NOTCHES = 14;
	private static final float SCROLL_CURVE = 1.4f;
	private static final float MAX_FRAME_SECONDS = 0.05f;
	/** What takes touches on more of the screen than this is a page's background and no button. */
	private static final float BACKGROUND = 0.7f;

	private final LauncherActivity activity;
	private final GamepadState pad;
	private final AndroidGamepadSource source;
	private final GamepadPointer pointer = new GamepadPointer();
	private final GamepadStick scroll = new GamepadStick();
	private final Arrow arrow;
	private boolean shown;
	private boolean ticking;
	private long lastFrameNanos;
	/** The button that touches what is under the pointer, null while nothing is touched. */
	private GamepadButton toucher;
	private long touchedAt;
	private boolean sending;

	LauncherGamepad(final LauncherActivity activity, final GamepadSettings settings) {
		this.activity = activity;
		this.pad = new GamepadState(settings, this);
		this.source = new AndroidGamepadSource(this.pad);
		this.arrow = new Arrow(ARROW_DP * activity.getResources().getDisplayMetrics().density);
	}

	void setSettings(final GamepadSettings settings) {
		this.pad.setSettings(settings);
	}

	boolean onKeyEvent(final KeyEvent event) {
		return this.source.onKeyEvent(event);
	}

	boolean onGenericMotionEvent(final MotionEvent event) {
		if (!this.source.onGenericMotionEvent(event)) {
			return false;
		}
		if (!this.ticking) {
			this.ticking = true;
			this.lastFrameNanos = 0;
			Choreographer.getInstance().postFrameCallback(this);
		}
		return true;
	}

	/** The launcher no longer gets the pad's events. */
	void release() {
		this.pad.releaseAll();
	}

	/** A touch reaches the activity, which may be the pointer's own. */
	void touched() {
		if (!this.sending) {
			hide();
		}
	}

	private View window() {
		return this.activity.getWindow().getDecorView();
	}

	@Override
	public void button(final GamepadButton button, final boolean down) {
		switch (button) {
		case A:
		case RT:
			if (!down) {
				if (this.toucher == button) {
					lift(MotionEvent.ACTION_UP);
				}
			}
			else if (!this.shown) {
				show();
			}
			else if (this.toucher == null) {
				this.toucher = button;
				this.touchedAt = SystemClock.uptimeMillis();
				sendTouch(MotionEvent.ACTION_DOWN);
			}
			break;
		case B:
			if (down) {
				this.activity.onBackPressed();
			}
			break;
		case DPAD_LEFT:
		case DPAD_UP:
		case DPAD_RIGHT:
		case DPAD_DOWN:
			if (down && (this.toucher == null)) {
				hop(button);
			}
			break;
		default:
			break;
		}
	}

	@Override
	public void allReleased() {
		if (this.toucher != null) {
			lift(MotionEvent.ACTION_CANCEL);
		}
	}

	/** Moves the pointer and scrolls for as long as a stick is pushed. */
	@Override
	public void doFrame(final long frameTimeNanos) {
		final float seconds = this.lastFrameNanos == 0 ? 0
				: Math.min(MAX_FRAME_SECONDS, (frameTimeNanos - this.lastFrameNanos) / 1e9f);
		this.lastFrameNanos = frameTimeNanos;
		final GamepadSettings settings = this.pad.settings();
		final boolean moves = this.pointer.push(this.pad.rightX(), this.pad.rightY(), settings, seconds,
				window().getWidth(), window().getHeight());
		if (moves) {
			show();
			if (this.toucher != null) {
				sendTouch(MotionEvent.ACTION_MOVE);
			}
		}
		this.scroll.set(this.pad.leftX(), this.pad.leftY(), settings.deadZone(), SCROLL_CURVE);
		if (this.scroll.isPushed()) {
			show();
			sendScroll(-this.scroll.y() * SCROLL_NOTCHES * seconds);
		}
		this.ticking = moves || this.scroll.isPushed();
		if (this.ticking) {
			Choreographer.getInstance().postFrameCallback(this);
		}
	}

	// ---- the pointer

	private void show() {
		this.pointer.keepInside(window().getWidth(), window().getHeight());
		this.arrow.pointAt(this.pointer.x(), this.pointer.y());
		if (!this.shown) {
			this.shown = true;
			window().getOverlay().add(this.arrow);
		}
	}

	private void hide() {
		if (this.toucher != null) {
			lift(MotionEvent.ACTION_CANCEL);
		}
		if (this.shown) {
			this.shown = false;
			window().getOverlay().remove(this.arrow);
		}
	}

	private void lift(final int action) {
		this.toucher = null;
		sendTouch(action);
	}

	private void sendTouch(final int action) {
		final MotionEvent event = MotionEvent.obtain(this.touchedAt, SystemClock.uptimeMillis(), action,
				this.pointer.x(), this.pointer.y(), 0);
		event.setSource(InputDevice.SOURCE_TOUCHSCREEN);
		this.sending = true;
		try {
			this.activity.dispatchTouchEvent(event);
		}
		finally {
			this.sending = false;
			event.recycle();
		}
	}

	private void sendScroll(final float notches) {
		final MotionEvent.PointerProperties properties = new MotionEvent.PointerProperties();
		properties.id = 0;
		properties.toolType = MotionEvent.TOOL_TYPE_MOUSE;
		final MotionEvent.PointerCoords coords = new MotionEvent.PointerCoords();
		coords.x = this.pointer.x();
		coords.y = this.pointer.y();
		coords.setAxisValue(MotionEvent.AXIS_VSCROLL, notches);
		final long now = SystemClock.uptimeMillis();
		final MotionEvent event = MotionEvent.obtain(now, now, MotionEvent.ACTION_SCROLL, 1,
				new MotionEvent.PointerProperties[] { properties }, new MotionEvent.PointerCoords[] { coords }, 0, 0, 1,
				1, 0, 0, InputDevice.SOURCE_MOUSE, 0);
		this.activity.dispatchGenericMotionEvent(event);
		event.recycle();
	}

	// ---- from button to button

	private void hop(final GamepadButton direction) {
		this.pointer.keepInside(window().getWidth(), window().getHeight());
		final List<View> views = new ArrayList<>();
		final List<float[]> boxes = new ArrayList<>();
		// What a dialog covers cannot be touched.
		final View dialog = this.activity.dialogs.dialog;
		findButtons(dialog != null ? dialog : this.activity.root, views, boxes);
		final int next = GamepadHop.next(this.pointer.x(), this.pointer.y(), direction, boxes);
		if (next >= 0) {
			final View view = views.get(next);
			// A line of a list further down is scrolled to first.
			view.requestRectangleOnScreen(new Rect(0, 0, view.getWidth(), view.getHeight()), true);
			final float[] box = boxOf(view);
			this.pointer.moveTo((box[0] + box[2]) / 2, (box[1] + box[3]) / 2);
		}
		show();
	}

	/** @return whether the view or one inside it is a button; then a list that only keeps touches to itself is none */
	private boolean findButtons(final View view, final List<View> views, final List<float[]> boxes) {
		if (view.getVisibility() != View.VISIBLE) {
			return false;
		}
		boolean inside = false;
		if (view instanceof ViewGroup) {
			final ViewGroup group = (ViewGroup) view;
			for (int i = 0; i < group.getChildCount(); i++) {
				inside |= findButtons(group.getChildAt(i), views, boxes);
			}
		}
		if (inside) {
			return true;
		}
		final View window = window();
		if (!view.isClickable() || !view.isEnabled() || (view.getWidth() == 0) || (view.getHeight() == 0)
				|| ((view.getWidth() > (window.getWidth() * BACKGROUND))
						&& (view.getHeight() > (window.getHeight() * BACKGROUND)))) {
			return false;
		}
		views.add(view);
		boxes.add(boxOf(view));
		return true;
	}

	private static float[] boxOf(final View view) {
		final int[] at = new int[2];
		view.getLocationInWindow(at);
		return new float[] { at[0], at[1], at[0] + view.getWidth(), at[1] + view.getHeight() };
	}

	/** An arrow whose tip is the upper left corner of its box, gold with a dark edge. */
	private static final class Arrow extends Drawable {
		private final float size;
		private final Path shape = new Path();
		private final Paint face = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);

		Arrow(final float size) {
			this.size = size;
			this.shape.moveTo(0, 0);
			this.shape.lineTo(0, size * 0.9f);
			this.shape.lineTo(size * 0.23f, size * 0.69f);
			this.shape.lineTo(size * 0.38f, size);
			this.shape.lineTo(size * 0.53f, size * 0.93f);
			this.shape.lineTo(size * 0.38f, size * 0.63f);
			this.shape.lineTo(size * 0.68f, size * 0.63f);
			this.shape.close();
			this.face.setColor(Color.rgb(0xFC, 0xD3, 0x12));
			this.edge.setColor(Color.BLACK);
			this.edge.setStyle(Paint.Style.STROKE);
			this.edge.setStrokeWidth(size * 0.07f);
			this.edge.setStrokeJoin(Paint.Join.ROUND);
		}

		void pointAt(final int x, final int y) {
			invalidateSelf();
			setBounds(x, y, x + Math.round(this.size), y + Math.round(this.size));
			invalidateSelf();
		}

		@Override
		public void draw(final Canvas canvas) {
			canvas.save();
			canvas.translate(getBounds().left, getBounds().top);
			canvas.drawPath(this.shape, this.face);
			canvas.drawPath(this.shape, this.edge);
			canvas.restore();
		}

		@Override
		public void setAlpha(final int alpha) {
		}

		@Override
		public void setColorFilter(final ColorFilter filter) {
		}

		@Override
		public int getOpacity() {
			return PixelFormat.TRANSLUCENT;
		}
	}
}
