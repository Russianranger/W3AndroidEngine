package com.etheller.interpreter.ast.execution.instruction;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

import com.etheller.interpreter.ast.expression.ArithmeticSign;
import com.etheller.interpreter.ast.value.ArrayJassType;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.InstructionCodeJassValue;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.RealJassValue;
import com.etheller.interpreter.ast.value.StringJassValue;

/**
 * Makes the instructions of a program while it is compiled. Instructions and the literals in them never change, so
 * equal ones are one object: the script of a big map is a million instructions, but few of them are different.
 * To be equal as often as possible they hold jumps as distances.
 */
public final class InstructionPool {
	public static final ArrayReferenceInstruction ARRAY_REFERENCE = new ArrayReferenceInstruction();
	public static final NotInstruction NOT = new NotInstruction();
	public static final NegateInstruction NEGATE = new NegateInstruction();
	private static final PushLiteralInstruction PUSH_NULL = new PushLiteralInstruction(null);

	private final ByNumber localReferences = new ByNumber();
	private final ByNumber localAssignments = new ByNumber();
	private final ByNumber globalReferences = new ByNumber();
	private final ByNumber globalAssignments = new ByNumber();
	private final ByNumber realParameters = new ByNumber();
	private final ByNumber natives = new ByNumber();
	private final ByNumber calls = new ByNumber();
	private final ByNumber stackFrames = new ByNumber();
	private final ByNumber jumps = new ByNumber();
	private final ByNumber conditionalJumps = new ByNumber();
	private final ByNumber invertedConditionalJumps = new ByNumber();
	private final ByNumber integers = new ByNumber();
	private final ByNumber reals = new ByNumber();
	private final ByNumber codes = new ByNumber();
	private final Map<String, PushLiteralInstruction> strings = new HashMap<>();
	private final Map<JassValue, PushLiteralInstruction> otherLiterals = new IdentityHashMap<>();
	private final Map<ArithmeticSign, ArithmeticInstruction> arithmetic = new IdentityHashMap<>();
	private final Map<JassType, TypeCheckInstruction> typeChecks = new IdentityHashMap<>();
	private final Map<JassType, DeclareUninitializedLocalInstruction> uninitializedLocals = new IdentityHashMap<>();
	private final Map<JassType, DeclareLocalArrayInstruction> localArrays = new IdentityHashMap<>();
	private final Map<JassType, IntegerAsHandleInstruction> handleReturns = new IdentityHashMap<>();

	public JassInstruction localReference(final int localId) {
		JassInstruction instruction = this.localReferences.get(localId);
		if (instruction == null) {
			instruction = this.localReferences.put(localId, new LocalReferenceInstruction(localId));
		}
		return instruction;
	}

	public JassInstruction localAssignment(final int localId) {
		JassInstruction instruction = this.localAssignments.get(localId);
		if (instruction == null) {
			instruction = this.localAssignments.put(localId, new LocalAssignmentInstruction(localId));
		}
		return instruction;
	}

	public JassInstruction globalReference(final int globalId) {
		JassInstruction instruction = this.globalReferences.get(globalId);
		if (instruction == null) {
			instruction = this.globalReferences.put(globalId, new GlobalReferenceInstruction(globalId));
		}
		return instruction;
	}

	public JassInstruction globalAssignment(final int globalId) {
		JassInstruction instruction = this.globalAssignments.get(globalId);
		if (instruction == null) {
			instruction = this.globalAssignments.put(globalId, new GlobalAssignmentInstruction(globalId));
		}
		return instruction;
	}

	public JassInstruction parameterAsReal(final int localId) {
		JassInstruction instruction = this.realParameters.get(localId);
		if (instruction == null) {
			instruction = this.realParameters.put(localId, new ParameterAsRealInstruction(localId));
		}
		return instruction;
	}

	public JassInstruction callNative(final int nativeId, final int argumentCount) {
		final long key = pair(nativeId, argumentCount);
		JassInstruction instruction = this.natives.get(key);
		if (instruction == null) {
			instruction = this.natives.put(key, new NativeInstruction(nativeId, argumentCount));
		}
		return instruction;
	}

	/** The branch to the function that starts at this instruction. */
	public JassInstruction callFunction(final int functionInstructionPtr) {
		JassInstruction instruction = this.calls.get(functionInstructionPtr);
		if (instruction == null) {
			instruction = this.calls.put(functionInstructionPtr, new BranchInstruction(functionInstructionPtr));
		}
		return instruction;
	}

	public JassInstruction stackFrame(final int argumentCount, final int opCost) {
		final long key = pair(argumentCount, opCost);
		JassInstruction instruction = this.stackFrames.get(key);
		if (instruction == null) {
			instruction = this.stackFrames.put(key, new NewStackFrameInstruction(argumentCount, opCost));
		}
		return instruction;
	}

	public JassInstruction jump(final int from, final int to) {
		final int distance = JumpInstruction.distance(from, to);
		JassInstruction instruction = this.jumps.get(distance);
		if (instruction == null) {
			instruction = this.jumps.put(distance, new JumpInstruction(distance));
		}
		return instruction;
	}

	public JassInstruction conditionalJump(final int from, final int to, final int takenOpCost) {
		final int distance = JumpInstruction.distance(from, to);
		final long key = pair(distance, takenOpCost);
		JassInstruction instruction = this.conditionalJumps.get(key);
		if (instruction == null) {
			instruction = this.conditionalJumps.put(key, new ConditionalBranchInstruction(distance, takenOpCost));
		}
		return instruction;
	}

	public JassInstruction invertedConditionalJump(final int from, final int to, final int opCost,
			final int takenOpCost) {
		final int distance = JumpInstruction.distance(from, to);
		final long key = pair(distance, (opCost << 16) | takenOpCost);
		JassInstruction instruction = this.invertedConditionalJumps.get(key);
		if (instruction == null) {
			instruction = this.invertedConditionalJumps.put(key,
					new InvertedConditionalBranchInstruction(distance, opCost, takenOpCost));
		}
		return instruction;
	}

	public JassInstruction literal(final JassValue value) {
		if (value == null) {
			return PUSH_NULL;
		}
		final ByNumber pool;
		final long key;
		if (value instanceof IntegerJassValue) {
			pool = this.integers;
			key = ((IntegerJassValue) value).getValue();
		}
		else if (value instanceof RealJassValue) {
			pool = this.reals;
			key = Double.doubleToRawLongBits(((RealJassValue) value).getValue());
		}
		else if (value instanceof StringJassValue) {
			final String text = ((StringJassValue) value).getValue();
			PushLiteralInstruction instruction = this.strings.get(text);
			if (instruction == null) {
				instruction = new PushLiteralInstruction(value);
				this.strings.put(text, instruction);
			}
			return instruction;
		}
		else {
			PushLiteralInstruction instruction = this.otherLiterals.get(value);
			if (instruction == null) {
				instruction = new PushLiteralInstruction(value);
				this.otherLiterals.put(value, instruction);
			}
			return instruction;
		}
		JassInstruction instruction = pool.get(key);
		if (instruction == null) {
			instruction = pool.put(key, new PushLiteralInstruction(value));
		}
		return instruction;
	}

	/** Pushes the function that starts at this instruction as a code value. */
	public JassInstruction code(final int functionInstructionPtr) {
		JassInstruction instruction = this.codes.get(functionInstructionPtr);
		if (instruction == null) {
			instruction = this.codes.put(functionInstructionPtr,
					new PushLiteralInstruction(new InstructionCodeJassValue(functionInstructionPtr)));
		}
		return instruction;
	}

	public JassInstruction arithmetic(final ArithmeticSign sign) {
		ArithmeticInstruction instruction = this.arithmetic.get(sign);
		if (instruction == null) {
			instruction = new ArithmeticInstruction(sign);
			this.arithmetic.put(sign, instruction);
		}
		return instruction;
	}

	public JassInstruction typeCheck(final JassType type) {
		TypeCheckInstruction instruction = this.typeChecks.get(type);
		if (instruction == null) {
			instruction = new TypeCheckInstruction(type);
			this.typeChecks.put(type, instruction);
		}
		return instruction;
	}

	public JassInstruction declareUninitializedLocal(final JassType type) {
		DeclareUninitializedLocalInstruction instruction = this.uninitializedLocals.get(type);
		if (instruction == null) {
			instruction = new DeclareUninitializedLocalInstruction(type.getNullValue());
			this.uninitializedLocals.put(type, instruction);
		}
		return instruction;
	}

	public JassInstruction declareLocalArray(final ArrayJassType type) {
		DeclareLocalArrayInstruction instruction = this.localArrays.get(type);
		if (instruction == null) {
			instruction = new DeclareLocalArrayInstruction(type);
			this.localArrays.put(type, instruction);
		}
		return instruction;
	}

	public JassInstruction integerAsHandle(final HandleJassType type) {
		IntegerAsHandleInstruction instruction = this.handleReturns.get(type);
		if (instruction == null) {
			instruction = new IntegerAsHandleInstruction(type);
			this.handleReturns.put(type, instruction);
		}
		return instruction;
	}

	private static long pair(final int high, final int low) {
		return ((long) high << 32) | (low & 0xFFFFFFFFL);
	}

	/** Instructions of one kind by a number that says all that is in them; without an object per lookup. */
	private static final class ByNumber {
		private long[] keys = new long[64];
		private JassInstruction[] values = new JassInstruction[64];
		private int size;

		JassInstruction get(final long key) {
			return this.values[slot(this.keys, this.values, key)];
		}

		JassInstruction put(final long key, final JassInstruction value) {
			if ((this.size * 2) >= this.keys.length) {
				final long[] newKeys = new long[this.keys.length * 2];
				final JassInstruction[] newValues = new JassInstruction[newKeys.length];
				for (int i = 0; i < this.keys.length; i++) {
					if (this.values[i] != null) {
						final int slot = slot(newKeys, newValues, this.keys[i]);
						newKeys[slot] = this.keys[i];
						newValues[slot] = this.values[i];
					}
				}
				this.keys = newKeys;
				this.values = newValues;
			}
			final int slot = slot(this.keys, this.values, key);
			this.keys[slot] = key;
			this.values[slot] = value;
			this.size++;
			return value;
		}

		private static int slot(final long[] keys, final JassInstruction[] values, final long key) {
			final int mask = keys.length - 1;
			final long mixed = key * 0x9E3779B97F4A7C15L;
			int slot = (int) (mixed >>> 40) & mask;
			while ((values[slot] != null) && (keys[slot] != key)) {
				slot = (slot + 1) & mask;
			}
			return slot;
		}
	}
}
