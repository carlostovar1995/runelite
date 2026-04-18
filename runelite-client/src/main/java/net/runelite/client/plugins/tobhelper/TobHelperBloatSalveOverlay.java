/*
 * Copyright (c) 2024, Carlo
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
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package net.runelite.client.plugins.tobhelper;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;

/** Top-of-screen warning when fighting Bloat without a Salve amulet equipped. */
class TobHelperBloatSalveOverlay extends Overlay
{
	private static final int PAD_X = 14;
	private static final int PAD_Y = 10;

	private final Client client;
	private final TobHelperConfig config;

	@Inject
	TobHelperBloatSalveOverlay(Client client, TobHelperConfig config)
	{
		this.client = client;
		this.config = config;
		setPosition(OverlayPosition.TOP_CENTER);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(OverlayPriority.HIGH);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.bloatSalveAmuletWarning() || !TobHelperPlugin.shouldShowBloatSalveWarning(client))
		{
			return null;
		}

		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		String text = "Equip Salve Amulet";

		Font font = new Font(Font.DIALOG, Font.BOLD, 15);
		graphics.setFont(font);
		FontMetrics fm = graphics.getFontMetrics();
		int boxW = fm.stringWidth(text) + PAD_X * 2;

		// TOP_CENTER overlay: graphics origin is already the panel top-left (horizontally centered by OverlayRenderer).
		// Do not use canvas width here — that double-centers and shifts the box to the right.
		int x = 0;
		int y = 6;

		int baseline = y + PAD_Y + fm.getAscent();
		int boxH = (baseline + fm.getDescent() + PAD_Y) - y;

		Color bg = new Color(45, 18, 18, 230);
		Color border = new Color(255, 140, 90, 255);
		graphics.setColor(bg);
		graphics.fillRoundRect(x, y, boxW, boxH, 10, 10);
		graphics.setColor(border);
		graphics.setStroke(new BasicStroke(2f));
		graphics.drawRoundRect(x, y, boxW, boxH, 10, 10);

		graphics.setColor(new Color(255, 220, 200));
		graphics.drawString(text, x + PAD_X, baseline);

		return new Dimension(boxW, boxH + y);
	}
}
