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
package net.runelite.client.plugins.zulrahhelper;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Info box showing current Zulrah position and rotation.
 */
@Slf4j
class ZulrahInfoBox extends Overlay
{
	private final ZulrahPlugin plugin;
	private final ZulrahConfig config;
	private final ZulrahDetector detector;

	@Inject
	private ZulrahInfoBox(ZulrahPlugin plugin, ZulrahConfig config, ZulrahDetector detector)
	{
		super(plugin);
		setPosition(OverlayPosition.TOP_LEFT);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		this.plugin = plugin;
		this.config = config;
		this.detector = detector;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.enabled() || !config.showInfoBox())
		{
			return null;
		}

		try
		{
			// Draw background box
			int x = 10;
			int y = 10;
			int width = 200;
			int height = 100;

			graphics.setColor(new Color(0, 0, 0, 180));
			graphics.fillRect(x, y, width, height);
			graphics.setColor(Color.WHITE);
			graphics.drawRect(x, y, width, height);

			// Draw text
			graphics.setColor(Color.WHITE);
			FontMetrics fm = graphics.getFontMetrics();
			int textY = y + fm.getAscent() + 5;

			graphics.drawString("Zulrah Solver", x + 5, textY);
			textY += fm.getHeight();

			String zone = detector.getCurrentZone();
			graphics.drawString("Zone: " + zone, x + 5, textY);
			textY += fm.getHeight();

			ZulrahAttackType form = detector.getCurrentForm();
			if (form != null)
			{
				graphics.drawString("Form: " + form.name(), x + 5, textY);
			}
			else
			{
				graphics.drawString("Form: Not detected", x + 5, textY);
			}
			textY += fm.getHeight();

			ZulrahRotations.RotationType rotation = detector.getCurrentRotation();
			if (rotation != null)
			{
				graphics.drawString("Rot: " + rotation.name(), x + 5, textY);
			}
			else
			{
				graphics.drawString("Rot: Not detected", x + 5, textY);
			}
			textY += fm.getHeight();

			graphics.drawString("Phase: " + detector.getCurrentPhase(), x + 5, textY);

			return new Dimension(width, height);
		}
		catch (Exception e)
		{
			log.error("Error rendering info box", e);
			return null;
		}
	}
}
