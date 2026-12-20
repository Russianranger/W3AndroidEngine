package com.etheller.interpreter.ast.execution.instruction;

import com.etheller.interpreter.ast.execution.JassThread;

/** Goes on elsewhere in the same function; a {@link BranchInstruction} goes to another one. */
public final class JumpInstruction implements JassInstruction {
	/** From the instruction after this one, which is where the thread is when this one runs. */
	private final int jumpDistance;

	public JumpInstruction(final int jumpDistance) {
		this.jumpDistance = jumpDistance;
	}

	/** The distance an instruction at {@code from} holds to go on at {@code to}. */
	public static int distance(final int from, final int to) {
		return to - (from + 1);
	}

	/** The inverse of {@link #distance}. */
	public static int target(final int from, final int distance) {
		return from + 1 + distance;
	}

	@Override
	public void run(final JassThread thread) {
		thread.instructionPtr += this.jumpDistance;
	}

	@Override
	public int opCost() {
		return 1;
	}
}
