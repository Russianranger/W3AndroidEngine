package com.etheller.interpreter.ast.execution.instruction;

import com.etheller.interpreter.ast.execution.JassThread;
import com.etheller.interpreter.ast.execution.ThreadStopLog;
import com.etheller.interpreter.ast.scope.GlobalScopeAssignable;
import com.etheller.warsmash.util.Log;

public class GlobalReferenceInstruction implements JassInstruction {
	private final int globalId;

	public GlobalReferenceInstruction(final int globalId) {
		this.globalId = globalId;
	}

	@Override
	public void run(final JassThread thread) {
		final GlobalScopeAssignable global = thread.globalScope.getAssignableGlobalById(this.globalId);
		if (global.isUninitialized()) {
			// The original game silently stops a thread that reads a variable with no value; the game goes on.
			final int total = thread.globalScope.getThreadStopLog().count(null, ThreadStopLog.UNSET_GLOBAL,
					thread.instructionPtr, this.globalId);
			if (total != 0) {
				Log.error("JASS thread stopped: read of a global that was never set: "
						+ thread.globalScope.getGlobalName(this.globalId) + ThreadStopLog.suffix(total));
			}
			thread.halt();
			return;
		}
		thread.stackFrame.push(global.getValue());
	}

	@Override
	public int opCost() {
		return 1;
	}
}
