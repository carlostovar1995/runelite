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

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

/**
 * Overlay that renders tile highlights for Zulrah positions.
 */
@Slf4j
class ZulrahOverlay extends Overlay
{
	private final Client client;
	private final ZulrahPlugin plugin;
	private final ZulrahConfig config;
	private final ZulrahDetector detector;

	@Inject
	private ZulrahOverlay(Client client, ZulrahPlugin plugin, ZulrahConfig config, ZulrahDetector detector)
	{
		super(plugin);
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		this.detector = detector;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.enabled())
		{
			return null;
		}

		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return null;
		}

		WorldView playerWorldView = player.getWorldView();

		// Render player's current tile in green
		LocalPoint playerLocation = player.getLocalLocation();
		if (playerLocation != null)
		{
			Polygon poly = Perspective.getCanvasTilePoly(client, playerLocation);
			if (poly != null)
			{
				OverlayUtil.renderPolygon(graphics, poly, ZulrahAttackType.RANGE.getColor());
			}
		}

		// Determine which rotations to render
		ZulrahRotations.RotationType[] rotationsToRender;
		ZulrahRotations.RotationType detectedRotation = detector.getCurrentRotation();
		if (detectedRotation != null)
		{
			// Rotation detected - render only that one
			rotationsToRender = new ZulrahRotations.RotationType[]{detectedRotation};
			log.info("Rendering detected rotation: {}", detectedRotation);
		}
		else
		{
			// Not detected yet - show all 4 for visualization
			rotationsToRender = ZulrahRotations.getAllRotations();
			log.info("Rotation not detected yet, showing all 4");
		}

		for (ZulrahRotations.RotationType rotationType : rotationsToRender)
		{
			int currentPhase = detector.getCurrentPhase();

			// Only show current tile until rotation is detected (phase < 2)
			// After detection, show current + next tile
			int phaseStart = currentPhase;
			int phaseEnd = (detector.getCurrentRotation() != null) ? currentPhase + 1 : currentPhase;

			for (int phase = phaseStart; phase <= phaseEnd; phase++)
			{
				WorldPoint phasePosition = ZulrahRotations.getTileForPhase(rotationType, phase);
				if (phasePosition == null || phasePosition.getPlane() != playerWorldView.getPlane())
				{
					continue;
				}

				// Get the attack type for this phase to determine color
				ZulrahAttackType attackType = ZulrahRotations.getAttackTypeForPhase(rotationType, phase);

				java.util.Collection<WorldPoint> localInstancePoints = WorldPoint.toLocalInstance(playerWorldView, phasePosition);
				for (WorldPoint wp : localInstancePoints)
				{
					LocalPoint tileLocal = LocalPoint.fromWorld(playerWorldView, wp);
					if (tileLocal != null)
					{
						Polygon tilePoly = Perspective.getCanvasTilePoly(client, tileLocal);
						if (tilePoly != null)
						{
							java.awt.Color tileColor = (attackType != null) ? attackType.getColor() : ZulrahAttackType.RANGE.getColor();
							OverlayUtil.renderPolygon(graphics, tilePoly, tileColor);

							// Add text label
							String label = (phase == currentPhase) ? "Current" : "Next";
							Point textLocation = Perspective.getCanvasTextLocation(client, graphics, tileLocal, label, 0);
							if (textLocation != null)
							{
								OverlayUtil.renderTextLocation(graphics, textLocation, label, java.awt.Color.WHITE);
							}
						}
					}
				}
			}
		}

		return null;
	}
}
