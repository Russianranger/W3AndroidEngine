package com.etheller.interpreter.ast.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.etheller.interpreter.ast.debug.JassException;
import com.etheller.interpreter.ast.definition.JassDefinitionBlock;
import com.etheller.interpreter.ast.definition.JassLibraryDefinitionBlock;
import com.etheller.interpreter.ast.definition.JassScopeDefinitionBlock;
import com.etheller.interpreter.ast.function.JassNativeManager;
import com.etheller.interpreter.ast.scope.DefaultScope;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.warsmash.util.Log;

public class JassProgram {
	public final GlobalScope globalScope = new GlobalScope();
	public final JassNativeManager jassNativeManager = new JassNativeManager();

	public final List<JassLibraryDefinitionBlock> libraries = new ArrayList<>();
	public final List<JassScopeDefinitionBlock> scopes = new ArrayList<>();
	public final List<JassDefinitionBlock> everythingElse = new ArrayList<>();

	/**
	 * Parsed definition blocks by script path. Blocks are immutable and define() builds fresh state in the scope
	 * it is given, so every AI player can define the same parse in its own program.
	 */
	private final Map<String, List<JassDefinitionBlock>> parsedBlocks = new ConcurrentHashMap<>();

	private CompiledScripts compiledScripts;
	private List<List<JassDefinitionBlock>> outlines;

	private boolean paused = false;

	public void initialize() {
		try {
			final DefaultScope defaultScope = new DefaultScope(this.globalScope);
			if (this.compiledScripts != null) {
				this.compiledScripts.defineIn(defaultScope, this.globalScope, this);
				this.compiledScripts = null;
			}
			JassLibraryDefinitionBlock.topologicalSort(this.libraries);
			for (int i = 0; i < this.everythingElse.size(); i++) {
				// A compiled function's statements are let go at once: the whole script's are far bigger than what is
				// made of them.
				this.everythingElse.set(i, null).define(defaultScope, this);
			}
			for (final JassDefinitionBlock definitionBlock : this.libraries) {
				definitionBlock.define(defaultScope, this);
			}
			for (final JassDefinitionBlock definitionBlock : this.scopes) {
				definitionBlock.define(defaultScope, this);
			}
			if (this.outlines != null) {
				this.compiledScripts = CompiledScripts.of(this.outlines, this.globalScope,
						new HashMap<>(this.globalScope.getFunctionInstructionPtrs()));
				this.outlines = null;
			}
			final Integer globalsInitializerFunctionPtr = this.globalScope
					.getUserFunctionInstructionPtr(GlobalScope.INIT_GLOBALS_AUTOGEN_FXN_NAME);
			try {
				if (globalsInitializerFunctionPtr != null) {
					this.globalScope
							.runThreadUntilCompletion(this.globalScope.createThread(globalsInitializerFunctionPtr));
				}
			}
			catch (final JassException exc) {
				Log.error(exc);
			}
			this.globalScope.resetGlobalInitialization();
		}
		finally {
			this.globalScope.endDefining();
			this.libraries.clear();
			this.everythingElse.clear();
			this.scopes.clear();
		}
	}

	/** The next {@link #initialize()}, the first of this program, takes these instead of compiling files. */
	public void useCompiledScripts(final CompiledScripts scripts) {
		this.compiledScripts = scripts;
	}

	/**
	 * The next {@link #initialize()}, the first of this program, keeps what it compiles for another program.
	 *
	 * @param outlines of every file the program has loaded
	 */
	public void keepCompiledScripts(final List<List<JassDefinitionBlock>> outlines) {
		this.outlines = outlines;
	}

	/** @return what was compiled since {@link #keepCompiledScripts}, once; null if another program cannot take it */
	public CompiledScripts takeCompiledScripts() {
		final CompiledScripts scripts = this.compiledScripts;
		this.compiledScripts = null;
		return scripts;
	}

	public void addAll(final List<JassDefinitionBlock> blocks) {
		final List<JassDefinitionBlock> sortedBlocks = new ArrayList<>();

		for (final JassDefinitionBlock definitionBlock : blocks) {
			// TODO: change to visitor
			if (definitionBlock instanceof JassLibraryDefinitionBlock) {
				this.libraries.add((JassLibraryDefinitionBlock) definitionBlock);
			}
			else if (definitionBlock instanceof JassScopeDefinitionBlock) {
				this.scopes.add((JassScopeDefinitionBlock) definitionBlock);
			}
			else {
				this.everythingElse.add(definitionBlock);
			}
		}

	}

	public List<JassDefinitionBlock> getParsedBlocks(final String path) {
		return this.parsedBlocks.get(path);
	}

	public void putParsedBlocks(final String path, final List<JassDefinitionBlock> blocks) {
		this.parsedBlocks.put(path, blocks);
	}

	public void setPaused(final boolean paused) {
		this.paused = paused;
	}

	public boolean isPaused() {
		return this.paused;
	}

	public GlobalScope getGlobalScope() {
		return this.globalScope;
	}

	public GlobalScope getGlobals() {
		return this.globalScope;
	}

	public JassNativeManager getJassNativeManager() {
		return this.jassNativeManager;
	}

	public void inheritFrom(final JassProgram jassProgramVisitor) {
		this.globalScope.inheritFrom(jassProgramVisitor.getGlobalScope());
	}
}
