package com.etheller.warsmash.viewer5;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.GL30;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.testing.TestObjects;

/** A texture the memory gave out for is drawn grey for a while, not for the rest of the game. */
class TextureReadAgainTest {
	private GL20 before;
	private ModelViewer viewer;

	/** Its file is fine; reading it fails as often as told. */
	private static final class TestTexture extends RawOpenGLTextureResource {
		int failures;
		int reads;
		RuntimeException failure = new RuntimeException("Out of memory preparing a.dds", new OutOfMemoryError());

		TestTexture(final ModelViewer viewer) {
			super(viewer, ".dds", null, "a.dds", null);
		}

		@Override
		protected void load(final InputStream src, final Object options) {
			this.reads++;
			if (this.failures > 0) {
				this.failures--;
				error(this.failure);
			}
			else {
				update(64, 64, ByteBuffer.allocateDirect(64 * 64 * 4), false);
			}
		}

		@Override
		protected void lateLoad() {
		}
	}

	private static final class TestViewer extends ModelViewer {
		TestViewer() {
			super(null, null);
		}

		@Override
		public SceneLightManager createLightManager(final boolean simple) {
			return null;
		}
	}

	private static Object nothing(final Class<?> type) {
		return type == int.class ? (Object) 1 : type == boolean.class ? (Object) false : type == float.class ? (Object) 0f : null;
	}

	@BeforeEach
	void setUp() {
		this.before = Gdx.gl;
		Gdx.gl = (GL30) Proxy.newProxyInstance(GL30.class.getClassLoader(), new Class<?>[] { GL30.class },
				(proxy, method, args) -> nothing(method.getReturnType()));
		final DataSource files = (DataSource) Proxy.newProxyInstance(DataSource.class.getClassLoader(),
				new Class<?>[] { DataSource.class }, (proxy, method, args) -> "getResourceAsStream".equals(method.getName())
						? new ByteArrayInputStream(new byte[1]) : nothing(method.getReturnType()));
		this.viewer = TestObjects.allocate(TestViewer.class);
		this.viewer.gl = Gdx.gl;
		this.viewer.dataSource = files;
	}

	@AfterEach
	void tearDown() {
		Gdx.gl = this.before;
	}

	private void draw(final TestTexture texture, final int frames) {
		for (int i = 0; i < frames; i++) {
			this.viewer.frame++;
			texture.markDrawn();
		}
	}

	@Test
	void firstReadingOutOfMemoryIsMadeUpForLater() {
		final TestTexture texture = new TestTexture(this.viewer);
		texture.failures = 2;
		texture.load(null, null);
		assertTrue(texture.isFallback());
		assertFalse(texture.isPending(), "drawn grey, not left out");
		draw(texture, 59);
		assertEquals(1, texture.reads);
		draw(texture, 1);
		assertEquals(2, texture.reads);
		assertTrue(texture.isFallback());
		assertFalse(texture.isPending());
		draw(texture, 120);
		assertEquals(3, texture.reads);
		assertFalse(texture.isFallback());
		assertFalse(texture.isPending());
		assertEquals(64, texture.getWidth());
		draw(texture, 5000);
		assertEquals(3, texture.reads);
	}

	@Test
	void brokenFileIsNotReadAgain() {
		final TestTexture texture = new TestTexture(this.viewer);
		texture.failures = 1;
		texture.failure = new RuntimeException("not a texture");
		texture.load(null, null);
		assertTrue(texture.isFallback());
		draw(texture, 5000);
		assertEquals(1, texture.reads);
	}
}
