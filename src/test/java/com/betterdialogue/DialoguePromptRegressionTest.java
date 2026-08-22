/*
 * Copyright (c) 2026, 3D Endeavors
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.betterdialogue;

import net.runelite.api.Point;
import net.runelite.api.widgets.Widget;
import org.junit.Test;

import java.awt.Color;
import java.awt.Rectangle;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;

public class DialoguePromptRegressionTest
{
	@Test
	public void suppressesNativeGlyphsWithoutDiscardingOriginalFont()
	{
		DialogueWidgetManager manager = new DialogueWidgetManager();
		AtomicInteger fontId = new AtomicInteger(494);
		Widget widget = fontWidget(fontId);

		manager.hideWidgetText(widget);
		assertEquals(DialogueWidgetManager.HIDDEN_FONT_ID, fontId.get());

		// Simulate the client script restoring the widget between tick and render.
		fontId.set(777);
		manager.hideWidgetText(widget);
		assertEquals(DialogueWidgetManager.HIDDEN_FONT_ID, fontId.get());

		manager.restoreAll();
		assertEquals(494, fontId.get());
	}

	@Test
	public void mirrorsVanillaContinueHoverColour()
	{
		Rectangle bounds = new Rectangle(10, 20, 100, 20);

		assertEquals(Color.WHITE,
			BetterDialogueOverlay.continueTextColor(0x000080, bounds, new Point(20, 25)));
		assertEquals(new Color(0x000080),
			BetterDialogueOverlay.continueTextColor(0x000080, bounds, new Point(5, 5)));
		assertEquals(new Color(0x123456),
			BetterDialogueOverlay.continueTextColor(0xFF123456, bounds, null));
	}

	@Test
	public void preservesOtherPluginOptionColoursUntilHovered()
	{
		Color questHelperHighlight = new Color(0x00FF40);

		assertEquals(questHelperHighlight,
			BetterDialogueOverlay.optionTextColor(questHelperHighlight.getRGB(), false));
		assertEquals(Color.WHITE,
			BetterDialogueOverlay.optionTextColor(questHelperHighlight.getRGB(), true));
	}

	@Test
	public void customSystemFontOverridesPortablePreset()
	{
		assertEquals("Diablo", FontRenderer.resolveFontFamily(FontChoice.SANS_SERIF, " Diablo "));
		assertEquals("SansSerif", FontRenderer.resolveFontFamily(FontChoice.SANS_SERIF, ""));
		assertEquals("SansSerif", FontRenderer.resolveFontFamily(FontChoice.SANS_SERIF, null));
	}

	private static Widget fontWidget(AtomicInteger fontId)
	{
		return (Widget) Proxy.newProxyInstance(
			Widget.class.getClassLoader(),
			new Class<?>[]{Widget.class},
			(proxy, method, args) ->
			{
				switch (method.getName())
				{
					case "getFontId":
						return fontId.get();
					case "setFontId":
						fontId.set((Integer) args[0]);
						return proxy;
					case "hashCode":
						return System.identityHashCode(proxy);
					case "equals":
						return proxy == args[0];
					case "toString":
						return "FontWidgetTestDouble";
					default:
						throw new UnsupportedOperationException(method.getName());
				}
			});
	}
}
