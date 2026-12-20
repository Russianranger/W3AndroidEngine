package com.etheller.interpreter.ast.execution.instruction;

import com.etheller.interpreter.ast.execution.JassThread;
import com.etheller.interpreter.ast.execution.ThreadStopLog;
import com.etheller.warsmash.util.Log;

public class LocalReferenceInstruction implements JassInstruction {
	private final int localId;

	public LocalReferenceInstruction(final int localId) {
		this.localId = localId;
	}

	@Override
	public void run(final JassThread thread) {
		if (thread.stackFrame.isUninitialized(this.localId)) {
			// The original game silently stops a thread that reads a variable with no value; the game goes on.
			final BeginFunctionInstruction function = thread.stackFrame.functionNameMetaData;
			final int total = thread.globalScope.getThreadStopLog().count(function, ThreadStopLog.UNSET_LOCAL,
					thread.stackFrame.debugLineNo, this.localId);
			if (total != 0) {
				Log.error("JASS thread stopped: read of a local that was never set: slot " + this.localId + " in "
						+ (function == null ? "?" : function.getName() + " line " + thread.stackFrame.debugLineNo)
						+ ThreadStopLog.suffix(total));
			}
			thread.halt();
			return;
		}
		thread.stackFrame.push(thread.stackFrame.contents.get(this.localId));
	}

	@Override
	public int opCost() {
		return 1;
	}
}
