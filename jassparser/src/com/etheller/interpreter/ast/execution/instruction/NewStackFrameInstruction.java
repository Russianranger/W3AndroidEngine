package com.etheller.interpreter.ast.execution.instruction;

import com.etheller.interpreter.ast.execution.JassStackFrame;
import com.etheller.interpreter.ast.execution.JassThread;

/** Moves the arguments to a frame for the call, which is the next instruction; the call returns to the one after it. */
public class NewStackFrameInstruction implements JassInstruction {
	private final int argumentCount;
	private final int opCost;

	public NewStackFrameInstruction(final int argumentCount, final int opCost) {
		this.argumentCount = argumentCount;
		this.opCost = opCost;
	}

	@Override
	public void run(final JassThread thread) {
		final JassStackFrame baseStackFrame = thread.stackFrame;
		final JassStackFrame jassStackFrame = new JassStackFrame(this.argumentCount);
		jassStackFrame.stackBase = baseStackFrame;
		jassStackFrame.returnAddressInstructionPtr = thread.instructionPtr + 1;
		for (int i = 0; i < this.argumentCount; i++) {
			jassStackFrame.push(baseStackFrame.getLast((this.argumentCount - i) - 1));
		}
		for (int i = 0; i < this.argumentCount; i++) {
			baseStackFrame.pop();
		}
		thread.stackFrame = jassStackFrame;
	}

	@Override
	public int opCost() {
		return this.opCost;
	}
}
